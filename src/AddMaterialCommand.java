/** Adds a new material to the library. */
public class AddMaterialCommand implements LibraryCommand {
    private final LibraryController controller; // the receiver
    private final String title;
    private final String type;

    public AddMaterialCommand(LibraryController controller, String title, String type) {
        this.controller = controller;
        this.title = title;
        this.type = type;
    }

    @Override
    public LibraryEvent execute() {
        return controller.addMaterial(title, type);
    }
}
// Note : AddingMaterial Can't be undone