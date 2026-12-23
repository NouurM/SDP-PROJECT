/** A library operation wrapped as an object (Command pattern). */
public interface LibraryCommand {
    LibraryEvent execute();

    /** True when undo() would put the library back as it was. By default a command can't be undone. */
    default boolean canUndo() {
        return false;
    }

    /** Reverses execute(). Call it only when canUndo() is true. */
    default LibraryEvent undo() {
        throw new UnsupportedOperationException("This command can't be undone.");
    }
}
