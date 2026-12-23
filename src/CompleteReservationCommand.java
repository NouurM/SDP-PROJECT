public class CompleteReservationCommand extends MaterialCommand {
    public CompleteReservationCommand(LibraryController controller, String memberId, String materialId) {
        super(controller, memberId, materialId);
    }

    @Override
    public LibraryEvent execute() {
        return controller.completeReservation(memberId, materialId);
    }
}
