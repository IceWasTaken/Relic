package net.iskyla.relic.core.cache;

import net.iskyla.relic.core.model.material.Material;
import org.tinylog.Logger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MaterialCache {

    public static final int DEFAULT_MATERIAL_INDEX = 0;
    private final List<Material> materialList;

    private boolean dirty;

    public MaterialCache() {
        materialList = Collections.synchronizedList(new ArrayList<>());
    }

    public void addMaterial(Material material) {
        materialList.add(material);
        material.setMaterialIndex(materialList.indexOf(material));
        dirty = true;
    }

    public Material getMaterial(int idx) {
        if(materialList.get(idx) == null) {
            Logger.error("Failed to get material from cache.");
        }
        return materialList.get(idx);
    }

    public List<Material> getMaterialsList() {
        return materialList;
    }

    public boolean isDirty() {
        if(dirty) {
            dirty = false;
            return true;
        }
        return false;
    }
}
