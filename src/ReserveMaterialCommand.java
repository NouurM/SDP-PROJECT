public class ReserveMaterialCommand extends MaterialCommand {
    public ReserveMaterialCommand(LibraryController controller, String memberId, String materialId) {
        super(controller, memberId, materialId);
    }

    @Override
    public LibraryEvent execute() {
        return controller.requestReservation(memberId, materialId);
    }

    @Override
    public boolean canUndo() {
        return true;
    }

    @Override
    public LibraryEvent undo() {
        return controller.cancelReservation(memberId, materialId);
    }
}
