package app.controllers;

import app.entities.User;
import app.exceptions.DatabaseException;
import app.persistence.ConnectionPool;
import app.services.UserService;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;

import java.util.HashMap;
import java.util.Map;

public class UserController {

    private final UserService userService;

    public UserController(ConnectionPool connectionPool) {
        this.userService = new UserService(connectionPool);
    }

    public void setRoutes(JavalinConfig app) {

        app.routes.get("/", this::showMainPage);

        app.routes.get("/login", this::showLoginPage);
        app.routes.post("/login", this::login);

        app.routes.get("/register", this::showRegisterPage);
        app.routes.post("/register", this::register);

        app.routes.post("/logout", this::logout);
    }

    private void showMainPage(Context ctx) {

        ctx.render("index", model(ctx));
    }

    private void showLoginPage(Context ctx) {

        ctx.render("login", model(ctx));
    }

    private void showRegisterPage(Context ctx) {

        ctx.render("register", model(ctx));
    }

    private void login(Context ctx) {

        String email = ctx.formParam("email");
        String password = ctx.formParam("password");

        try {

            User user = userService.login(email, password);

            if (user == null ||
                    (!"customer".equals(user.getRole()) &&
                            !"salesperson".equals(user.getRole()))) {

                throw new IllegalArgumentException("Ugyldig bruger.");
            }

            if (ctx.req().getSession(false) != null) {
                ctx.req().getSession(false).invalidate();
            }

            ctx.sessionAttribute("currentUser", user);

            if ("salesperson".equals(user.getRole())) {

                ctx.redirect("/dashboard");

            } else {

                ctx.redirect("/customer/orders");
            }

        } catch (DatabaseException | IllegalArgumentException e) {

            Map<String, Object> model = model(ctx);

            model.put("error", "Forkert e-mail eller adgangskode.");

            ctx.render("login", model);
        }
    }

    private void register(Context ctx) {

        String email = ctx.formParam("email");
        String password = ctx.formParam("password");
        String password2 = ctx.formParam("password2");
        String name = ctx.formParam("name");

        Map<String, Object> model = model(ctx);

        model.put("name", name);
        model.put("email", email);

        if (password == null || !password.equals(password2)) {

            model.put("error", "Adgangskoderne skal være ens.");

            ctx.render("register", model);
            return;
        }

        try {

            userService.register(email, password, name);

            ctx.redirect("/login");

        } catch (DatabaseException | RuntimeException e) {

            model.put("error",
                    "Brugeren kunne ikke oprettes. Kontrollér dine oplysninger.");

            ctx.render("register", model);
        }
    }

    private void logout(Context ctx) {

        if (ctx.req().getSession(false) != null) {
            ctx.req().getSession(false).invalidate();
        }

        ctx.redirect("/");
    }

    public static Map<String, Object> model(Context ctx) {

        Map<String, Object> model = new HashMap<>();

        Map<String, Object> session = new HashMap<>();

        User user = ctx.sessionAttribute("currentUser");

        session.put("currentUser", user);

        model.put("session", session);

        return model;
    }
}
