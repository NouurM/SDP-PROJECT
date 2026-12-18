public class BorrowingPolicyFactory {

    public BorrowingPolicy createPolicy(String category) {
        if (category == null) {
            throw new IllegalArgumentException("Membership category is required");
        }
        switch (category.trim().toLowerCase()) {
            case "student":
                return new StudentBorrowingPolicy();
            case "staff":
                return new StaffBorrowingPolicy();
            default:
                throw new IllegalArgumentException("Unknown membership category: " + category);
        }
    }
}
