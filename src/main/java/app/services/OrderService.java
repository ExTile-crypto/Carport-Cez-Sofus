package app.services;

import app.dto.OrderLineDTO;
import app.entities.Order;
import app.entities.OrderLine;
import app.exceptions.DatabaseException;
import app.persistence.OrderMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class OrderService {

    private final OrderMapper orderMapper;

    public OrderService(OrderMapper orderMapper) {
        this.orderMapper = orderMapper;
    }

    public void createOrder(Order order, List<OrderLine> lines)
            throws DatabaseException {

        UUID orderId = orderMapper.createOrder(order);

        orderMapper.createOrderLines(orderId, lines);
    }

    public void updateOrder(UUID orderId, int width, int length, List<OrderLine> lines) throws DatabaseException {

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

    public void customerPayInvoice(UUID orderId, UUID customerId) throws DatabaseException {
        Order order= orderMapper.getOrderById(orderId);
        if( order == null || !order.getCustomerId().equals(customerId)){
            throw new IllegalArgumentException("Order not found");
        }
        if(!order.getStatus().equals("offer_sent")){
            throw new IllegalArgumentException("Order is already paid");
        }
    }

    public boolean confirmPayment(UUID orderId, UUID salespersonId) throws DatabaseException {
        orderMapper.confirmPayment(orderId);
        return true;
    }
}
