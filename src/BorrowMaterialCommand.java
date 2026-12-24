public class BorrowMaterialCommand extends MaterialCommand {
    public BorrowMaterialCommand(LibraryController controller, String memberId, String materialId) {
        super(controller, memberId, materialId);
    }

    @Override
    public LibraryEvent execute() {
        return controller.borrowMaterial(memberId, materialId);
    }

    @Override
    public boolean canUndo() {
        return true;
    }

    @Override
    public LibraryEvent undo() {
        return controller.returnMaterial(memberId, materialId);
    }
}
