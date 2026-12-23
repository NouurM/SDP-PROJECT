/** Base class for commands where a member acts on a material. */
public abstract class MaterialCommand implements LibraryCommand {
    protected final LibraryModel model; // the receiver
    protected final Member member;
    protected final LibraryMaterial material;

    protected MaterialCommand(LibraryModel model, Member member, LibraryMaterial material) {
        this.model = model;
        this.member = member;
        this.material = material;
    }
}
