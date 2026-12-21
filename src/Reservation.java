import java.util.Objects;

/**
 * A member's place in a material's reservation queue.
 * Two reservations are equal when they name the same member and the same material.
 *
 * @author nouur_mohaamed
 */
public class Reservation {
    private final String memberId;
    private final String materialId;

    public Reservation(Member member, LibraryMaterial material) {
        this.memberId = member.getId();
        this.materialId = material.getId();
    }

    public String getMemberId() {
        return memberId;
    }

    public String getMaterialId() {
        return materialId;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Reservation)) return false;
        Reservation other = (Reservation) obj;
        return memberId.equals(other.memberId) && materialId.equals(other.materialId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(memberId, materialId);
    }

    @Override
    public String toString() {
        return "Reservation{memberId='" + memberId + "', materialId='" + materialId + "'}";
    }
}
