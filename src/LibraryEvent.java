import java.time.LocalDateTime;

/**
 * Something that happened in the library: what, to whom, to which material, and when.
 * The controller hands every event to its observers.
 *
 * @author nouur_mohaamed
 */
public class LibraryEvent {
    private static int eventIdCounter = 0;

    private final String eventId;
    private final EventType eventType;
    private final LocalDateTime timestamp;
    private final Member member;
    private final LibraryMaterial material;
    private final String description;

    public LibraryEvent(EventType eventType, Member member, String description) {
        this(eventType, member, null, description);
    }

    public LibraryEvent(EventType eventType, Member member, LibraryMaterial material, String description) {
        this.eventId = generateEventId();
        this.eventType = eventType;
        this.member = member;
        this.material = material;
        this.description = description;
        this.timestamp = LocalDateTime.now();
    }

    private static String generateEventId() {
        eventIdCounter++;
        return String.format("Event%03d", eventIdCounter);
    }

    public String getEventId() {
        return eventId;
    }

    public EventType getEventType() {
        return eventType;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public Member getMember() {
        return member;
    }

    public LibraryMaterial getMaterial() {
        return material;
    }

    public String getDescription() {
        return description;
    }

    public boolean isError() {
        return eventType.isError();
    }
}
