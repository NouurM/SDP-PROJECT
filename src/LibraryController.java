import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Takes requests from Main (the C in MVC), checks the input, asks the model to act, tells the
 * view what to show, and passes every resulting event to its observers. It never prints or reads
 * anything itself.
 */
public class LibraryController implements LibrarySubject {
    private final LibraryModel model;
    private final LibraryView view;
    private final List<LibraryObserver> observers = new ArrayList<>();
    private LibraryEvent currentEvent;

    public LibraryController(LibraryModel model, LibraryView view) {
        this.model = model;
        this.view = view;
    }

    // ---------- Observer pattern: subject side ----------

    @Override
    public void addObserver(LibraryObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(LibraryObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        for (LibraryObserver observer : new ArrayList<>(observers)) {
            observer.notify(currentEvent);
        }
    }

    // Saves the event, tells the observers, and hands it back to the caller.
    public LibraryEvent setEvent(LibraryEvent event) {
        this.currentEvent = event;
        notifyObservers();
        return event;
    }

//    public LibraryEvent getCurrentEvent() {
//        return currentEvent;
//    }

    // ---------- queries:  fetch data and hand it to the view ----------

    public void showMaterials() {
        view.showMaterials(model.listMaterials());
    }

    public void showMembers() {
        view.showMembers(model.listMembers());
    }

    // A blank title is reported as an input error.
    public void searchItem(String title) {
        if (isBlank(title)) {
            setEvent(new LibraryEvent(EventType.INPUT_ERROR, null, "Enter a title to search."));
            return;
        }
        view.showSearchResult(model.searchMaterial(title));
    }

    // The member's loans, active and returned; an unknown member only raises an error event.
    public void showLoans(String memberId) {
        Member member = getMember(memberId, true);
        if (member == null) return;
        List<Loan> loans = model.listLoans(member);
        Map<String, String> titles = new HashMap<>();
        for (Loan loan : loans) {
            LibraryMaterial material = getMaterial(loan.getBorrowedId(), false);
            if (material != null) {
                titles.put(loan.getBorrowedId(), material.getTitle());
            }
        }
        view.showLoans(loans, titles);
    }

    public void showActivityLog() {
        view.showActivityLog(model.listEvents());
    }

    //   Asks the model for the member whose reservation is next. It returns null if nobody is waiting.
    public Member getMemberHoldingFor(String materialId) {
        LibraryMaterial material = getMaterial(materialId, false);
        if (material == null || material.getStateEnum() != States.Reserved) {
            return null;
        }
        return model.getTheNextReserver(material);
    }

    public boolean hasReservation(String memberId, String materialId) {
        Member member = getMember(memberId, false);
        LibraryMaterial material = getMaterial(materialId, false);
        return member != null && material != null && material.isReserver(member);
    }

    // ---------- actions: each one produces an event for the observers ----------

    public LibraryEvent addMaterial(String title, String type) {
        if (isBlank(title) || isBlank(type)) {
            return setEvent(new LibraryEvent(EventType.INPUT_ERROR, null, "A material needs a title and a type."));
        }
        return setEvent(model.addMaterial(title.trim(), type.trim()));
    }

    // policy is "student" or "staff"; the model's factory makes the matching object
    public LibraryEvent registerMember(String name, String policy) {
        if (isBlank(name)) {
            return setEvent(new LibraryEvent(EventType.REGISTRATION_ERROR, null, "A member needs a name."));
        }
        if (isBlank(policy)) {
            return setEvent(new LibraryEvent(EventType.REGISTRATION_ERROR, null, "Choose a category: student or staff."));
        }
        return setEvent(model.registerMember(name.trim(), policy));
    }

    public LibraryEvent attachPolicy(String memberId, String policy) {
        Member member = getMember(memberId, true);
        if (member == null) return currentEvent;
        return setEvent(model.attachPolicy(member, policy == null ? "" : policy));
    }

    public LibraryEvent borrowMaterial(String memberId, String materialId) {
        Member member = getMember(memberId, true);
        if (member == null) return currentEvent;
        LibraryMaterial material = getMaterial(materialId, true);
        if (material == null) return currentEvent;
        return setEvent(model.borrowMaterial(member, material));
    }

    public LibraryEvent returnMaterial(String memberId, String materialId) {
        Member member = getMember(memberId, true);
        if (member == null) return currentEvent;
        LibraryMaterial material = getMaterial(materialId, true);
        if (material == null) return currentEvent;
        return setEvent(model.returnMaterial(member, material));
    }

    public LibraryEvent requestReservation(String memberId, String materialId) {
        Member member = getMember(memberId, true);
        if (member == null) return currentEvent;
        LibraryMaterial material = getMaterial(materialId, true);
        if (material == null) return currentEvent;
        return setEvent(model.requestReservation(member, material));
    }

    public LibraryEvent cancelReservation(String memberId, String materialId) {
        Member member = getMember(memberId, true);
        if (member == null) return currentEvent;
        LibraryMaterial material = getMaterial(materialId, true);
        if (material == null) return currentEvent;
        return setEvent(model.cancelReservation(member, material));
    }

    public LibraryEvent completeReservation(String memberId, String materialId) {
        Member member = getMember(memberId, true);
        if (member == null) return currentEvent;
        LibraryMaterial material = getMaterial(materialId, true);
        if (material == null) return currentEvent;
        return setEvent(model.completeReservation(member, material));
    }

    // ---------- helpers ----------

    // reportError (here and in getMaterial): true when the user typed the ID, false for a quiet lookup.
    private Member getMember(String memberId, boolean reportError) {
        Member member = isBlank(memberId) ? null : model.getMember(normalizeId(memberId));
        if (member == null && reportError) {
            setEvent(new LibraryEvent(EventType.INPUT_ERROR, null, String.format("No member with ID \"%s\".", memberId == null ? "" : memberId.trim())));
        }
        return member;
    }

    private LibraryMaterial getMaterial(String materialId, boolean reportError) {
        LibraryMaterial material = isBlank(materialId) ? null : model.getMaterial(normalizeId(materialId));
        if (material == null && reportError) {
            setEvent(new LibraryEvent(EventType.INPUT_ERROR, null, String.format("No material with ID \"%s\".", materialId == null ? "" : materialId.trim())));
        }
        return material;
    }

    // IDs are stored as "Member001" / "Material006"; accept "member001", "MATERIAL006", " Member001 ".
    private static String normalizeId(String id) {
        String t = id.trim();
        return t.isEmpty() ? t : Character.toUpperCase(t.charAt(0)) + t.substring(1).toLowerCase();
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}