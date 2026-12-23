import java.io.PrintStream;

/** Observer that tells the member at the desk what just happened, one line per event. */
public class LibraryMemberNotice implements LibraryObserver {
    private final LibrarySubject subject;
    private final PrintStream out;

    public LibraryMemberNotice(LibrarySubject subject, PrintStream out) {
        this.subject = subject;
        this.out = out;
        subject.addObserver(this); // start watching as soon as it is created
    }

    @Override
    public void notify(LibraryEvent event) {
        out.println((event.isError() ? "  [!] " : "  [ok] ") + event.getDescription());
    }

    public void stopWatching() {
        subject.removeObserver(this);
    }
}
