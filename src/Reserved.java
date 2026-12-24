/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import java.time.LocalDateTime;

public class Reserved implements MaterialState{
        private LibraryMaterial libraryMaterial;
    public Reserved(LibraryMaterial libraryMaterial){
        this.libraryMaterial=libraryMaterial;
    }

    @Override
    public LibraryEvent borrowMaterial(Member member) {
        // any member can't borrow while it's in a transitioning state "RESERVED STATE", he can only reserve.
                    LibraryEvent event =new LibraryEvent(EventType.BORROW_ERROR,member,this.libraryMaterial,"material with id"+this.libraryMaterial.getId()+"is unavailable");
                            return event;

        }

        @Override
        public LibraryEvent returnMaterial(Member member) {
LibraryEvent event =new LibraryEvent(EventType.RETURN_ERROR,member,this.libraryMaterial,"material with id"+this.libraryMaterial.getId()+"can't be returned without borrowing it first");
                            return event;        }

        @Override
        public LibraryEvent ReserveMaterial(Member member) {
            if(this.libraryMaterial.isReserver(member)){
                // a reserver can't re reserve a material 
               LibraryEvent event =new LibraryEvent(EventType.RESERVATION_ERROR,member,this.libraryMaterial,"material with id"+this.libraryMaterial.getId()+"is already reserved.");
                            return event;
            }
            else{
                Reservation reservation = new Reservation(member.getId(),this.libraryMaterial.getId());
                this.libraryMaterial.addReservation(reservation);
                 LibraryEvent event =new LibraryEvent(EventType.Material_RESERVED,member,this.libraryMaterial,"material with id"+this.libraryMaterial.getId()+"is reserved sucessfully.");
                            return event;
            }
        }

        @Override
        public LibraryEvent completeReservation(Member member) {
            if(this.libraryMaterial.isReserver(member)){
    LibraryDataBase database = LibraryDataBase.getDB();
    this.libraryMaterial.removeReservation(new Reservation(member.getId(),this.libraryMaterial.getId()));
    LocalDateTime now = LocalDateTime.now();
    // when creating loan a loan id is automatically created for the loan
    Loan loan = new Loan(now,now.plusDays(30),member,this.libraryMaterial,"borrowed");
    LoanKey loanKey= new LoanKey(member.getId(),this.libraryMaterial.getId());
    // use the automatically created loan to store the loan in database
    database.insertLoan(loan);
    database.insertActiveLoan(loanKey, loan);
    this.libraryMaterial.setState(new Borrowed(this.libraryMaterial));
    this.libraryMaterial.setStateEnum(States.Borrowed);
return new LibraryEvent(EventType.RESERVATION_FULFILLED,member,this.libraryMaterial,"reservation fullfilled and material with id"+this.libraryMaterial.getId()+"is borrowed sucessfully.");
            }
            else{
                return new LibraryEvent(EventType.RESERVATION_ERROR,member,this.libraryMaterial,"material with id"+this.libraryMaterial.getId()+"is not reserved to be completed ");
            }
        }

        @Override
        public LibraryEvent declineReservation(Member member) {
    if(this.libraryMaterial.isReserver(member)){
    this.libraryMaterial.removeReservation(new Reservation(member.getId(),this.libraryMaterial.getId()));
return new LibraryEvent(EventType.RESERVATION_CANCELLED,member,this.libraryMaterial,"material with id"+this.libraryMaterial.getId()+"'s reservation is cancelled sucessfully.");
            }
            else{
                return new LibraryEvent(EventType.RESERVATION_ERROR,member,this.libraryMaterial,"there's no reservation of material with id"+this.libraryMaterial.getId()+"to cancel");
            }
                    }
    }
