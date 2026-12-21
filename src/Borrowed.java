/**
 * The material is out on loan: only its borrower can return it, and others can join the queue.
 *
 * @author nouur_mohaamed
 */
public class Borrowed implements MaterialState {
    private final LibraryMaterial libraryMaterial;

    public Borrowed(LibraryMaterial libraryMaterial) {
        this.libraryMaterial = libraryMaterial;
    }

    @Override
    public LibraryEvent borrowMaterial(Member member) {
        String id = libraryMaterial.getId();
        if (LibraryDataBase.getDB().isInActiveLoans(member, libraryMaterial)) {
            return new LibraryEvent(EventType.BORROW_ERROR, member, libraryMaterial,
                    String.format("%s already has %s on loan.", member.getName(), id));
        }
        if (libraryMaterial.isReserver(member)) {
            return new LibraryEvent(EventType.BORROW_ERROR, member, libraryMaterial,
                    String.format("%s is on loan. %s already reserved it and will be offered it when it comes back.",
                            id, member.getName()));
        }
        return new LibraryEvent(EventType.BORROW_ERROR, member, libraryMaterial,
                String.format("%s is on loan. Reserve it to join the queue.", id));
    }

    @Override
    public LibraryEvent returnMaterial(Member member) {
        LibraryDataBase database = LibraryDataBase.getDB();
        Loan loan = database.getActiveLoan(member, libraryMaterial);
        if (loan == null) {
            return new LibraryEvent(EventType.RETURN_ERROR, member, libraryMaterial,
                    String.format("%s doesn't have %s on loan.", member.getName(), libraryMaterial.getId()));
        }
        database.removeActiveLoan(loan);
        libraryMaterial.removeMaterialLoan(); // the material has no open loan now
        if (libraryMaterial.getNextReservation() == null) {
            libraryMaterial.setState(new Available(libraryMaterial));
        } else {
            libraryMaterial.setState(new Reserved(libraryMaterial)); // held for the first member in the queue
        }
        return new LibraryEvent(EventType.MATERIAL_RETURNED, member, libraryMaterial,
                String.format("%s returned %s.", member.getName(), libraryMaterial.getId()));
    }

    @Override
    public LibraryEvent reserveMaterial(Member member) {
        String id = libraryMaterial.getId();
        if (LibraryDataBase.getDB().isInActiveLoans(member, libraryMaterial)) {
            // the current borrower can't reserve the material they already hold
            return new LibraryEvent(EventType.RESERVATION_ERROR, member, libraryMaterial,
                    String.format("%s already has %s on loan, so they can't reserve it.", member.getName(), id));
        }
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

    @Override
    public LibraryEvent completeReservation(Member member) {
        String id = libraryMaterial.getId();
        if (libraryMaterial.isReserver(member)) {
            return new LibraryEvent(EventType.RESERVATION_ERROR, member, libraryMaterial,
                    String.format("%s is still on loan, so the reservation can't be completed yet.", id));
        }
        return new LibraryEvent(EventType.RESERVATION_ERROR, member, libraryMaterial,
                String.format("%s has no reservation of %s to complete.", member.getName(), id));
    }

    // Cancelling while the material is still on loan: the member just leaves the queue.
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
        return new LibraryEvent(EventType.RESERVATION_CANCELLED, member, libraryMaterial,
                String.format("%s cancelled their reservation of %s.", member.getName(), id));
    }

    @Override
    public States getStateEnum() {
        return States.Borrowed;
    }
}
