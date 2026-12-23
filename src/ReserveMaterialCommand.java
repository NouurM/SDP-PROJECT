public class ReserveMaterialCommand extends MaterialCommand {
    public ReserveMaterialCommand(LibraryModel model, Member member, LibraryMaterial material) {
        super(model, member, material);
    }

    @Override
    public LibraryEvent execute() {
        return model.requestReservation(member, material);
    }
}
