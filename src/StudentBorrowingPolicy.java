public class StudentBorrowingPolicy implements BorrowingPolicy {
    
    @Override
    public int getLoanLimit() {
        return 3;
    }
}
