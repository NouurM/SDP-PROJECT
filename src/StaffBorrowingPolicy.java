public class StaffBorrowingPolicy implements BorrowingPolicy {
    

    @Override
    public int getLoanLimit() {
        return 10;
    }
}
