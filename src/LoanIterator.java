import java.util.Collection;
import java.util.Map;

public class LoanIterator implements Iterator {
    private final java.util.Iterator<Loan> it;

    // Takes any collection of loans: the aggregate's map values, or a plain list.
    public LoanIterator(Map<String,Loan>loans) {
        this.it = loans.values().iterator();
    }

    @Override
    public boolean hasNext() {
        return it.hasNext();
    }

    @Override
    public Object Next() {
        return it.next();
    }
}
