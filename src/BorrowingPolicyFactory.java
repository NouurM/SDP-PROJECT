public class BorrowingPolicyFactory {

    public BorrowingPolicy createPolicy(String policy) {
        if (policy == null) {
            throw new IllegalArgumentException("Membership category is required");
        }
        switch (policy.trim().toLowerCase()) {
            case "student":
                return new StudentBorrowingPolicy();
            case "staff":
                return new StaffBorrowingPolicy();
            default:
                throw new IllegalArgumentException("Unknown membership category: " + policy);
        }
    }
}
