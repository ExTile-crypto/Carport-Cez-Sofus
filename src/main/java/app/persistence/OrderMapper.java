package app.persistence;

import app.dto.OrderLineDTO;
import app.entities.Order;
import app.entities.OrderLine;
import app.exceptions.DatabaseException;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class OrderMapper {
ConnectionPool connectionPool;
    public OrderMapper(ConnectionPool connectionPool){
        this.connectionPool=connectionPool;

    }

    public void createOrderLines(UUID orderId, List<OrderLine> lines) throws DatabaseException{
        String query = "INSERT INTO order_lines (order_id, material_id, quantity, description) VALUES (?,?,?,?)";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)){

            for (OrderLine line : lines) {
                preparedStatement.setObject(1, orderId);
                preparedStatement.setObject(2, line.getMaterialId());
                preparedStatement.setObject(3, line.getQuantity());
                preparedStatement.setObject(4, line.getDescription());
                preparedStatement.addBatch();
            }
            preparedStatement.executeBatch();

        } catch (SQLException e) {
            throw new DatabaseException("Kunne ikke lave orderlines", e);
        }
    }
    public void updateOrderDimensions(UUID orderId, int width, int length, List<OrderLine> updateLines) throws DatabaseException {

        String updateOrderQuery = "UPDATE orders SET width = ?, length = ? WHERE order_id = ?";
        String deleteOldLinesQuery = "DELETE FROM order_lines WHERE order_id = ?";
        String insertNewLineQuery = "INSERT INTO order_lines (order_id, material_id, quantity, description) VALUES (?,?,?,?)";

        try(Connection connection = connectionPool.getConnection()){
            connection.setAutoCommit(false);
            try(PreparedStatement updateOrderStatement = connection.prepareStatement(updateOrderQuery);
                PreparedStatement deleteOldLinesStatement = connection.prepareStatement(deleteOldLinesQuery);
                PreparedStatement insertNewLinesStatement = connection.prepareStatement(insertNewLineQuery)){


            updateOrderStatement.setInt(1, width);
            updateOrderStatement.setInt(2, length);
            updateOrderStatement.setObject(3, orderId);
            updateOrderStatement.executeUpdate();

                deleteOldLinesStatement.setObject(1, orderId);
                deleteOldLinesStatement.executeUpdate();

            for (OrderLine line : updateLines){
                insertNewLinesStatement.setObject(1,orderId);
                insertNewLinesStatement.setObject(2, line.getMaterialId());
                insertNewLinesStatement.setInt(3, line.getQuantity());
                insertNewLinesStatement.setString(4, line.getDescription());
                insertNewLinesStatement.addBatch();
            }

            insertNewLinesStatement.executeBatch();

            connection.commit();


        } catch (SQLException e) {
                connection.rollback();
                throw new DatabaseException("Kunne ikke opdatere ordre", e);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Kunne ikke opdatere ordre", e);
        }
    }


    public UUID createOrder(Order order) throws DatabaseException {
        String query = "INSERT INTO orders (customer_id, width, length) VALUES (?,?,?) RETURNING order_id";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)){
            UUID orderId;

                preparedStatement.setObject(1, order.getCustomerId());
                preparedStatement.setInt(2, order.getWidth());
                preparedStatement.setInt(3, order.getLength());
                try (ResultSet rs = preparedStatement.executeQuery()){
                    rs.next();
                    orderId = (UUID) rs.getObject("order_id");
                }
                return orderId;

            } catch (SQLException e) {
            throw new DatabaseException("Couldnt create a new order", e);
        }
    }
    public void updateRequestStatus(UUID orderid, String status) throws DatabaseException {
        String query = "UPDATE orders SET status = ? WHERE order_id = ?";
        try (Connection connection = connectionPool.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)){

            preparedStatement.setString(1, status);
            preparedStatement.setObject(2, orderid);
            preparedStatement.executeUpdate();


        } catch (SQLException e) {
            throw new DatabaseException("Kunne ikke opdatere status", e);
        }
    }
    public Order getOrderById(UUID orderId) throws DatabaseException {
        String query = "SELECT order_id, customer_id, salesperson_id, width, length, " +
                "status, sales_price, creation_date " +
                "FROM orders WHERE order_id = ?";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setObject(1, orderId);

            try(ResultSet rs = ps.executeQuery()) {
                if (!rs.next()){
                    return null;
                }

                return createOrderFromRow(rs);
            }
            } catch (SQLException e) {
                throw new DatabaseException("Kunne ikke finde ordre", e);
            }
        }


    public void setSalePrice(UUID orderId, BigDecimal price, UUID salesperson) throws DatabaseException {
        String query = "UPDATE orders SET sales_price = ?, salesperson_id = ? WHERE order_id = ?";

        try (Connection connection = connectionPool.getConnection();
        PreparedStatement ps = connection.prepareStatement(query)){

            ps.setBigDecimal(1, price);
            ps.setObject(2, salesperson);
            ps.setObject(3,orderId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Kunne ikke sætte pris.", e);
        }
    }

    public List<Order> getAllOrders() throws DatabaseException {
        String query = "SELECT order_id, customer_id, salesperson_id, width, length, " +
                "status, sales_price, creation_date " +
                "FROM orders ORDER BY creation_date DESC";
        List<Order> orders = new ArrayList<>();

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {


            while (rs.next()) {

                orders.add(createOrderFromRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Kunne ikke hente ordrer", e);
        }
        return orders;
    }

// Helper that returns order from row
    private Order createOrderFromRow(ResultSet rs) throws SQLException {
        UUID orderId = rs.getObject("order_id", UUID.class);
                UUID customerId = rs.getObject("customer_id", UUID.class);
                UUID salespersonId = rs.getObject("salesperson_id", UUID.class);
                int width = rs.getInt("width");
                int length = rs.getInt("length");
                String status = rs.getString("status");
                BigDecimal salesPrice = rs.getBigDecimal("sales_price");
                LocalDateTime creationDate = rs.getTimestamp("creation_date").toLocalDateTime();

                return new Order(orderId, customerId, salespersonId, width, length,
                        status, salesPrice, creationDate);
            }


        public List<Order> getOrdersByCustomer(UUID customer_id) throws DatabaseException {
            String query = "SELECT order_id, customer_id, salesperson_id, width, length, status, sales_price, creation_date FROM orders WHERE customer_id = ? ORDER BY creation_date DESC";

            List<Order> customerOrders = new ArrayList<>();


            try (Connection connection = connectionPool.getConnection();

                 PreparedStatement ps = connection.prepareStatement(query)) {

                ps.setObject(1, customer_id);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        customerOrders.add(createOrderFromRow(rs));
                    }
                }

            } catch (SQLException e) {
                throw new DatabaseException("Could not fetch the customer's orders", e);
            }
            return customerOrders;
        }

        public List<Order> getOrdersByStatus(String status) throws DatabaseException {
            String query = "SELECT order_id, customer_id, salesperson_id, width, length, status, sales_price, creation_date FROM orders WHERE status = ? ORDER BY creation_date DESC";

            List<Order> orders = new ArrayList<>();

            try (Connection connection = connectionPool.getConnection();

                 PreparedStatement ps = connection.prepareStatement(query)) {

                ps.setObject(1, status);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        orders.add(createOrderFromRow(rs));
                    }
                }

            } catch (SQLException e) {
                throw new DatabaseException("Could not fetch the customer's orders", e);
            }
            return orders;
        }


            // Tilføj ny transaktionslog tabel for at logge sælger der bekræftede transaktionen, tidspunkt?
    public void confirmPayment(UUID orderId) throws DatabaseException{
        String checkStatus = "SELECT status FROM orders WHERE order_id = ? FOR UPDATE";
        String updateStatus = "UPDATE orders SET status = 'payment_confirmed' WHERE order_id = ?";

        try (Connection connection = connectionPool.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement ps1 = connection.prepareStatement(checkStatus);
                 PreparedStatement ps2 = connection.prepareStatement(updateStatus);) {

                ps1.setObject(1, orderId);
                ResultSet rs = ps1.executeQuery();
                rs.next();
                String status = rs.getString("status");

                if (!status.equals("payment_sent")) {
                    connection.rollback();
                    return;
                }
                ps2.setObject(1, orderId);
                ps2.executeUpdate();
                connection.commit();

            } catch (SQLException e) {
            connection.rollback();
            throw new DatabaseException("Kunne ikke bekræfte betaling",e);
        }
    } catch (SQLException e) {
            throw new DatabaseException("Kunne ikke bekræfte betaling", e);
        }
    }

    public void customerPayInvoice(UUID orderId) throws DatabaseException {
        String query = "UPDATE orders SET status = ? WHERE order_id = ?";

        try (Connection connection = connectionPool.getConnection()) {
            PreparedStatement ps1 = connection.prepareStatement(query);
                ps1.setString(1, "payment_sent");
                ps1.setObject(2, orderId);
                ps1.executeUpdate();

        } catch (SQLException e) {
            throw new DatabaseException("Kunne ikke bekræfte betaling",e);
        }
    }

    public List<OrderLineDTO> getOrderLinesByOrderID(UUID orderId) throws DatabaseException {
        String query = "SELECT m.name, m.length, m.unit, m.price, ol.quantity, ol.description FROM order_lines ol JOIN materials m ON ol.material_id = m.material_id " +
                "WHERE ol.order_id = ?";

        List<OrderLineDTO> orderLines = new ArrayList<>();

        try (Connection connection = connectionPool.getConnection();
        PreparedStatement ps = connection.prepareStatement(query)){

            ps.setObject(1, orderId);

            try (ResultSet rs = ps.executeQuery()){

                while(rs.next()){
                    String name = rs.getString("name");
                    String unit = rs.getString("unit");
                    int length = rs.getInt("length");
                    BigDecimal price = rs.getBigDecimal("price");
                    int quantity = rs.getInt("quantity");
                    String description = rs.getString("description");

                    BigDecimal linePrice = price.multiply(BigDecimal.valueOf(quantity));

                    orderLines.add(new OrderLineDTO(name,length,quantity,description,linePrice,unit));
                }

            }
        } catch (SQLException e){
            throw new DatabaseException("Kunne ikke hente stykliste", e);
        }
        return orderLines;
    }
}


