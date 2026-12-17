package app;

import app.configuration.ThymeleafConfig;
import app.controllers.OrderController;
import app.controllers.UserController;
import app.entities.User;
import app.persistence.ConnectionPool;
import app.persistence.MaterialMapper;
import app.persistence.OrderMapper;
import app.persistence.UserMapper;
import app.services.MaterialService;
import app.services.OrderService;
import app.services.UserService;
import io.javalin.Javalin;
import io.javalin.rendering.template.JavalinThymeleaf;
import app.exceptions.DatabaseException;

import java.util.logging.Level;
import java.util.logging.Logger;


public class Main {

    private static final String USER = "postgres";

    private static final String PASSWORD = "postgres";

    private static final String URL =
            "jdbc:postgresql://localhost:5432/%s?currentSchema=public";

    private static final String DB = "carport";

    private static final ConnectionPool connectionPool =
            ConnectionPool.getInstance(USER, PASSWORD, URL, DB);

    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {

        Javalin.create(config -> {

            config.staticFiles.add("/public");

            config.fileRenderer(
                    new JavalinThymeleaf(
                            ThymeleafConfig.templateEngine()
                    )
            );

            UserMapper userMapper = new UserMapper(connectionPool);
            MaterialMapper materialMapper = new MaterialMapper(connectionPool);
            OrderMapper orderMapper = new OrderMapper(connectionPool);

            UserService userService = new UserService(userMapper);
            MaterialService materialService = new MaterialService(materialMapper);
            OrderService orderService = new OrderService(orderMapper,materialService,userService);

            UserController userController = new UserController(userService);
            OrderController orderController = new OrderController(materialService, orderService, userService);


            userController.setRoutes(config);

            orderController.setRoutes(config);

            config.routes.exception(DatabaseException.class, (e, ctx) -> {
                LOGGER.log(Level.SEVERE, "Database error on " + ctx.method() + " " + ctx.path(), e);
                ctx.status(500);
                ctx.result("Der opstod en fejl.");
            });

            config.routes.exception(Exception.class, (e, ctx) -> {
                LOGGER.log(Level.SEVERE, "Unexpected error on " + ctx.method() + " " + ctx.path(), e);
                ctx.status(500);
                ctx.result("Der opstod en fejl.");
            });

        }).start(7070);
    }
}