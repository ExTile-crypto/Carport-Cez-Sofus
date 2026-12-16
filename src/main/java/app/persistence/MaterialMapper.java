package app.persistence;

import app.entities.Material;
import app.exceptions.DatabaseException;

import javax.xml.crypto.Data;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MaterialMapper {

    ConnectionPool connectionPool;

    public MaterialMapper(ConnectionPool connectionPool){
        this.connectionPool=connectionPool;

    }

    public List<Material> getAllMaterials() throws DatabaseException {
        String query = "SELECT material_id, name, type, unit, length, price FROM materials";
        List<Material> materials = new ArrayList<>();

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                UUID materialId = rs.getObject("material_id", UUID.class);
                String name = rs.getString("name");
                String type = rs.getString("type");
                String unit = rs.getString("unit");
                int length = rs.getInt("length");
                BigDecimal price = rs.getBigDecimal("price");

                materials.add(new Material(materialId, name, type, unit, length, price));


            }

        } catch (SQLException e) {
            throw new DatabaseException("Couldnt fetch materials", e);
        }
        return materials;

    }


}
