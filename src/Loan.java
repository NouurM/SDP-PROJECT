import java.time.LocalDateTime;

/**
 * One borrowing of one material by one member.
 *
 * @author nouur_mohaamed
 */
public class Loan {
    public static final int LOAN_DAYS = 30; // how long a member may keep a material

    private static int loanIdCounter = 0;

    private final String loanId;
    private final LocalDateTime borrowDate;
    private final LocalDateTime dueDate;
    private final String borrowerId;
    private final String borrowedId;
    private LoanStatus status;

    // Starts a loan now, due in LOAN_DAYS days, and records it on the member and the material.
    public Loan(Member member, LibraryMaterial material) {
        this.loanId = generateLoanId();
        this.borrowDate = LocalDateTime.now();
        this.dueDate = borrowDate.plusDays(LOAN_DAYS);
        this.borrowerId = member.getId();
        this.borrowedId = material.getId();
        this.status = LoanStatus.BORROWED;
        member.addMemberLoan(this);
        material.addMaterialLoan(this);
    }

    private static String generateLoanId() {
        loanIdCounter++;
        return String.format("Loan%03d", loanIdCounter);
    }

    public String getLoanId() {
        return loanId;
    }

    public LocalDateTime getBorrowDate() {
        return borrowDate;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public String getBorrowerId() {
        return borrowerId;
    }

    // The id of the borrowed material.
    public String getBorrowedId() {
        return borrowedId;
    }

    public LoanStatus getStatus() {
        return status;
    }

    public boolean isActive() {
        return status == LoanStatus.BORROWED;
    }

    public void markReturned() {
        this.status = LoanStatus.RETURNED;
    }

    @Override
    public String toString() {
        return "Loan{loanId='" + loanId + "', borrowDate=" + borrowDate + ", dueDate=" + dueDate
                + ", borrowerId='" + borrowerId + "', borrowedId='" + borrowedId + "', status=" + status + "}";
    }
}
