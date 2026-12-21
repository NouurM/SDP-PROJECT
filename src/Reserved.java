/**
 * The material was returned while members were waiting: it is held for the first member in the queue,
 * who either takes it (complete) or passes (decline).
 *
 * @author nouur_mohaamed
 */
public class Reserved implements MaterialState {
    private final LibraryMaterial libraryMaterial;

    public Reserved(LibraryMaterial libraryMaterial) {
        this.libraryMaterial = libraryMaterial;
    }

    @Override
    public LibraryEvent borrowMaterial(Member member) {
        if (libraryMaterial.isNextReserver(member)) {
            return completeReservation(member); // the member it's held for takes it
        }
        // nobody else can borrow it while it is held for the next member in the queue
        return new LibraryEvent(EventType.BORROW_ERROR, member, libraryMaterial,
                String.format("%s is being held for a member who reserved it.", libraryMaterial.getId()));
    }

    @Override
    public LibraryEvent returnMaterial(Member member) {
        return new LibraryEvent(EventType.RETURN_ERROR, member, libraryMaterial,
                String.format("%s is not on loan, so it can't be returned.", libraryMaterial.getId()));
    }

    @Override
    public LibraryEvent reserveMaterial(Member member) {
        String id = libraryMaterial.getId();
        if (libraryMaterial.isReserver(member)) {
            // a member can't reserve the same material twice
            return new LibraryEvent(EventType.RESERVATION_ERROR, member, libraryMaterial,
                    String.format("%s already reserved %s.", member.getName(), id));
        }
        Reservation reservation = new Reservation(member, libraryMaterial);
        libraryMaterial.addReservation(reservation);
        member.addMemberReservation(reservation);
        return new LibraryEvent(EventType.MATERIAL_RESERVED, member, libraryMaterial,
                String.format("%s reserved %s. Place in queue: %d.",
                        member.getName(), id, libraryMaterial.getReservationCount()));
    }

    // Only the first member in the queue can take the material.
    @Override
    public LibraryEvent completeReservation(Member member) {
        String id = libraryMaterial.getId();
        if (!libraryMaterial.isNextReserver(member)) {
            return new LibraryEvent(EventType.RESERVATION_ERROR, member, libraryMaterial,
                    String.format("%s is not first in the queue for %s.", member.getName(), id));
        }
        if (!member.canBorrow()) {
            return new LibraryEvent(EventType.RESERVATION_ERROR, member, libraryMaterial,
                    String.format("%s can't take %s: they have reached their limit of %d loans.",
                            member.getName(), id, member.getPolicy().getLoanLimit()));
        }
        Reservation reservation = new Reservation(member, libraryMaterial);
        libraryMaterial.removeReservation(reservation);
        member.removeMemberReservation(reservation);
        Loan loan = new Loan(member, libraryMaterial);
        LibraryDataBase.getDB().insertLoan(loan);
        libraryMaterial.setState(new Borrowed(libraryMaterial));
        return new LibraryEvent(EventType.RESERVATION_FULFILLED, member, libraryMaterial,
                String.format("Reservation fulfilled: %s borrowed %s. Due back in %d days.",
                        member.getName(), id, Loan.LOAN_DAYS));
    }

    @Override
    public LibraryEvent declineReservation(Member member) {
        String id = libraryMaterial.getId();
        if (!libraryMaterial.isReserver(member)) {
            return new LibraryEvent(EventType.RESERVATION_ERROR, member, libraryMaterial,
                    String.format("%s has no reservation of %s to cancel.", member.getName(), id));
        }
        Reservation reservation = new Reservation(member, libraryMaterial);
        libraryMaterial.removeReservation(reservation);
        member.removeMemberReservation(reservation);
        if (libraryMaterial.getNextReservation() == null) {
            // nobody else is waiting, so anyone can borrow it now
            libraryMaterial.setState(new Available(libraryMaterial));
        }
        // otherwise it stays RESERVED for the next member in the queue
        return new LibraryEvent(EventType.RESERVATION_CANCELLED, member, libraryMaterial,
                String.format("%s cancelled their reservation of %s.", member.getName(), id));
    }

    @Override
    public States getStateEnum() {
        return States.RESERVED;
    }
}
