/** A library operation wrapped as an object (Command pattern). */
public interface LibraryCommand {
    LibraryEvent execute();

    /** by default a command can't be undone. */
    default boolean canUndo() {
        return false;
    }

    /** implement  it only when canUndo() is true. */
    default LibraryEvent undo() {
        throw new UnsupportedOperationException("This command can't be undone.");
    }
}
