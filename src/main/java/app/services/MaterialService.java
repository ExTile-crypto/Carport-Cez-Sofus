package app.services;

import app.entities.Material;
import app.exceptions.DatabaseException;
import app.persistence.ConnectionPool;
import app.persistence.MaterialMapper;

import java.util.List;

public class MaterialService {

    private MaterialMapper materialMapper;

    public MaterialService(MaterialMapper materialMapper){

        this.materialMapper= materialMapper;

    }
    public List<Material> getAllMaterials() throws DatabaseException {
    return materialMapper.getAllMaterials();
    }

}
