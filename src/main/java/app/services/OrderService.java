package app.services;

import app.dto.OrderLineDTO;
import app.entities.Order;
import app.entities.OrderLine;
import app.exceptions.DatabaseException;
import app.persistence.ConnectionPool;
import app.persistence.OrderMapper;

import javax.xml.crypto.Data;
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

    public List<OrderLineDTO> getOrderLinesById(UUID orderId) throws DatabaseException{
        return orderMapper.getOrderLinesByOrderID(orderId);
    }
    public BigDecimal calcPartialCost(List<OrderLineDTO> orderLines){
        BigDecimal partialCost = BigDecimal.ZERO;

        for (OrderLineDTO line : orderLines){
            partialCost = partialCost.add(line.getLinePrice());
        }
        return partialCost;

    }

    public List<Order> getAllOrder()
            throws DatabaseException {

        return orderMapper.getAllOrders();
    }

    public void updateRequestStatus(UUID orderId,
                                    String status)
            throws DatabaseException {
        String currentStatus = getOrderById(orderId).getStatus();

        if(status.equals("payment_confirmed") && currentStatus.equals("payment_sent") ){
            orderMapper.confirmPayment(orderId);
            return;
        }
        if (status.equals("delivered") && currentStatus.equals("payment_confirmed")){
            orderMapper.updateRequestStatus(orderId, status);
            return;
        }
        if(status.equals("offer_sent") && currentStatus.equals("request")){
            orderMapper.updateRequestStatus(orderId, status);
            return;
        }

return;
    }

    public void setSalesPrice(UUID orderId, BigDecimal price, UUID salespersonId) throws DatabaseException {

        orderMapper.setSalePrice(orderId,price,salespersonId);

    }

    public boolean customerPayInvoice(UUID orderId) throws DatabaseException {
        orderMapper.customerPayInvoice(orderId);
        return true;
    }
    public boolean confirmPayment(UUID orderId, UUID salespersonId) throws DatabaseException, SQLException {
        orderMapper.confirmPayment(orderId);
        return true;
    }
}
