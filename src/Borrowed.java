/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author nouur_mohaamed
 */
public class Borrowed implements MaterialState {
    private LibraryMaterial libraryMaterial;
    public Borrowed(LibraryMaterial libraryMaterial){
        this.libraryMaterial=libraryMaterial;
    }

    @Override
    public LibraryEvent borrowMaterial(Member member) {
        if(LibraryDataBase.getDB().isInActiveLoans(new LoanKey(member.getId(),libraryMaterial.getId()))){
            // if the borrower wants to double borrow the same book     INVALID OPERATION
            return new LibraryEvent(EventType.BORROW_ERROR,member,this.libraryMaterial,"you already borrowed material with id"+this.libraryMaterial.getId());
        }
        if(this.libraryMaterial.isReserver(member)){
            // if the reserver wants to borrow the book he already reserved     INVALID OPERATION
            return new LibraryEvent(EventType.BORROW_ERROR,member,this.libraryMaterial,"you already reserved material with id"+this.libraryMaterial.getId()+". we'll let you know once it's available");

        }
        else{
            // a member wants to borrow an unavailable book
           return new LibraryEvent(EventType.BORROW_ERROR,member,this.libraryMaterial,"material with id"+this.libraryMaterial.getId()+"is unAvailable.");

        }}

    @Override
    public LibraryEvent returnMaterial(Member member) {
        if(LibraryDataBase.getDB().isInActiveLoans(new LoanKey(member.getId(),libraryMaterial.getId()))){
        // the member want to return the book he borrowed
       LibraryDataBase database=LibraryDataBase.getDB();
       LoanKey loankey=new LoanKey(member.getId(),this.libraryMaterial.getId());
       database.removeActiveLoan(loankey);
       if(this.libraryMaterial.isQueueEmpty()){ // if queue empty then return to the available state (so reservers)
           this.libraryMaterial.setState(new Available(this.libraryMaterial));
           this.libraryMaterial.setStateEnum(States.Available);
       }
       else{
          this.libraryMaterial.setState(new Reserved(this.libraryMaterial)); 
          this.libraryMaterial.setStateEnum(States.Reserved);
       }
       LibraryEvent event= new LibraryEvent(EventType.Material_RETURNED,member,this.libraryMaterial,"material with id "+this.libraryMaterial.getId()+" was returned successfuly.");
       return event;
        }
        else {
            // a member want to return a book he didn't borrow      INVALID OPERATION
            return new LibraryEvent(EventType.RETURN_ERROR,member,this.libraryMaterial,"material with id "+this.libraryMaterial.getId()+" can't be returned if not borrowed first.");
        }
    }

    @Override
    public LibraryEvent completeReservation(Member member) {
        if(this.libraryMaterial.isReserver(member)){
            return new LibraryEvent(EventType.RESERVATION_ERROR,member,this.libraryMaterial,"can't complete reservation,material with id"+this.libraryMaterial.getId()+"is still borrowed");
                   
        }
        else{
            return new LibraryEvent(EventType.RESERVATION_ERROR,member,this.libraryMaterial,"there's no reservation of material with id"+this.libraryMaterial.getId()+"to complete");
                    
        }
    }

    @Override
    public LibraryEvent declineReservation(Member member) {
 if(this.libraryMaterial.isReserver(member)){
     this.libraryMaterial.removeReservation(new Reservation(member.getId(),this.libraryMaterial.getId()));
     return new LibraryEvent(EventType.RESERVATION_CANCELLED,member,this.libraryMaterial,"material with id"+this.libraryMaterial.getId()+"'s reservation was cancelled successfuly"); }
        else{
            return new LibraryEvent(EventType.RESERVATION_ERROR,member,this.libraryMaterial,"there's no reservation of material with id"+this.libraryMaterial.getId()+"to cancel");
                    
        } }

    @Override
    public LibraryEvent ReserveMaterial(Member member) {
Reservation reservation = new Reservation(member.getId(),this.libraryMaterial.getId());
this.libraryMaterial.addReservation(reservation);
LibraryEvent event = new LibraryEvent(EventType.Material_RESERVED,member,this.libraryMaterial,"material with id"+this.libraryMaterial.getId()+"is reserved sucessfully");
return event;
    }

}
