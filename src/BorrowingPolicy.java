/** How many materials a member may have on loan at once (made by BorrowingPolicyFactory). */
public interface BorrowingPolicy {
    int getLoanLimit();
}
