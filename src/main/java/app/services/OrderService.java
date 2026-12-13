package app.services;

import app.entities.Order;
import app.entities.OrderLine;
import app.exceptions.DatabaseException;
import app.persistence.ConnectionPool;
import app.persistence.OrderMapper;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class OrderService {

    private final OrderMapper orderMapper;

    public OrderService(OrderMapper orderMapper,
                        ConnectionPool connectionPool) {

        this.orderMapper = orderMapper;
    }

    public void createOrder(Order order, List<OrderLine> lines)
            throws DatabaseException {

        UUID orderId = orderMapper.createOrder(order);

        orderMapper.createOrderLines(orderId, lines);
    }

    public void updateOrder(UUID orderId, int width, int length, List<OrderLine> lines) throws SQLException, DatabaseException {

        Order order = orderMapper.getOrderById(orderId);

        if (order == null) {
            throw new DatabaseException("Ordren blev ikke fundet");
        }

        orderMapper.updateOrderDimensions(orderId, width, length, lines);

    }

    public Order getOrderById(UUID orderId) throws DatabaseException {
        return orderMapper.getOrderById(orderId);
    }

    public List<Order> getAllOrder()
            throws DatabaseException {

        return orderMapper.getAllOrders();
    }

    public void updateRequestStatus(UUID orderId,
                                    String status)
            throws DatabaseException {

        orderMapper.updateRequestStatus(orderId, status);
    }

    public void setSalesPrice(UUID orderId, BigDecimal price, UUID salespersonId) throws DatabaseException {

        orderMapper.setSalePrice(orderId,price,salespersonId);

    }
}
