public class BorrowMaterialCommand extends MaterialCommand {
    public BorrowMaterialCommand(LibraryModel model, Member member, LibraryMaterial material) {
        super(model, member, material);
    }

    @Override
    public LibraryEvent execute() {
        return model.borrowMaterial(member, material);
    }
}
