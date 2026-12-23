import java.io.PrintStream;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * The text screen (the V in MVC). It only prints: it reads no input and knows nothing about the
 * controller. Results of actions are printed by the LibraryMemberNotice observer, not here.
 */
public class LibraryView {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final PrintStream out;

    public LibraryView(PrintStream out) {
        this.out = out;
    }

    // ---------- menu and messages ----------

    public void showWelcome() {
        out.println("Welcome to the library. Type a number and press Enter.");
    }

    public void showMenu() {
        out.println();
        out.println("=========== LIBRARY ===========");
        out.println(" Materials   1. List all     2. Search by title   3. Add a material");
        out.println(" Members     4. List all     5. Register          6. Change policy");
        out.println(" Loans       7. Borrow       8. Return            11. A member's loans");
        out.println(" Reserving   9. Reserve      10. Cancel reservation");
        out.println(" Staff       12. Activity log   13. Undo last action   0. Exit");
    }

    public void showPrompt(String prompt) {
        out.print(prompt + ": ");
    }

    public void showMessage(String message) {
        out.println(message);
    }

    public void newLine() {
        out.println();
    }

    // ---------- data ----------

    public void showMaterials(List<LibraryMaterial> materials) {
        if (materials.isEmpty()) {
            out.println("  No materials yet.");
            return;
        }
        out.printf("  %-12s %-30s %-8s %-10s %s%n", "ID", "Title", "Type", "State", "Queue");
        for (LibraryMaterial m : materials) {
            out.printf("  %-12s %-30s %-8s %-10s %d%n",
                    m.getId(), shorten(m.getTitle(), 30), m.getType(), m.getStateEnum(), m.getReservationCount());
        }
    }

    // result is null when no material has the title
    public void showSearchResult(LibraryMaterial result) {
        if (result == null) {
            out.println("  No material has that title. (Spaces and capital letters don't matter.)");
            return;
        }
        out.printf("  Found: %s | %s | %s | %s%n", result.getId(), result.getTitle(), result.getType(), result.getStateEnum());
    }

    public void showMembers(List<Member> members) {
        if (members.isEmpty()) {
            out.println("  No members yet.");
            return;
        }
        out.printf("  %-11s %-20s %-8s %s%n", "ID", "Name", "Limit", "On loan");
        for (Member m : members) {
            out.printf("  %-11s %-20s %-8d %d%n", m.getId(), shorten(m.getName(), 20),
                    m.getPolicy().getLoanLimit(), m.getNumOfCurrentLoans());
        }
    }

    // titles maps each material ID to its title
    public void showLoans(List<Loan> loans, Map<String, String> titles) {
        if (loans.isEmpty()) {
            out.println("  No loans yet.");
            return;
        }
        out.printf("  %-8s %-12s %-30s %-11s %-11s %s%n", "Loan", "Material", "Title", "Borrowed", "Due", "Status");
        for (Loan loan : loans) {
            out.printf("  %-8s %-12s %-30s %-11s %-11s %s%n", loan.getLoanId(), loan.getBorrowedId(),
                    shorten(titles.getOrDefault(loan.getBorrowedId(), ""), 30),
                    loan.getBorrowDate().format(DATE), loan.getDueDate().format(DATE), loan.getStatus());
        }
    }

    public void showActivityLog(List<LibraryEvent> events) {
        if (events.isEmpty()) {
            out.println("  Nothing has happened yet.");
            return;
        }
        for (LibraryEvent event : events) {
            String who = event.getMember() == null ? "-" : event.getMember().getId();
            String what = event.getMaterial() == null ? "-" : event.getMaterial().getId();
            out.printf("  %s  %s  %-22s %-10s %-12s %s%n",
                    event.getTimestamp().format(TIME), event.getEventId(), event.getEventType(),
                    who, what, event.getDescription());
        }
    }

    private static String shorten(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 3) + "...";
    }
}
