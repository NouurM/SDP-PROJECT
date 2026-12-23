/** Changes a member's borrowing policy to student or staff. */
public class ChangePolicyCommand implements LibraryCommand {
    private final LibraryController controller; // the receiver
    private final String memberId;
    private final String policy;

    public ChangePolicyCommand(LibraryController controller, String memberId, String policy) {
        this.controller = controller;
        this.memberId = memberId;
        this.policy = policy;
    }

    @Override
    public LibraryEvent execute() {
        return controller.attachPolicy(memberId, policy);
    }
}
