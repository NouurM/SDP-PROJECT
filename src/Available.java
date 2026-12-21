/**
 * The material is on the shelf: anyone within their loan limit can borrow it.
 *
 * @author nouur_mohaamed
 */
public class Available implements MaterialState {
    private final LibraryMaterial libraryMaterial;

    public Available(LibraryMaterial libraryMaterial) {
        this.libraryMaterial = libraryMaterial;
    }

    @Override
    public LibraryEvent borrowMaterial(Member member) {
        String id = libraryMaterial.getId();
        if (!member.canBorrow()) {
            return new LibraryEvent(EventType.BORROW_ERROR, member, libraryMaterial,
                    String.format("%s can't borrow %s: they have reached their limit of %d loans.",
                            member.getName(), id, member.getPolicy().getLoanLimit()));
        }
        Loan loan = new Loan(member, libraryMaterial);
        LibraryDataBase.getDB().insertLoan(loan);
        libraryMaterial.setState(new Borrowed(libraryMaterial));
        return new LibraryEvent(EventType.MATERIAL_BORROWED, member, libraryMaterial,
                String.format("%s borrowed %s (\"%s\"). Due back in %d days.",
                        member.getName(), id, libraryMaterial.getTitle(), Loan.LOAN_DAYS));
    }

    @Override
    public LibraryEvent returnMaterial(Member member) {
        return new LibraryEvent(EventType.RETURN_ERROR, member, libraryMaterial,
                String.format("%s is not on loan, so it can't be returned.", libraryMaterial.getId()));
    }

    @Override
    public LibraryEvent reserveMaterial(Member member) {
        return new LibraryEvent(EventType.RESERVATION_ERROR, member, libraryMaterial,
                String.format("%s is available now, so there's no need to reserve it. Borrow it instead.",
                        libraryMaterial.getId()));
    }

    @Override
    public LibraryEvent completeReservation(Member member) {
        return new LibraryEvent(EventType.RESERVATION_ERROR, member, libraryMaterial,
                String.format("There's no reservation of %s to complete.", libraryMaterial.getId()));
    }

    @Override
    public LibraryEvent declineReservation(Member member) {
        return new LibraryEvent(EventType.RESERVATION_ERROR, member, libraryMaterial,
                String.format("There's no reservation of %s to cancel.", libraryMaterial.getId()));
    }

    @Override
    public States getStateEnum() {
        return States.AVAILABLE;
    }
}
