/** Walks a collection one item at a time without exposing how it is stored (Iterator pattern). */
public interface Iterator {
    boolean hasNext();
    Object Next();
}
