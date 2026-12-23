import java.util.ArrayDeque;
import java.util.Deque;

/** The invoker: runs commands and keeps the ones that succeeded on a stack, so the last one can be undone. */
public class CommandInvoker {
    private final Deque<LibraryCommand> history = new ArrayDeque<>(); // a stack: the latest command is on top

    public LibraryEvent execute(LibraryCommand command) {
        LibraryEvent event = command.execute();
        if (!event.isError()) {
            history.push(command);
        }
        return event;
    }

    // Only the top command counts: undoing an older one first could break what came after it.
    public boolean canUndo() {
        return !history.isEmpty() && history.peek().canUndo();
    }

    /** Undoes the latest command and takes it off the stack. Call it only when canUndo() is true. */
    public LibraryEvent undo() {
        LibraryEvent event = history.element().undo();
        if (!event.isError()) {
            history.pop();
        }
        return event;
    }
}
