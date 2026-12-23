/** Something observers can watch (Observer pattern). The controller is the library's subject. */
public interface LibrarySubject {
    void addObserver(LibraryObserver observer);
    void removeObserver(LibraryObserver observer);
    void notifyObservers();
}
