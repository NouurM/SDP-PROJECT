// Note From me (<:) : This is only an empty implementation cause i needed your class in my code
// Ziad Elsisi
import java.time.LocalDateTime;
import java.util.ArrayList ;

public class LibraryDataBase {
    public void insertMember(Member member){
        return;

    }
    public LibraryMaterial getMaterial(String materialID ) { // Search by id
        return new LibraryMaterial() ;
    }
    public ArrayList<LibraryMaterial> getAllMaterials( ) { // List All material
        return new ArrayList<LibraryMaterial>() ;
    }
    public void insertActiveLoan (Loan loan ,LoanKey loanKey) {
        return;
    }
    public Member getMember(String memberId){
        return new Member("",new BorrowingPolicy()) ;
    }

    public Loan getLoan(Member borrower , LibraryMaterial returnedMaterial){
        return new Loan(LocalDateTime.now(),LocalDateTime.now(),borrower,returnedMaterial,"_");
    }
    public void removeActiveLoan(Loan loan) {

    }
    public ArrayList<Loan> getAllMemberLoans (Member member) { // It traverses the member's loans and print it
        return new ArrayList<Loan>();
    }

}
