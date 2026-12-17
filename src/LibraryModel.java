import java.util.ArrayList ;
import java.time.LocalDateTime;

public class LibraryModel {
    private LibraryDataBase DataBase ;
    public LibraryModel(LibraryDataBase DataBase){
        this.DataBase = DataBase ; /* pass the database to the constructor */
    }
    public LibraryEvent registerMember( String name ,BorrowingPolicy borrowingPolicy){
        Member newMember = new Member(name , borrowingPolicy); //Create the member

        DataBase.insertMember(newMember); // Add to the Data Base

        return new LibraryEvent("_",new EventType(),newMember,"Register"); // Return its event (eventId Is still messing and its type too)
    }
    public LibraryMaterial searchMaterialById(String title) { // Get one material using its Id
        return DataBase.getMaterial(title);
    }
    public ArrayList<LibraryMaterial> listMaterials() { // List all Materials inside our database
        return DataBase.getAllMaterials();
    }
    public LibraryEvent borrowMaterial(String borrowedMaterialId , String borrowerId){
        Member borrower = DataBase.getMember(borrowerId); // Get The member Object by its ID
        LibraryMaterial borrowedMaterial = DataBase.getMaterial(borrowedMaterialId); // Get Material Object by its ID
        Loan newLoan = new Loan(LocalDateTime.now(),LocalDateTime.now().plusDays(14),borrower,borrowedMaterial,"_");// Due Date is 14 days Later
        DataBase.insertActiveLoan(newLoan,new LoanKey()); // Still don't know what's  loan key ;
        return new LibraryEvent("_",new EventType(),borrower,borrowedMaterial,"Borrow");

    }
    public LibraryEvent returnMaterial(String returnedMaterialId , String borrowerId) { // Traversing Loans will be faster
        Member borrower = DataBase.getMember(borrowerId); // Get The member Object by its ID
        LibraryMaterial returnedMaterial = DataBase.getMaterial(returnedMaterialId);// Get Material Object by its ID
        Loan loan = DataBase.getLoan(borrower,returnedMaterial);
        // loan.terminate()
        DataBase.removeActiveLoan(loan); // Why we will need Key ?
        return new LibraryEvent("_",new EventType(),borrower,returnedMaterial,"Return");


    }
    public ArrayList<Loan> listMemberLoans (String memberId){
        Member member = DataBase.getMember(memberId);
        return DataBase.getAllMemberLoans(member);
    }
    public LibraryEvent requestReservation(String memberId , String libraryMaterialId){
        Member member = DataBase.getMember(memberId); // Get The member Object by its ID
        LibraryMaterial libraryMaterial = DataBase.getMaterial(libraryMaterialId); // Get Material Object by its ID
        // Create New Reservation Here --> Add itself in member and in material
        return new LibraryEvent("_",new EventType(),member,libraryMaterial,"Create Reservation");

    }
    public LibraryEvent cancelReservation(String memberId , String libraryMaterialId){
        Member member = DataBase.getMember(memberId); // Get The member Object by its ID
        LibraryMaterial libraryMaterial = DataBase.getMaterial(libraryMaterialId); // Get Material Object by its ID
        // Use  the member ID and the material to find the reservation and then cancel it
        return new LibraryEvent("_",new EventType(),member,libraryMaterial,"Cancel Reservation");

    }
    public LibraryEvent completeReservation(String memberId , String libraryMaterialId){
        Member member = DataBase.getMember(memberId); // Get The member Object by its ID
        LibraryMaterial libraryMaterial = DataBase.getMaterial(libraryMaterialId); // Get Material Object by its ID
        // Use  the member ID and the material to find the reservation and then complete it
        return new LibraryEvent("_",new EventType(),member,libraryMaterial,"complete Reservation");

    }

    public LibraryEvent attachPolicy( String memberId ,BorrowingPolicy borrowingPolicy){
        Member member = DataBase.getMember(memberId); // Get The member Object by its ID
        member.setPolicy(borrowingPolicy);
        return new LibraryEvent("_",new EventType(),member,"attaching Policy"); // Return its event (eventId Is still messing and its type too)
    }


}
