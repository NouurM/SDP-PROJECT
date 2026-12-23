import java.util.ArrayList;
import java.util.List;

/** The invoker: runs commands and keeps the ones that succeeded. */
public class CommandHistory {
    private final List<LibraryCommand> history = new ArrayList<>();

    public LibraryEvent execute(LibraryCommand command) {
        LibraryEvent event = command.execute();
        if (!event.isError()) {
            history.add(command);
        }
        return event;
    }

    public List<LibraryCommand> getHistory() {
        return List.copyOf(history); // unmodifiable copy
    }
}
