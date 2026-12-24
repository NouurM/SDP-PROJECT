import java.util.ArrayList;
import java.util.List;

/** The library's rules and data (the M in MVC). Every action on the library returns a LibraryEvent. */
public class LibraryModel {
    private final LibraryDataBase database;
    private final BorrowingPolicyFactory policyFactory = new BorrowingPolicyFactory();
    private final List<LibraryEvent> events = new ArrayList<>(); // the activity log, oldest first

    public LibraryModel(LibraryDataBase database) {
        this.database = database;
    }

    // ---------- lookups ----------

    public Member getMember(String memberId) {
        return database.getMember(memberId);
    }

    public LibraryMaterial getMaterial(String materialId) {
        return database.getMaterial(materialId);
    }

    public LibraryMaterial searchMaterial(String title) {
        return database.searchMaterial(title);
    }


    public List<LibraryMaterial> listMaterials() {
        List<LibraryMaterial> result = new ArrayList<>();
        Iterator iterator = database.createMaterialsIterator();
        while (iterator.hasNext()) {
            result.add((LibraryMaterial) iterator.Next());
        }
        return result;
    }

    public List<Member> listMembers() {
        List<Member> result = new ArrayList<>();
        Iterator iterator = database.createMembersIterator();
        while (iterator.hasNext()) {
            result.add((Member) iterator.Next());
        }
        return result;
    }

    // Every loan the member ever had, active or returned.
    public List<Loan> listLoans(Member member) {
        return database.getAllMemberLoans(member);
    }

    // ---------- materials ----------

    public LibraryEvent addMaterial(String title, String type) {
        // the restored constructor takes an id but ignores it and generates its own
        LibraryMaterial material = new LibraryMaterial(null, title, type);
        database.insertMaterial(material);
        return new LibraryEvent(EventType.MATERIAL_ADDED, null, material,
                String.format("Added %s: \"%s\" (%s).", material.getId(), title, type));
    }

    // ---------- members and policies ----------

    // policy is "student" or "staff"; the factory makes the matching object.
    public LibraryEvent registerMember(String name, String policy) {
        BorrowingPolicy borrowingPolicy;
        try {
            borrowingPolicy = policyFactory.createPolicy(policy);
        } catch (IllegalArgumentException e) {
            return new LibraryEvent(EventType.REGISTRATION_ERROR, null, e.getMessage());
        }
        Member newMember = new Member(name, borrowingPolicy);
        database.insertMember(newMember);
        return new LibraryEvent(EventType.MEMBER_REGISTERED, newMember,
                String.format("Registered %s as %s (%s, up to %d loans).",
                        name, newMember.getId(), policy.trim().toLowerCase(), borrowingPolicy.getLoanLimit()));
    }

    public LibraryEvent attachPolicy(Member member, String policy) {
        if (member == null) {
            return new LibraryEvent(EventType.POLICY_ERROR, null, "No such member.");
        }
        BorrowingPolicy borrowingPolicy;
        try {
            borrowingPolicy = policyFactory.createPolicy(policy);
        } catch (IllegalArgumentException e) {
            return new LibraryEvent(EventType.POLICY_ERROR, member, e.getMessage());
        }
        member.setPolicy(borrowingPolicy);
        return new LibraryEvent(EventType.POLICY_ATTACHED, member,
                String.format("%s now has the %s policy (up to %d loans).",
                        member.getName(), policy.trim().toLowerCase(), borrowingPolicy.getLoanLimit()));
    }

    // ---------- loans ----------

    public LibraryEvent borrowMaterial(Member borrower, LibraryMaterial material) {
        return material.borrowMaterial(borrower);
    }

    public LibraryEvent returnMaterial(Member borrower, LibraryMaterial material) {
        return material.returnMaterial(borrower);
    }

    // ---------- reservations ----------
    // The restored state classes only change the material's queue. The member's own list of
    // reservations belongs to our system, so it is kept in step here.

    // The member a returned material is being held for, or null when nobody is waiting.
    public Member getTheNextReserver(LibraryMaterial material) {
        Reservation next = material.getNextReservation();
        if (next == null) {
            return null;
        }
        return database.getMember(next.getMemberId());
    }

    public LibraryEvent requestReservation(Member member, LibraryMaterial material) {
        LibraryEvent event = material.ReserveMaterial(member);
        if (!event.isError()) {
            member.addMemberReservation(new Reservation(member.getId(), material.getId()));
        }
        return event;
    }

    public LibraryEvent cancelReservation(Member member, LibraryMaterial material) {
        LibraryEvent event = material.declineReservation(member);
        if (!event.isError()) {
            member.removeMemberReservation(new Reservation(member.getId(), material.getId()));
        }
        // The restored Reserved state stays Reserved when the last reservation is cancelled, and
        // nobody can borrow a Reserved material. With no one waiting, put it back on the shelf.
        if (material.getStateEnum() == States.Reserved && material.isQueueEmpty()) {
            material.setState(new Available(material));
            material.setStateEnum(States.Available);
        }
        return event;
    }

    public LibraryEvent completeReservation(Member member, LibraryMaterial material) {
        LibraryEvent event = material.completeReservation(member);
        if (!event.isError()) {
            member.removeMemberReservation(new Reservation(member.getId(), material.getId()));
        }
        return event;
    }

    // ---------- activity log ----------

    public void recordEvent(LibraryEvent event) {
        events.add(event);
    }

    public List<LibraryEvent> listEvents() {
        return new ArrayList<>(events); // a copy, so the log can't be changed from outside
    }
}
