import java.util.Map;

public class MaterialIterator implements Iterator {
    private final java.util.Iterator<LibraryMaterial> it;

    public MaterialIterator(Map<String, LibraryMaterial> materials) {
        this.it = materials.values().iterator();
    }

    @Override
    public boolean hasNext() {
        return it.hasNext();
    }

    @Override
    public Object Next() {
        return it.next();
    }
}
