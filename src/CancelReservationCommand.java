public class CancelReservationCommand extends MaterialCommand {
    public CancelReservationCommand(LibraryModel model, Member member, LibraryMaterial material) {
        super(model, member, material);
    }

    @Override
    public LibraryEvent execute() {
        return model.cancelReservation(member, material);
    }
}
