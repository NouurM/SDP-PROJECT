import java.util.HashMap;
import java.util.Map;

public class MaterialsAggregate implements Aggregate {
    private final Map<String, LibraryMaterial> materials;

    public MaterialsAggregate() {
        this.materials = new HashMap<>();
    }

    @Override
    public Iterator createIterator() {
        return new MaterialIterator(materials);
    }

    public void insertMaterial(LibraryMaterial material) {
        // need getMaterialId() getter on LibraryMaterial 
        materials.put(material.getMaterialId(), material);
    }

    public LibraryMaterial getMaterial(String materialId) {
        return materials.get(materialId);
    }

    public boolean materialExists(String id) {
        return materials.containsKey(id);
    }
}
