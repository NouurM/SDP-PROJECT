/**
 * One state of a library material (State pattern). Each operation behaves differently per state.
 *
 * @author nouur_mohaamed
 */
public interface MaterialState {
    LibraryEvent borrowMaterial(Member member);
    LibraryEvent returnMaterial(Member member);
    LibraryEvent reserveMaterial(Member member);
    LibraryEvent completeReservation(Member member);
    LibraryEvent declineReservation(Member member);
    States getStateEnum(); // which enum value this state stands for
}
