import java.util.LinkedHashMap;
import java.util.Map;

public class MaterialsAggregate implements Aggregate {
    // LinkedHashMap keeps materials in the order they were added.
    private final Map<String, LibraryMaterial> materials;

    public MaterialsAggregate() {
        this.materials = new LinkedHashMap<>();
    }

    @Override
    public Iterator createIterator() {
        return new MaterialIterator(materials);
    }

    public void insertMaterial(LibraryMaterial material) {
        if (materials.containsKey(material.getId())) {
            throw new IllegalStateException("Material already exists.");
        }
        materials.put(material.getId(), material);
    }

    public LibraryMaterial getMaterial(String materialId) {
        return materials.get(materialId);
    }

    public boolean materialExists(String id) {
        return materials.containsKey(id);
    }
}
