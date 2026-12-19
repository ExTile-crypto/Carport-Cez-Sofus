package app.persistence;

import app.entities.Material;
import app.exceptions.DatabaseException;
import app.persistence.ConnectionPool;
import app.persistence.MaterialMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import app.persistence.DatabaseTestBefore;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MaterialMapperTest extends DatabaseTestBefore {

    private static MaterialMapper materialMapper;

    @BeforeAll
    static void createMapper() {
        materialMapper = new MaterialMapper(connectionPool);
    }
    @Test
    void getAllMaterialsReturnsAllMaterialsInTheDatabase() throws DatabaseException {
        // Opretter mapper med connection til testskemaet.
        MaterialMapper materialMapper = new MaterialMapper(connectionPool);

        // Henter alle materialer fra testskemaet.
        List<Material> materials = materialMapper.getAllMaterials();

        // 2 materialer indsat i teskskemaet, så vi forventer at få 2 tilbage.
        assertEquals(2, materials.size());
    }
}
