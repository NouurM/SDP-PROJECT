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
    private final CommandHistory commandHistory = new CommandHistory();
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

    public void setEvent(LibraryEvent event) {
        this.currentEvent = event;
        notifyObservers();
    }

    public LibraryEvent getCurrentEvent() {
        return currentEvent;
    }

    // ---------- queries: these fetch data and hand it to the view ----------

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
        Member member = findMember(memberId);
        if (member == null) return;
        List<Loan> loans = model.listLoans(member);
        Map<String, String> titles = new HashMap<>();
        for (Loan loan : loans) {
            LibraryMaterial material = getMaterial(loan.getBorrowedId());
            if (material != null) {
                titles.put(loan.getBorrowedId(), material.getTitle());
            }
        }
        view.showLoans(loans, titles);
    }

    public Member getMember(String memberId) {
        return isBlank(memberId) ? null : model.getMember(normalizeId(memberId));
    }

    public LibraryMaterial getMaterial(String materialId) {
        return isBlank(materialId) ? null : model.getMaterial(normalizeId(materialId));
    }

    // The member a returned material is being held for, or null when it isn't held for anyone.
    public Member getMemberHoldingFor(String materialId) {
        LibraryMaterial material = getMaterial(materialId);
        if (material == null || material.getStateEnum() != States.RESERVED) {
            return null;
        }
        return model.getTheNextReserver(material);
    }

    // ---------- actions: each one produces an event for the observers ----------

    public LibraryEvent addMaterial(String title, String type) {
        if (isBlank(title) || isBlank(type)) {
            return report(EventType.INPUT_ERROR, "A material needs a title and a type.");
        }
        return publish(model.addMaterial(title.trim(), type.trim()));
    }

    // category is "student" or "staff"; the model's factory picks the policy
    public LibraryEvent registerMember(String name, String category) {
        if (isBlank(name)) {
            return report(EventType.REGISTRATION_ERROR, "A member needs a name.");
        }
        if (isBlank(category)) {
            return report(EventType.REGISTRATION_ERROR, "Choose a category: student or staff.");
        }
        return publish(model.registerMember(name.trim(), category));
    }

    public LibraryEvent attachPolicy(String memberId, String category) {
        Member member = findMember(memberId);
        if (member == null) return currentEvent;
        return publish(model.attachPolicy(member, category == null ? "" : category));
    }

    public LibraryEvent borrowMaterial(String memberId, String materialId) {
        Member member = findMember(memberId);
        if (member == null) return currentEvent;
        LibraryMaterial material = findMaterial(materialId);
        if (material == null) return currentEvent;
        return publish(commandHistory.execute(new BorrowMaterialCommand(model, member, material)));
    }

    public LibraryEvent returnMaterial(String memberId, String materialId) {
        Member member = findMember(memberId);
        if (member == null) return currentEvent;
        LibraryMaterial material = findMaterial(materialId);
        if (material == null) return currentEvent;
        return publish(commandHistory.execute(new ReturnMaterialCommand(model, member, material)));
    }

    public LibraryEvent requestReservation(String memberId, String materialId) {
        Member member = findMember(memberId);
        if (member == null) return currentEvent;
        LibraryMaterial material = findMaterial(materialId);
        if (material == null) return currentEvent;
        return publish(commandHistory.execute(new ReserveMaterialCommand(model, member, material)));
    }

    public LibraryEvent cancelReservation(String memberId, String materialId) {
        Member member = findMember(memberId);
        if (member == null) return currentEvent;
        LibraryMaterial material = findMaterial(materialId);
        if (material == null) return currentEvent;
        return publish(commandHistory.execute(new CancelReservationCommand(model, member, material)));
    }

    public LibraryEvent completeReservation(String memberId, String materialId) {
        Member member = findMember(memberId);
        if (member == null) return currentEvent;
        LibraryMaterial material = findMaterial(materialId);
        if (material == null) return currentEvent;
        return publish(commandHistory.execute(new CompleteReservationCommand(model, member, material)));
    }

    // ---------- helpers ----------

    private Member findMember(String memberId) {
        Member member = isBlank(memberId) ? null : model.getMember(normalizeId(memberId));
        if (member == null) {
            report(EventType.INPUT_ERROR, String.format("No member with ID \"%s\".", memberId == null ? "" : memberId.trim()));
        }
        return member;
    }

    private LibraryMaterial findMaterial(String materialId) {
        LibraryMaterial material = isBlank(materialId) ? null : model.getMaterial(normalizeId(materialId));
        if (material == null) {
            report(EventType.INPUT_ERROR, String.format("No material with ID \"%s\".", materialId == null ? "" : materialId.trim()));
        }
        return material;
    }

    private LibraryEvent publish(LibraryEvent event) {
        setEvent(event);
        return event;
    }

    private LibraryEvent report(EventType type, String message) {
        return publish(new LibraryEvent(type, null, message));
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