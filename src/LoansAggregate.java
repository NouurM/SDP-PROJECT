import java.util.HashMap;
import java.util.Map;

public class LoansAggregate implements Aggregate {
    private final Map<String, Loan> loans;

    public LoansAggregate() {
        this.loans = new HashMap<>();
    }

    @Override
    public Iterator createIterator() {
        return new LoanIterator(loans);
    }

    public void insertLoans(Loan loan) {
        loans.put(loan.getLoanId(), loan);
    }

    public Loan getLoan(String loanId) {
        return loans.get(loanId);
    }

    public boolean loanExists(String id) {
        return loans.containsKey(id);
    }
}
