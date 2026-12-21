import java.util.ArrayList;

public class Member {
    private static int memberIdCounter = 0;

    private final String memberId;
    private final String name;
    private BorrowingPolicy policy;
    private int numOfCurrentLoans;
    private final ArrayList<Loan> memberLoans = new ArrayList<>();
    private final ArrayList<Reservation> memberReservations = new ArrayList<>();

    public Member(String name, BorrowingPolicy policy) {
        this.memberId = generateMemberId();
        this.name = name;
        this.policy = policy;
        this.numOfCurrentLoans = 0;
    }

    private static String generateMemberId() {
        memberIdCounter++;
        return String.format("Member%03d", memberIdCounter);
    }

    public String getId() {
        return memberId;
    }

    public String getName() {
        return name;
    }

    public BorrowingPolicy getPolicy() {
        return policy;
    }

    public void setPolicy(BorrowingPolicy policy) {
        this.policy = policy;
    }

    public int getNumOfCurrentLoans() {
        return numOfCurrentLoans;
    }

    public boolean canBorrow() {
        return numOfCurrentLoans < policy.getLoanLimit();
    }

    // ---------- loans ----------

    public void addMemberLoan(Loan loan) {
        if (!memberLoans.contains(loan)) {
            memberLoans.add(loan);
            incrementCurrentLoanNum();
        }
    }

    public void incrementCurrentLoanNum() {
        numOfCurrentLoans++;
    }

    public void decrementCurrentLoanNum() {
        numOfCurrentLoans--;
    }

    // ---------- reservations ----------

    public void addMemberReservation(Reservation reservation) {
        if (reservation != null && !memberReservations.contains(reservation)) {
            memberReservations.add(reservation);
        }
    }

    public void removeMemberReservation(Reservation reservation) {
        memberReservations.remove(reservation);
    }

    public ArrayList<Reservation> getMemberReservations() {
        return new ArrayList<>(memberReservations); // a copy, so callers can't change the member's list
    }
}
