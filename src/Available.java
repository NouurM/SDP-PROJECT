/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author nouur_mohaamed
 */
import java.time.LocalDateTime;
public class Available implements MaterialState {
    private LibraryMaterial libraryMaterial;
    public Available(LibraryMaterial libraryMaterial){
        this.libraryMaterial=libraryMaterial;
    }

    @Override
    public LibraryEvent borrowMaterial(Member member) {
        if(member.canBorrow()){
                 LibraryDataBase database=LibraryDataBase.getDB();
        LoanKey loanKey=new LoanKey(member.getId(),libraryMaterial.getId()); // under discussion with the team
        LocalDateTime now =LocalDateTime.now();
        Loan loan= new Loan(now,now.plusDays(30),member,libraryMaterial,"borrowed"); // asume borrow duration 30 days
        database.insertLoan(loan);
        database.insertActiveLoan(loanKey, loan);
        LibraryEvent event =new LibraryEvent(EventType.Material_BORROWED,member,this.libraryMaterial,"material with id"+this.libraryMaterial.getId()+"was borrowed sucessfully");
        this.libraryMaterial.setState(new Borrowed(libraryMaterial));
        this.libraryMaterial.setStateEnum(States.Borrowed);
        return event;   
        }
        return new LibraryEvent(EventType.BORROW_ERROR,member,this.libraryMaterial,"material with id"+this.libraryMaterial.getId()+"can't be borrowed because you've reached your borrow limit.");
    }

    @Override
    public LibraryEvent returnMaterial(Member member) {
        LibraryEvent event =new LibraryEvent(EventType.RETURN_ERROR,member,this.libraryMaterial,"material with id"+this.libraryMaterial.getId()+"can't be returned without borrowing it first");
        return event;
    }

    @Override
    public LibraryEvent completeReservation(Member member) {
        LibraryEvent event =new LibraryEvent(EventType.RESERVATION_ERROR,member,this.libraryMaterial,"there's no reservation of material with id"+this.libraryMaterial.getId()+"to complete");
        return event;    }

    @Override
    public LibraryEvent declineReservation(Member member) {
LibraryEvent event =new LibraryEvent(EventType.RESERVATION_ERROR,member,this.libraryMaterial,"there's no reservation of material with id"+this.libraryMaterial.getId()+"to cancel");
        return event;     }

    @Override
    public LibraryEvent ReserveMaterial(Member member) {
LibraryEvent event =new LibraryEvent(EventType.RESERVATION_ERROR,member,this.libraryMaterial,"can't reserve material with id"+this.libraryMaterial.getId()+", it's already available");
        return event;     }

    
}
