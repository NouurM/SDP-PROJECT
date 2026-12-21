import java.util.LinkedHashMap;
import java.util.Map;

public class LoansAggregate implements Aggregate {
    // Keyed by loan ID. LinkedHashMap keeps loans in the order they were made,
    // so listing them reads like a history.
    private final Map<String, Loan> loans;

    public LoansAggregate() {
        this.loans = new LinkedHashMap<>();
    }

    @Override
    public Iterator createIterator() {
        return new LoanIterator(loans.values());
    }

    public void insertLoans(Loan loan) {
        if (loan != null && !loans.containsKey(loan.getLoanId())) {
            loans.put(loan.getLoanId(), loan);
        }
    }

    public Loan getLoan(String loanId) {
        return loans.get(loanId);
    }

    public boolean loanExists(String id) {
        return loans.containsKey(id);
    }
}
