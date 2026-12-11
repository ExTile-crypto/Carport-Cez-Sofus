package app.services;

import app.entities.Order;
import app.entities.OrderLine;
import app.exceptions.DatabaseException;
import app.persistence.ConnectionPool;
import app.persistence.OrderMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class OrderService {

    private final OrderMapper orderMapper;

    public OrderService(OrderMapper orderMapper,
                        ConnectionPool connectionPool) {

        this.orderMapper = orderMapper;
    }

    public void createOrder(Order order,
                            List<OrderLine> lines)
            throws DatabaseException {

        UUID orderId = orderMapper.createOrder(order);

        orderMapper.createOrderLines(orderId, lines);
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
