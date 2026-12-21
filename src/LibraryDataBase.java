import java.util.ArrayList;

/**
 * The single store for materials, members and loans (Singleton).
 * Each kind of data lives in its own aggregate, and callers walk it through an iterator.
 */
public class LibraryDataBase {
    private static LibraryDataBase database;

    private final MaterialsAggregate materials;
    private final MembersAggregate members;
    private final LoansAggregate loans;

    private LibraryDataBase() {
        materials = new MaterialsAggregate();
        members = new MembersAggregate();
        loans = new LoansAggregate();
    }

    public static synchronized LibraryDataBase getDB() {
        if (database == null) {
            database = new LibraryDataBase();
        }
        return database;
    }

    // ---------- inserts ----------

    public void insertMaterial(LibraryMaterial material) {
        materials.insertMaterial(material); // throws if the id already exists
    }

    public void insertMember(Member member) {
        members.insertMember(member); // throws if the id already exists
    }

    public void insertLoan(Loan loan) {
        if (loan == null) {
            throw new IllegalArgumentException("Loan cannot be null.");
        }
        if (loans.loanExists(loan.getLoanId())) {
            throw new IllegalStateException("Loan already exists.");
        }
        loans.insertLoans(loan);
    }

    // ---------- lookups by id ----------

    public LibraryMaterial getMaterial(String materialId) {
        return materials.getMaterial(materialId);
    }

    public Member getMember(String memberId) {
        return members.getMember(memberId);
    }

    public Loan getLoan(String loanId) {
        return loans.getLoan(loanId);
    }

    public boolean materialExists(String materialId) {
        return materials.materialExists(materialId);
    }

    public boolean memberExists(String memberId) {
        return members.memberExists(memberId);
    }

    public boolean loanExists(String loanId) {
        return loans.loanExists(loanId);
    }

    // ---------- iterators ----------

    public Iterator createMaterialsIterator() {
        return materials.createIterator();
    }

    public Iterator createMembersIterator() {
        return members.createIterator();
    }

    public Iterator createLoansIterator() {
        return loans.createIterator();
    }

    // ---------- search ----------

    public LibraryMaterial searchMaterial(String name) {
        if (name == null) return null;

        String searchName = name.toLowerCase().replace(" ", "");
        Iterator iterator = createMaterialsIterator();

        while (iterator.hasNext()) {
            LibraryMaterial item = (LibraryMaterial) iterator.Next();
            String title = item.getTitle();

            if (title != null && title.toLowerCase().replace(" ", "").equals(searchName)) {
                return item;
            }
        }
        return null;
    }

    // ---------- active loans ----------
    // A loan is never removed: returning it changes its status to RETURNED.
    // So the active loans are the loans in the aggregate whose status is BORROWED.

    public Loan getActiveLoan(Member borrower, LibraryMaterial material) {
        if (borrower == null || material == null) {
            return null;
        }
        Iterator iterator = createLoansIterator();
        while (iterator.hasNext()) {
            Loan loan = (Loan) iterator.Next();
            if (isActive(loan)
                    && loan.getBorrowerId().equals(borrower.getId())
                    && loan.getBorrowedId().equals(material.getId())) {
                return loan;
            }
        }
        return null;
    }

    public boolean isInActiveLoans(Member borrower, LibraryMaterial material) {
        return getActiveLoan(borrower, material) != null;
    }

    public void removeActiveLoan(Loan loan) {
        if (loan == null || !isActive(loan)) {
            return;
        }
        loan.markReturned();
        Member borrower = members.getMember(loan.getBorrowerId());
        if (borrower != null) {
            borrower.decrementCurrentLoanNum();
        }
    }

    public ArrayList<Loan> listActiveLoans() {
        ArrayList<Loan> activeLoanList = new ArrayList<>();
        Iterator iterator = createLoansIterator();
        while (iterator.hasNext()) {
            Loan loan = (Loan) iterator.Next();
            if (isActive(loan)) {
                activeLoanList.add(loan);
            }
        }
        return activeLoanList;
    }

    // Every loan the member ever had, active or returned.
    public ArrayList<Loan> getAllMemberLoans(Member member) {
        ArrayList<Loan> memberLoans = new ArrayList<>();
        if (member == null) {
            return memberLoans;
        }
        Iterator iterator = createLoansIterator();
        while (iterator.hasNext()) {
            Loan loan = (Loan) iterator.Next();
            if (loan.getBorrowerId().equals(member.getId())) {
                memberLoans.add(loan);
            }
        }
        return memberLoans;
    }

    private boolean isActive(Loan loan) {
        return loan != null && loan.isActive();
    }
}
