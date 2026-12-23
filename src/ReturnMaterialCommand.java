public class ReturnMaterialCommand extends MaterialCommand {
    public ReturnMaterialCommand(LibraryController controller, String memberId, String materialId) {
        super(controller, memberId, materialId);
    }

    @Override
    public LibraryEvent execute() {
        return controller.returnMaterial(memberId, materialId);
    }
}
