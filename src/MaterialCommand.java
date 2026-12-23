/** Base class for commands where a member acts on a material. */
public abstract class MaterialCommand implements LibraryCommand {
    protected final LibraryController controller; // the receiver
    protected final String memberId;
    protected final String materialId;

    protected MaterialCommand(LibraryController controller, String memberId, String materialId) {
        this.controller = controller;
        this.memberId = memberId;
        this.materialId = materialId;
    }
}
