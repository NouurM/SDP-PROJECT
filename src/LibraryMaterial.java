/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import java.util.ArrayDeque;
import java.util.Queue;

public class LibraryMaterial {
    private String materialId;
    private String title;
    private String type;
    private MaterialState currentState;
    private States stateEnum; // Added: set by the state classes together with currentState
    private Queue<Reservation> reservationQueue;
    private static int materialIdIterator=0;
    public LibraryMaterial(String materialId,String title,String type){
        this.currentState=new Available(this);
        this.stateEnum=States.Available;
        this.materialId=this.generateMaterialId();
        this.title=title;
        this.type=type;
        this.reservationQueue=new ArrayDeque<>();
    }
        private String generateMaterialId(){
        materialIdIterator++;
       if(materialIdIterator<10){
         return "Material00"+materialIdIterator;  
       }
       else if(materialIdIterator<100){
           return "Material0"+materialIdIterator;  
       }
       else{
           return "Material"+materialIdIterator;  
       }
    }
public String getTitle(){
    return title;
}
    public void setState(MaterialState state){
        this.currentState=state;
    }
    public boolean isReserver(Member member){
        
        return this.reservationQueue.contains(new Reservation(member.getId(),this.getId()));
    }
    public void addReservation(Reservation reservation){
        if(!reservationQueue.contains(reservation)){
        reservationQueue.offer(reservation);
        }
    }
    public void removeReservation(Reservation reservation){
        if(reservationQueue.contains(reservation)){
            reservationQueue.remove(reservation);
        }
    }
    public Reservation getNextReservation(){
        return reservationQueue.peek(); //see first reservation but without removing // return null if the queue is empty
    }
    public LibraryEvent borrowMaterial(Member member){
        return currentState.borrowMaterial(member);
    }
    public LibraryEvent returnMaterial (Member member){
        return currentState.returnMaterial(member);
    }
    public LibraryEvent completeReservation (Member member){
        return currentState.completeReservation(member);
    }
    public LibraryEvent declineReservation (Member member){
        return currentState.declineReservation(member);
    }
    public LibraryEvent ReserveMaterial(Member member){
        return currentState.ReserveMaterial(member);
    }
    public String getId(){
        return materialId;
    }

    // ---------- Added: called by the supplied state classes but missing from the zip ----------

    public void setStateEnum(States stateEnum){
        this.stateEnum=stateEnum;
    }
    public boolean isQueueEmpty(){
        return reservationQueue.isEmpty();
    }

    // ---------- Added: read by our view and controller ----------

    public States getStateEnum(){
        return stateEnum;
    }
    public String getType(){
        return type;
    }
    public int getReservationCount(){
        return reservationQueue.size();
    }
   
}
