public class CompleteReservationCommand extends MaterialCommand {
    public CompleteReservationCommand(LibraryModel model, Member member, LibraryMaterial material) {
        super(model, member, material);
    }

    @Override
    public LibraryEvent execute() {
        return model.completeReservation(member, material);
    }
}
