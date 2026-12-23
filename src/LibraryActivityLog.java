import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Observer that keeps a record of every event, with its time, for staff to review. */
public class LibraryActivityLog implements LibraryObserver {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final LibrarySubject subject;
    private final List<String> entries = new ArrayList<>();

    public LibraryActivityLog(LibrarySubject subject) {
        this.subject = subject;
        subject.addObserver(this); // start watching as soon as it is created
    }

    @Override
    public void notify(LibraryEvent event) {
        String who = event.getMember() == null ? "-" : event.getMember().getId();
        String what = event.getMaterial() == null ? "-" : event.getMaterial().getId();
        entries.add(String.format("%s  %s  %-22s %-10s %-12s %s",
                event.getTimestamp().format(TIME), event.getEventId(), event.getEventType(),
                who, what, event.getDescription()));
    }

    public List<String> getEntries() {
        return new ArrayList<>(entries); // a copy, so the log can't be changed from outside
    }

    public void stopWatching() {
        subject.removeObserver(this);
    }
}
