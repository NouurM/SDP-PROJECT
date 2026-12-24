public class ReserveMaterialCommand extends MaterialCommand {
    private boolean joinedQueue; // false when the member was already waiting

    public ReserveMaterialCommand(LibraryController controller, String memberId, String materialId) {
        super(controller, memberId, materialId);
    }

    @Override
    public LibraryEvent execute() {
        joinedQueue = !controller.hasReservation(memberId, materialId);
        return controller.requestReservation(memberId, materialId);
    }

    // The restored Borrowed state reports a repeated reservation as a success without adding it.
    // Undoing that repeat would cancel the member's first reservation, so it can't be undone.
    @Override
    public boolean canUndo() {
        return joinedQueue;
    }

    @Override
    public LibraryEvent undo() {
        return controller.cancelReservation(memberId, materialId);
    }
}
