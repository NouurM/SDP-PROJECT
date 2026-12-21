/** Implemented by anything that reacts to library events (Observer pattern). */
public interface LibraryObserver {
    // Overloads (does not clash with) Object.notify(), which takes no arguments.
    void notify(LibraryEvent event);
}
