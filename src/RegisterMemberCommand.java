/** Registers a new member as a student or staff. */
public class RegisterMemberCommand implements LibraryCommand {
    private final LibraryController controller; // the receiver
    private final String name;
    private final String policy;

    public RegisterMemberCommand(LibraryController controller, String name, String policy) {
        this.controller = controller;
        this.name = name;
        this.policy = policy;
    }

    @Override
    public LibraryEvent execute() {
        return controller.registerMember(name, policy);
    }
}
// RegisterMember is undone