import java.util.ArrayDeque;
import java.util.Queue;

/** A book or journal. Its behaviour depends on its current state (State pattern). */
public class LibraryMaterial {
    private static int materialIdCounter = 0;

    private final String materialId;
    private final String title;
    private final String type;
    private MaterialState currentState;
    private States stateEnum;
    private final Queue<Reservation> reservationQueue = new ArrayDeque<>();
    private Loan currentLoan;

    public LibraryMaterial(String title, String type) { // the id is generated, never passed in
        this.materialId = generateMaterialId();
        this.title = title;
        this.type = type;
        setState(new Available(this));
    }

    private static String generateMaterialId() {
        materialIdCounter++;
        return String.format("Material%03d", materialIdCounter);
    }

    public String getId() {
        return materialId;
    }

    public String getTitle() {
        return title;
    }

    public String getType() {
        return type;
    }

    // ---------- state ----------

    // Sets the state object and updates stateEnum from it in the same step.
    public void setState(MaterialState state) {
        this.currentState = state;
        this.stateEnum = state.getStateEnum();
    }

    public States getStateEnum() {
        return stateEnum;
    }

    // Sets the state by its enum value; the matching state object is created here,
    // so currentState and stateEnum always agree.
    public void setStateEnum(States state) {
        switch (state) {
            case AVAILABLE: setState(new Available(this)); break;
            case Borrowed:  setState(new Borrowed(this));  break;
            case RESERVED:  setState(new Reserved(this));  break;
        }
    }

    // ---------- current loan ----------

    public Loan getCurrentLoan() {
        return currentLoan;
    }

    public void addMaterialLoan(Loan loan) {
        this.currentLoan = loan;
    }

    // called when the material is returned, so currentLoan never points at a finished loan
    public void removeMaterialLoan() {
        this.currentLoan = null;
    }

    // ---------- reservation queue ----------

    public boolean isReserver(Member member) {
        if (member == null) {
            return false;
        }
        for (Reservation reservation : reservationQueue) {
            if (member.getId().equals(reservation.getMemberId())) {
                return true;
            }
        }
        return false;
    }

    // true when this member is first in the queue
    public boolean isNextReserver(Member member) {
        Reservation next = reservationQueue.peek();
        return member != null && next != null && next.getMemberId().equals(member.getId());
    }

    public void addReservation(Reservation reservation) {
        if (!reservationQueue.contains(reservation)) {
            reservationQueue.offer(reservation);
        }
    }

    public void removeReservation(Reservation reservation) {
        reservationQueue.remove(reservation);
    }

    public Reservation getNextReservation() {
        return reservationQueue.peek();
    }

    public int getReservationCount() {
        return reservationQueue.size();
    }

    // ---------- operations: each one is handed to the current state ----------

    public LibraryEvent borrowMaterial(Member member) {
        return currentState.borrowMaterial(member);
    }

    public LibraryEvent returnMaterial(Member member) {
        return currentState.returnMaterial(member);
    }

    public LibraryEvent reserveMaterial(Member member) {
        return currentState.reserveMaterial(member);
    }

    public LibraryEvent completeReservation(Member member) {
        return currentState.completeReservation(member);
    }

    public LibraryEvent declineReservation(Member member) {
        return currentState.declineReservation(member);
    }
}
