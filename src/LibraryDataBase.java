import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * The single store for materials, members and loans (Singleton).
 * Each kind of data lives in its own aggregate, and callers walk it through an iterator.
 */
public class LibraryDataBase {
    private static LibraryDataBase database;

    private final MaterialsAggregate materials;
    private final MembersAggregate members;
    private final LoansAggregate loans;
    private final Map<String, Loan> activeLoans; // by material id: a material has one open loan at most

    private LibraryDataBase() {
        materials = new MaterialsAggregate();
        members = new MembersAggregate();
        loans = new LoansAggregate();
        activeLoans = new HashMap<>();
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


    public LibraryMaterial getMaterial(String materialId) {
        return materials.getMaterial(materialId);
    }

    public Member getMember(String memberId) {
        return members.getMember(memberId);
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
    // Restored from the supplied LibraryDatabase: the loans that are still open.
    // Every loan, open or returned, also stays in the loans aggregate as history.

    public void insertActiveLoan(Loan loan) {
        if (!activeLoans.containsKey(loan.getBorrowedId())) {
            activeLoans.put(loan.getBorrowedId(), loan);
        }
    }

    // true only when this member is the one who has the material
    public boolean isInActiveLoans(String memberId, String materialId) {
        Loan loan = activeLoans.get(materialId);
        return loan != null && loan.getBorrowerId().equals(memberId);
    }

    // The restored Borrowed state only calls this method when a material comes back, so the rest of
    // what a return means in our system (loan status, member's loan count) is done here.
    public void removeActiveLoan(String memberId, String materialId) {
        if (!isInActiveLoans(memberId, materialId)) {
            return;
        }
        Loan loan = activeLoans.remove(materialId);
        loan.setStatus("returned");
        Member borrower = members.getMember(loan.getBorrowerId());
        if (borrower != null) {
            borrower.decrementCurrentLoanNum();
        }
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
}
