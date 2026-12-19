package app.services;

import app.services.calculators.CarportCalculator;
import app.dto.OrderLineDTO;
import app.entities.Material;
import app.entities.Order;
import app.entities.OrderLine;
import app.exceptions.DatabaseException;
import app.persistence.OrderMapper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class OrderService {

    private final OrderMapper orderMapper;
    private final MaterialService materialService;
    private final UserService userService;

    public OrderService(OrderMapper orderMapper, MaterialService materialService, UserService userService) {
        this.orderMapper = orderMapper;
        this.userService = userService;
        this.materialService = materialService;
    }

    public void createOrder(UUID customerId, int width, int length) throws DatabaseException {

        Order order = new Order(null, customerId, null,
                width,
                length,
                "request",
                null,
                null );

        List<OrderLine> lines = calcPartsList(width, length);

        UUID orderId = orderMapper.createOrder(order);

        orderMapper.createOrderLines(orderId, lines);
    }

    private List<OrderLine> calcPartsList(int width, int length) throws DatabaseException {
        List<Material> materials = materialService.getAllMaterials();
        CarportCalculator calculator = new CarportCalculator(materials);
        return calculator.calcPartsList(width, length);
    }

    public void updateOrder(UUID orderId, int width, int length) throws DatabaseException {

        Order order = orderMapper.getOrderById(orderId);

        if (order == null) {
            throw new DatabaseException("Ordren blev ikke fundet");
        } else if (!order.getStatus().equals("request") && !order.getStatus().equals("offer_sent")){
            throw new DatabaseException("Kan ikke opdatere en betalt ordre");
        } else {
            List<OrderLine> lines = calcPartsList(width, length);
            orderMapper.updateOrderDimensions(orderId, width, length, lines);
        }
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



    public void setSalesPrice(UUID orderId, BigDecimal price, UUID salespersonId) throws DatabaseException {

        orderMapper.setSalePrice(orderId,price,salespersonId);

    }

    public List<Order> getOrderByStatus(String status) throws DatabaseException {
        return orderMapper.getOrdersByStatus(status);

    }

    public List<Order> getCustomerOrders(UUID customer_id) throws DatabaseException {

        return orderMapper.getOrdersByCustomer(customer_id);
    }

    //Service counts instead of database.
    public int countOrderByStatus(String status) throws DatabaseException{
        return orderMapper.getOrdersByStatus(status).size();
    }
    public boolean hasSalesPrice(Order order) throws DatabaseException {
        return order.getSalesPrice() != null && order.getSalesPrice().compareTo(BigDecimal.ZERO)>0;
    }

    public List<Order> recentOrders(int range) throws DatabaseException {
        List<Order> orders = getAllOrder();
        List<Order> recentOrders = new ArrayList<>();

        for (int i = 0; i < orders.size() && i < range; i++) {
            recentOrders.add(orders.get(i));
        }
        return recentOrders;

    }


    public void updateRequestStatus(UUID orderId, String status)
            throws DatabaseException {
        Order order = orderMapper.getOrderById(orderId);

        if (order == null) {
            return;
        }

        String currentStatus = order.getStatus();

            if(status.equals("request") && currentStatus.equals("offer_sent")){
                orderMapper.updateRequestStatus(orderId,status);
            }
            if (status.equals("payment_confirmed") && currentStatus.equals("payment_sent")) {
                orderMapper.confirmPayment(orderId);
            }else if (status.equals("delivered") && currentStatus.equals("payment_confirmed")) {
                orderMapper.updateRequestStatus(orderId, status);
            }else if (status.equals("offer_sent") && currentStatus.equals("request")) {
                orderMapper.updateRequestStatus(orderId, status);
            } else { return;
        }
    }


    public void customerPayInvoice(UUID orderId, UUID customerId) throws DatabaseException {
        Order order = orderMapper.getOrderById(orderId);
        if( order == null || !customerId.equals(order.getCustomerId())){
            throw new IllegalArgumentException("Order not found");
        }
        if(!order.getStatus().equals("offer_sent")){
            throw new IllegalArgumentException("Order is already paid");
        }
        orderMapper.customerPayInvoice(orderId);
    }

    public boolean confirmPayment(UUID orderId, UUID salespersonId) throws DatabaseException {
        orderMapper.confirmPayment(orderId);
        return true;
    }


    private static final int MIN_SIZE_CM = 240;
    private static final int MAX_WIDTH_CM = 600;
    private static final int MAX_LENGTH_CM = 780;
    private static final int SIZE_STEP_CM = 30;


    // Server-side validering hjælper metode.
    public boolean dimensionCheck(int width, int length){
        if (width < MIN_SIZE_CM || width > MAX_WIDTH_CM || width % SIZE_STEP_CM != 0 ||
                length < MIN_SIZE_CM || length > MAX_LENGTH_CM || length % SIZE_STEP_CM != 0) {
            return false;
        } else {
            return true;
        }
    }
}
