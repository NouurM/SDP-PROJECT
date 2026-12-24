/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */

/**
 *
 * @author nouur_mohaamed
 */
public interface MaterialState {
     public LibraryEvent borrowMaterial(Member member);
    public LibraryEvent returnMaterial (Member member);
    public LibraryEvent ReserveMaterial(Member member);
    public LibraryEvent completeReservation (Member member);
    public LibraryEvent declineReservation (Member member);
}
