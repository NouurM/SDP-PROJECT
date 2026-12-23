/** A library operation wrapped as an object (Command pattern). */
public interface LibraryCommand {
    LibraryEvent execute();
}
