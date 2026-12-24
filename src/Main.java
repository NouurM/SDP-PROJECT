import java.util.Scanner;

public class Main {

    private static final Scanner in = new Scanner(System.in); // one Scanner for the whole program
    private static final LibraryView view = new LibraryView(System.out);
    private static final CommandInvoker invoker = new CommandInvoker();
    private static LibraryController controller;

    public static void main(String[] args) {
        LibraryDataBase database = LibraryDataBase.getDB();
        LibraryModel model = new LibraryModel(database);
        controller = new LibraryController(model, view);

        // Observers register themselves with the controller when created.
        new LibraryActivityLog(controller, model);
        LibraryMemberNotice notice = new LibraryMemberNotice(controller, System.out);

        // Sample data, so there is something to try straight away.
        // The notice observer stays quiet during setup; the activity log still records it.
        controller.removeObserver(notice);
        String[][] materials = {
                {"Clean Code", "Book"},
                {"The Pragmatic Programmer", "Book"},
                {"Design Patterns", "Book"},
                {"Introduction to Algorithms", "Book"},
                {"Database System Concepts", "Book"},
                {"IEEE Software", "Journal"},
                {"Communications of the ACM", "Journal"},
        };
        for (String[] m : materials) {
            controller.addMaterial(m[0], m[1]);
        }
        controller.registerMember("Ziad Elsisi", "student");
        controller.registerMember("Moahmmed Salah ", "staff");
        controller.addObserver(notice);

        view.showMessage("Sample data: materials Material001-Material007, members Member001 (student) and Member002 (staff).");

        runMenu();
    }

    // ---------- input helper ----------

    // Shows the prompt and reads one line; returns null when input has ended.
    private static String ask(String prompt) {
        view.showPrompt(prompt); // print the question :
        if (!in.hasNextLine()) { // Waits until you click enter check if there is something written
            view.newLine(); // give him new empty line
            return null; // Return null
        }
        return in.nextLine(); // return the user input
    }

    private static void runMenu() {
        view.showWelcome();
        while (true) {
            view.showMenu();
            String choice = ask("Choice");
            if (choice == null) {
                break; // end of input
            }
            view.newLine();
            switch (choice.trim()) {
                case "1":  controller.showMaterials(); break;
                case "2":  searchItem(); break;
                case "3":  addMaterial(); break;
                case "4":  controller.showMembers(); break;
                case "5":  registerMember(); break;
                case "6":  changePolicy(); break;
                case "7":  borrowItem(); break;
                case "8":  returnItem(); break;
                case "9":  requestReservation(); break;
                case "10": cancelReservation(); break;
                case "11": listLoans(); break;
                case "12": controller.showActivityLog(); break;
                case "13": undo(); break;
                case "0":  view.showMessage("Goodbye."); return;
                default:   view.showMessage("  [!] Please choose a number from the menu.");
            }
        }
        view.showMessage("Goodbye.");
    }

    // ---------- materials ----------

    private static void addMaterial() {
        String title = ask("Title");
        if (title == null) return;
        String type = ask("Type (for example Book or Journal)");
        if (type == null) return;
        invoker.execute(new AddMaterialCommand(controller, title, type));
    }

    private static void searchItem() {
        String title = ask("Title to search for");
        if (title == null) return;
        controller.searchItem(title);
    }


    // ---------- members ----------

    private static void registerMember() {
        String name = ask("Name");
        if (name == null) return;
        String policy = ask("Category (student or staff)");
        if (policy == null) return;
        invoker.execute(new RegisterMemberCommand(controller, name, policy));
    }

    private static void changePolicy() {
        String memberId = ask("Member ID");
        if (memberId == null) return;
        String policy = ask("New category (student or staff)");
        if (policy == null) return;
        invoker.execute(new ChangePolicyCommand(controller, memberId, policy));
    }

    // ---------- loans ----------

    private static void borrowItem() {
        String memberId = ask("Member ID");
        if (memberId == null) return;
        String materialId = ask("Material ID");
        if (materialId == null) return;
        invoker.execute(new BorrowMaterialCommand(controller, memberId, materialId));
    }

    private static void returnItem() {
        String memberId = ask("Member ID");
        if (memberId == null) return;
        String materialId = ask("Material ID");
        if (materialId == null) return;
        LibraryEvent result = invoker.execute(new ReturnMaterialCommand(controller, memberId, materialId));
        if (result != null && !result.isError()) {
            offerToReservers(materialId);
        }
    }

    // After a return, offer the material to each waiting member in turn until one takes it.
    private static void offerToReservers(String materialId) {
        Member next;
        while ((next = controller.getMemberHoldingFor(materialId)) != null) {
            String answer = ask(String.format("%s (%s) reserved this. Do they want it now? (yes/no)",
                    next.getName(), next.getId()));
            if (answer == null) return;
            if (answer.trim().equalsIgnoreCase("yes") || answer.trim().equalsIgnoreCase("y")) {
                invoker.execute(new CompleteReservationCommand(controller, next.getId(), materialId));
                return;
            }
            invoker.execute(new CancelReservationCommand(controller, next.getId(), materialId)); // they pass; the next member is asked
        }
    }

    private static void listLoans() {
        String memberId = ask("Member ID");
        if (memberId == null) return;
        controller.showLoans(memberId);
    }

    // ---------- reservations ----------

    private static void requestReservation() {
        String memberId = ask("Member ID");
        if (memberId == null) return;
        String materialId = ask("Material ID");
        if (materialId == null) return;
        invoker.execute(new ReserveMaterialCommand(controller, memberId, materialId));
    }

    private static void cancelReservation() {
        String memberId = ask("Member ID");
        if (memberId == null) return;
        String materialId = ask("Material ID");
        if (materialId == null) return;
        invoker.execute(new CancelReservationCommand(controller, memberId, materialId));
    }

    // ---------- undo ----------

    private static void undo() {
        if (invoker.canUndo()) {
            invoker.undo();
        } else {
            view.showMessage("  [!] There is nothing that can be undone.");
        }
    }

}