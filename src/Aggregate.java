/** A collection that can hand out an Iterator over its items (Iterator pattern). */
public interface Aggregate {
    Iterator createIterator();
}
