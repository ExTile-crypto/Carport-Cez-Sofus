package app.controllers;

import app.calculators.CarportCalculator;
import app.entities.Material;
import app.entities.Order;
import app.entities.OrderLine;
import app.entities.User;
import app.exceptions.DatabaseException;
import app.persistence.ConnectionPool;
import app.persistence.OrderMapper;
import app.services.MaterialService;
import app.services.OrderService;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class OrderController {

    private final MaterialService materialService;
    private final OrderService orderService;

    public OrderController(ConnectionPool connectionPool) {

        this.materialService = new MaterialService(connectionPool);

        this.orderService = new OrderService(
                new OrderMapper(connectionPool),
                connectionPool
        );
    }

    public void setRoutes(JavalinConfig app) {

        // Offentlig konfigurator

        app.routes.get("/request", this::requestPage);
        app.routes.post("/request", this::sendRequest);

        // Kundeportal

        app.routes.get("/customer/orders", this::customerOrders);
        app.routes.get("/customer/orders/{id}", this::customerOrder);

        // Sælgerportal

        app.routes.get("/dashboard", this::dashboard);
        app.routes.get("/orders", this::showOrders);
        app.routes.get("/orders/{id}", this::showOrder);
        app.routes.post("/orders/{id}/status", this::updateOrderStatus);

    }

    public void requestPage(Context ctx) {

        ctx.render("request", UserController.model(ctx));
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

        if (width < 240 || width > 600 || width % 30 != 0 ||
                length < 240 || length > 780 || length % 30 != 0) {

            showRequestError(ctx);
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

        Map<String, Object> model = UserController.model(ctx);

        model.put("error", "Du skal vælge gyldige carportmål.");

        ctx.status(400);
        ctx.render("request", model);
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

        Map<String, Object> model = UserController.model(ctx);

        model.put("orders", orders);

        ctx.render("customer-orders", model);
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

        Map<String, Object> model = UserController.model(ctx);

        model.put("order", order);

        ctx.render("customer-order", model);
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

        Map<String, Object> model = UserController.model(ctx);

        model.put("requestCount", requestCount);
        model.put("offerCount", offerCount);
        model.put("paidCount", paidCount);
        model.put("deliveredCount", deliveredCount);
        model.put("recentOrders", recentOrders);

        ctx.render("dashboard", model);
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

        Map<String, Object> model = UserController.model(ctx);

        model.put("orders", orders);
        model.put("selectedStatus", status);
        model.put("activePage", activePage);

        ctx.render("orders", model);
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

        List<Material> materials =
                materialService.getAllMaterials();

        CarportCalculator calculator =
                new CarportCalculator(materials);

        List<OrderLine> lines =
                calculator.calcPartsList(
                        order.getWidth(),
                        order.getLength()
                );

        Map<UUID, Material> materialsById = new HashMap<>();

        for (Material material : materials) {

            materialsById.put(
                    material.getMaterialId(),
                    material
            );
        }

        List<Map<String, Object>> materialRows =
                new ArrayList<>();

        BigDecimal partialCost = BigDecimal.ZERO;

        for (OrderLine line : lines) {

            Material material =
                    materialsById.get(line.getMaterialId());

            if (material == null) {
                continue;
            }

            Map<String, Object> row = new HashMap<>();

            row.put("name", material.getName());
            row.put("length", material.getLength());
            row.put("quantity", line.getQuantity());
            row.put("unit", material.getUnit());
            row.put("description", line.getDescription());

            materialRows.add(row);

            BigDecimal linePrice =
                    material.getPrice().multiply(
                            BigDecimal.valueOf(line.getQuantity())
                    );

            partialCost = partialCost.add(linePrice);
        }

        Map<String, Object> model = UserController.model(ctx);

        model.put("order", order);
        model.put("materialRows", materialRows);
        model.put("partialCost", partialCost);

        ctx.render("order", model);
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

    private void updateOrderStatus(Context ctx) throws DatabaseException {
        User user = requireRole(ctx, "salesperson");
        if (user == null) {
            return;
        }
        UUID orderId;
        orderId = UUID.fromString(ctx.pathParam("id"));

        String status = ctx.formParam("status");
        orderService.updateRequestStatus(orderId, status);
        ctx.redirect("/orders/");


    }

    private void setPrice(Context ctx) throws DatabaseException {
        User user = requireRole(ctx, "salesperson");
        if (user == null) {
            return;
        }
        UUID orderId;
        orderId = UUID.fromString(ctx.pathParam("id"));

        BigDecimal decimalPrice;


        //Form er endnu ikke wired til html. *Placeholder*
        double price = Double.parseDouble((ctx.formParam("setPrice")));

        decimalPrice = BigDecimal.valueOf(price);

        orderService.setSalesPrice(orderId,decimalPrice,user.getUserId());

        ctx.redirect("/orders/" + orderId);


    }
}
