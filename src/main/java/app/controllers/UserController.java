package app.controllers;

import app.entities.User;
import app.exceptions.DatabaseException;
import app.persistence.ConnectionPool;
import app.services.UserService;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class UserController {

    private final UserService userService;
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    public UserController(UserService userService) {
        this.userService = userService;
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

        ctx.render("index");
    }

    private void showLoginPage(Context ctx) {

        ctx.render("login");
    }

    private void showRegisterPage(Context ctx) {

        ctx.render("register");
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

        } catch (IllegalArgumentException | DatabaseException e ) {

            logger.error("Database error when logging in", e);

            ctx.attribute("error", "Forkert e-mail eller adgangskode.");

            ctx.render("login");
        }
    }

    private void register(Context ctx) {

        String email = ctx.formParam("email");
        String password = ctx.formParam("password");
        String password2 = ctx.formParam("password2");
        String name = ctx.formParam("name");

        String address = ctx.formParam("addresse");
        int zip = Integer.parseInt(ctx.formParam("zip"));
        String phone = ctx.formParam("phone");


        ctx.attribute("name", name);
        ctx.attribute("email", email);

        if (password == null || !password.equals(password2)) {

            ctx.attribute("error", "Adgangskoderne skal være ens.");

            ctx.render("register");
            return;
        }

        try {

            userService.register(email, password, name, address, zip, phone);

            ctx.redirect("/login");

        } catch (DatabaseException | RuntimeException e) {

            logger.error("Database fejl ved registrering", e);

            ctx.attribute("error",
                    "Brugeren kunne ikke oprettes. Kontrollér dine oplysninger.");

            ctx.render("register");
        }
    }

    private void logout(Context ctx) {

        if (ctx.req().getSession(false) != null) {
            ctx.req().getSession(false).invalidate();
        }

        ctx.redirect("/");
    }
}
