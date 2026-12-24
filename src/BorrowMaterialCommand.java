public class BorrowMaterialCommand extends MaterialCommand {
    private boolean usedReservation; // the borrow took the member out of the queue

    public BorrowMaterialCommand(LibraryController controller, String memberId, String materialId) {
        super(controller, memberId, materialId);
    }

    @Override
    public LibraryEvent execute() {
        LibraryEvent event = controller.borrowMaterial(memberId, materialId);
        usedReservation = event.getEventType() == EventType.RESERVATION_FULFILLED; // True is reservation is fullfiled
        return event;
    }

    // Returning the material wouldn't give a member their place in the queue back.
    @Override
    public boolean canUndo() {
        return !usedReservation;
    }

    @Override
    public LibraryEvent undo() {
        return controller.returnMaterial(memberId, materialId);
    }
}
