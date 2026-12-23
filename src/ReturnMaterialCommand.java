public class ReturnMaterialCommand extends MaterialCommand {
    public ReturnMaterialCommand(LibraryModel model, Member member, LibraryMaterial material) {
        super(model, member, material);
    }

    @Override
    public LibraryEvent execute() {
        return model.returnMaterial(member, material);
    }
}
