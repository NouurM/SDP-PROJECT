public class CancelReservationCommand extends MaterialCommand {
    public CancelReservationCommand(LibraryController controller, String memberId, String materialId) {
        super(controller, memberId, materialId);
    }

    @Override
    public LibraryEvent execute() {
        return controller.cancelReservation(memberId, materialId);
    }
}
