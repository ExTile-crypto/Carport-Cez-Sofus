package app.controllers;

import app.calculators.CarportCalculator;
import app.dto.OrderLineDTO;
import app.entities.Material;
import app.entities.Order;
import app.entities.OrderLine;
import app.entities.User;
import app.exceptions.DatabaseException;
import app.services.MaterialService;
import app.services.OrderService;
import app.services.UserService;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;

import java.math.BigDecimal;
import java.util.*;

public class OrderController {

    private final MaterialService materialService;
    private final OrderService orderService;
    private final UserService userService;

    public OrderController(MaterialService materialService, OrderService orderService, UserService userService) {
        this.materialService = materialService;
        this.orderService = orderService;
        this.userService = userService;
    }

    public void setRoutes(JavalinConfig app) {

        // Offentlig konfigurator

        app.routes.get("/request", this::requestPage);
        app.routes.post("/request", this::sendRequest);

        // Kundeportal

        app.routes.get("/customer/orders", this::customerOrders);
        app.routes.get("/customer/orders/{id}", this::customerOrder);
        app.routes.post("/customer/orders/{id}/payment", this::payment);
        //Begge??

        app.routes.post("/orders/{id}/dimensions", this::updateOrder);

        // Sælgerportal

        app.routes.get("/dashboard", this::dashboard);
        app.routes.get("/orders", this::showOrders);
        app.routes.get("/orders/{id}", this::showOrder);
        app.routes.post("/orders/{id}/status", this::updateOrderStatus);
        app.routes.post("/orders/{id}/price", this::setPrice);

    }

    public void requestPage(Context ctx) {
        ctx.render("request");
    }

    public void sendRequest(Context ctx)
            throws DatabaseException {

        User user = requireRole(ctx, "customer");

        if (user == null) {
            return;
        }

        int width;
        int length;

        try {

            width = Integer.parseInt(ctx.formParam("width"));
            length = Integer.parseInt(ctx.formParam("length"));

        } catch (NumberFormatException e) {

            showRequestError(ctx);
            return;
        }

        // Server-side validering

        if (!dimensionCheck(width, length)){
            showRequestError(ctx);
            ctx.result("Ugyldige dimensioner");
             return;

        }



        Order order = new Order(
                null,
                user.getUserId(),
                null,
                width,
                length,
                "request",
                null,
                null
        );

        List<Material> materials =
                materialService.getAllMaterials();

        CarportCalculator calculator =
                new CarportCalculator(materials);

        List<OrderLine> lines =
                calculator.calcPartsList(width, length);

        orderService.createOrder(order, lines);

        ctx.redirect("/customer/orders");
    }

    private void showRequestError(Context ctx) {

        ctx.attribute("error", "Du skal vælge gyldige carportmål.");

        ctx.status(400);
        ctx.render("request");
    }

    private void customerOrders(Context ctx)
            throws DatabaseException {

        User user = requireRole(ctx, "customer");

        if (user == null) {
            return;
        }



        List<Order> orders = orderService.getAllOrder()
                .stream()
                .filter(order -> user.getUserId()
                        .equals(order.getCustomerId()))
                .toList();

        ctx.attribute("orders", orders);

        ctx.render("customer-orders");
    }
    private void customerOrder(Context ctx)
            throws DatabaseException {

        User user = requireRole(ctx, "customer");

        if (user == null) {
            return;
        }

        Order order = findOrder(ctx);

        if (order == null) {
            return;
        }

        // Kunden må kun tilgå sine egne ordrer

        if (!user.getUserId().equals(order.getCustomerId())) {

            ctx.status(403);
            ctx.result("Du har ikke adgang til denne ordre.");
            return;
        }

        ctx.attribute("order", order);

        if(order.getStatus().equals("payment_confirmed")  ||  order.getStatus().equals("delivered")){
            ctx.attribute("orderLines",orderService.getOrderLinesById(order.getOrderId()));

        }

        ctx.render("customer-order");

    }

    private void dashboard(Context ctx)
            throws DatabaseException {

        User user = requireRole(ctx, "salesperson");

        if (user == null) {
            return;
        }

        List<Order> orders = orderService.getAllOrder();

        long requestCount = orders.stream()
                .filter(order -> "request".equals(order.getStatus()))
                .count();

        long offerCount = orders.stream()
                .filter(order -> "offer_sent".equals(order.getStatus()))
                .count();

        long paidCount = orders.stream()
                .filter(order -> "paid".equals(order.getStatus()))
                .count();

        long deliveredCount = orders.stream()
                .filter(order -> "delivered".equals(order.getStatus()))
                .count();

        List<Order> recentOrders = orders.stream()
                .limit(5)
                .toList();

        ctx.attribute("requestCount", requestCount);
        ctx.attribute("offerCount", offerCount);
        ctx.attribute("paidCount", paidCount);
        ctx.attribute("deliveredCount", deliveredCount);
        ctx.attribute("recentOrders", recentOrders);

        ctx.render("dashboard");
    }

    private void showOrders(Context ctx)
            throws DatabaseException {

        User user = requireRole(ctx, "salesperson");

        if (user == null) {
            return;
        }

        String status = ctx.queryParam("status");

        List<Order> orders = orderService.getAllOrder();

        if (status != null && !status.isBlank()) {

            orders = orders.stream()
                    .filter(order -> status.equals(order.getStatus()))
                    .toList();
        }

        String activePage = "orders";

        if ("request".equals(status)) {
            activePage = "requests";
        }

        if ("offer_sent".equals(status)) {
            activePage = "offers";
        }

        ctx.attribute("orders", orders);
        ctx.attribute("selectedStatus", status);
        ctx.attribute("activePage", activePage);

        ctx.render("orders");
    }

    private void showOrder(Context ctx)
            throws DatabaseException {

        User user = requireRole(ctx, "salesperson");

        if (user == null) {
            return;
        }

        Order order = findOrder(ctx);

        if (order == null) {
            return;
        }

        List<OrderLineDTO> orderlines = orderService.getOrderLinesById(order.getOrderId());

        BigDecimal partialCost = orderService.calcPartialCost(orderlines);

        User customer = userService.getUserById(order.getCustomerId());



        ctx.attribute("name", customer.getName());
        ctx.attribute("phone", customer.getPhone());
        ctx.attribute("email", customer.getEmail());
        ctx.attribute("zip", customer.getZip());
        ctx.attribute("address", customer.getAddress());




        ctx.attribute("order", order);
        ctx.attribute("orderLines", orderlines);
        ctx.attribute("partialCost", partialCost);

        ctx.render("order");
    }

    private Order findOrder(Context ctx)
            throws DatabaseException {

        UUID orderId;

        try {

            orderId = UUID.fromString(ctx.pathParam("id"));

        } catch (IllegalArgumentException e) {

            ctx.status(400);
            ctx.result("Ugyldigt ordrenummer.");
            return null;
        }

        Order order = orderService.getAllOrder()
                .stream()
                .filter(item -> orderId.equals(item.getOrderId()))
                .findFirst()
                .orElse(null);

        if (order == null) {

            ctx.status(404);
            ctx.result("Ordren blev ikke fundet.");
        }

        return order;
    }

    private User requireRole(Context ctx, String role) {

        User user = ctx.sessionAttribute("currentUser");

        if (user == null) {

            ctx.redirect("/login");
            return null;
        }

        if (!role.equals(user.getRole())) {

            ctx.status(403);
            ctx.result("Du har ikke adgang til denne side.");
            return null;
        }

        return user;
    }

    private static final List<String> VALID_STATUSES = List.of("request", "offer_sent", "paid", "delivered");

    private void updateOrderStatus(Context ctx) throws DatabaseException{
        User user = requireRole(ctx, "salesperson");
        if (user == null) {
            return;
        }
        UUID orderId;
        orderId = UUID.fromString(ctx.pathParam("id"));
        String currentStatus = orderService.getOrderById(orderId).getStatus();
        String status = ctx.formParam("status");




        // Opdatering af status kræver en sat salgspris.

        String salePriceCheck = ctx.formParam("saleprice");
        // Tjek for salgspris i database
        if ((orderService.getOrderById(orderId).getSalesPrice()==null
                || orderService.getOrderById(orderId).getSalesPrice().equals(BigDecimal.ZERO))
                // Tjek om ny salgspris er angivet i formen.
                && (salePriceCheck==null || salePriceCheck.equals("0")) ){
            showRequestError(ctx);
            ctx.result("Kan ikke opdatere status for ordre uden pris");
            return;
        }
        orderService.updateRequestStatus(orderId, status);
        ctx.redirect("/orders/");
    }


    // setPrice håndterer både prissætning, og evt status opdatering fra formen i order.html hvis angivet.
    private void setPrice(Context ctx) throws DatabaseException {

        User user = requireRole(ctx, "salesperson");
        if (user == null) {
            return;
        }
        UUID orderId;
        orderId = UUID.fromString(ctx.pathParam("id"));

        Order order = orderService.getOrderById(orderId);

        if (!order.getStatus().equals("request") && !order.getStatus().equals("offer_sent")) {
            ctx.status(400);
            ctx.result("Prisen kan ikke ændres, efter kunden har betalt.");
            return;
        }

        BigDecimal decimalPrice;

        String saleprice = ctx.formParam("saleprice");

        decimalPrice = BigDecimal.valueOf(Double.parseDouble(saleprice));

        orderService.setSalesPrice(orderId,decimalPrice,user.getUserId());

        ctx.redirect("/orders/" + orderId);

    }

    public void updateOrder(Context ctx)
            throws DatabaseException{

        User user = requireRole(ctx, "salesperson");

        if (user == null) {
            return;
        }

        UUID orderId;
        int width;
        int length;

        try {
            orderId = UUID.fromString(ctx.pathParam("id"));
            width = Integer.parseInt(ctx.formParam("width"));
            length = Integer.parseInt(ctx.formParam("length"));

        } catch (NumberFormatException e) {

            showRequestError(ctx);
            return;
        }

        // Server-side validering

        if (!dimensionCheck(width, length)){
            showRequestError(ctx);
            ctx.result("Ugyldige dimensioner");
            return;
        }

        List<Material> materials = materialService.getAllMaterials();

        CarportCalculator calculator = new CarportCalculator(materials);

        List<OrderLine> lines = calculator.calcPartsList(width, length);


        orderService.updateOrder(orderId, width, length, lines);

        ctx.redirect("/orders/" + orderId);
    }
    
    // Server-side validering hjælper metode.
    private boolean dimensionCheck(int width, int length){
        if (width < 240 || width > 600 || width % 30 != 0 ||
                length < 240 || length > 780 || length % 30 != 0) {
            return false;
        } else {
            return true;
        }
    }
    private void payment(Context ctx) throws DatabaseException {
        User user = requireRole(ctx, "customer");

        if (user == null) {
            return;
        }

        UUID orderId;
            orderId = UUID.fromString(ctx.pathParam("id"));
            orderService.customerPayInvoice(orderId,user.getUserId());
            ctx.result("payment complete");
    }

}
