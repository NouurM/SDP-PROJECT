/** Observer that passes every event to the model, which keeps them for staff to review. */
public class LibraryActivityLog implements LibraryObserver {
    private final LibrarySubject subject;
    private final LibraryModel model;

    public LibraryActivityLog(LibrarySubject subject, LibraryModel model) {
        this.subject = subject;
        this.model = model;
        subject.addObserver(this); // start watching as soon as it is created
    }

    @Override
    public void notify(LibraryEvent event) {
        model.recordEvent(event);
    }

    public void stopWatching() {
        subject.removeObserver(this);
    }
}
