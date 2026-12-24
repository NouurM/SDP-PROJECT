/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author nouur_mohaamed
 */
import java.time.LocalDateTime;

public class Loan {
    private String loanId;
    private LocalDateTime borrowDate;
    private LocalDateTime dueDate;
    private String borrowerId;
    private String borrowedId;
    private String status;
    private static int loanIdIterator=0;

    // The supplied state classes pass the member and the material themselves, not their ids.
    public Loan(LocalDateTime borrowDate, LocalDateTime dueDate, Member borrower, LibraryMaterial borrowed, String status) {
        this.loanId = generateLoanId();
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.borrowerId = borrower.getId();
        this.borrowedId = borrowed.getId();
        this.status = status;
        borrower.addMemberLoan(this); // Added: counts the loan, which Member.canBorrow relies on
    }
        private String generateLoanId(){
        loanIdIterator++;
       if(loanIdIterator<10){
         return "Loan00"+loanIdIterator;  
       }
       else if(loanIdIterator<100){
           return "Loan0"+loanIdIterator;  
       }
       else{
           return "Loan"+loanIdIterator;  
       }
    }

    public String getLoanId() {
        return loanId;
    }


    public LocalDateTime getBorrowDate() {
        return borrowDate;
    }


    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public String getBorrowerId() {
        return borrowerId;
    }

    public String getBorrowedId() {
        return borrowedId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Loan{" +
                "loanId='" + loanId + '\'' +
                ", borrowDate=" + borrowDate +
                ", dueDate=" + dueDate +
                ", borrowerId='" + borrowerId + '\'' +
                ", borrowedId='" + borrowedId + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
