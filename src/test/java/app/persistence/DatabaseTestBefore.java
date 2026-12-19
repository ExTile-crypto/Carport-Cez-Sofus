package app.persistence;

import app.persistence.ConnectionPool;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.fail;

// Fælles base-klasse for database-tests (kører mod "test"-schemaet)

public class DatabaseTestBefore {

    private static final String USER = "postgres";
    private static final String PASSWORD = "postgres";
    private static final String URL = "jdbc:postgresql://localhost:5432/%s?currentSchema=test";
    private static final String DB = "carport";

    protected static final UUID CUSTOMER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    protected static final UUID OTHER_CUSTOMER_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");
    protected static final UUID SALESPERSON_ID = UUID.fromString("00000000-0000-0000-0000-000000000003");

    protected static final UUID POST_ID = UUID.fromString("00000000-0000-0000-0000-000000000011");
    protected static final UUID RAFTER_ID = UUID.fromString("00000000-0000-0000-0000-000000000012");

    protected static final UUID REQUEST_ORDER_ID = UUID.fromString("00000000-0000-0000-0000-000000000021");
    protected static final UUID PAYMENT_SENT_ORDER_ID = UUID.fromString("00000000-0000-0000-0000-000000000022");








    public static ConnectionPool connectionPool;

    // Kører kun en gang før alle test
    @BeforeAll
    static void setUpClass() {
        connectionPool = ConnectionPool.getInstance(USER, PASSWORD, URL, DB);
        // Opret mappers her
        try (Connection connection = connectionPool.getConnection();
             Statement stmt = connection.createStatement()) {

            stmt.execute("CREATE SCHEMA IF NOT EXISTS test");

            stmt.execute("DROP TABLE IF EXISTS test.order_lines");
            stmt.execute("DROP TABLE IF EXISTS test.orders");
            stmt.execute("DROP TABLE IF EXISTS test.materials");
            stmt.execute("DROP TABLE IF EXISTS test.users");

            //LIKE og INCLUDING ALL laver kopier af public skemaets tabeller.
            stmt.execute("CREATE TABLE test.users (LIKE public.users INCLUDING ALL)");
            stmt.execute("CREATE TABLE test.materials (LIKE public.materials INCLUDING ALL)");
            stmt.execute("CREATE TABLE test.orders (LIKE public.orders INCLUDING ALL)");
            stmt.execute("CREATE TABLE test.order_lines (LIKE public.order_lines INCLUDING ALL)");

        } catch (SQLException e) {
            fail("Could not create the test schema " + e.getMessage());

    }
}

    // Kører hver gang for alle test
    @BeforeEach
    void setUp() {
        try (Connection connection = connectionPool.getConnection();
             Statement stmt = connection.createStatement()) {

            // Ryd tabeller, nulstil sekvenser og indsæt testdata her

            stmt.execute("DELETE FROM test.order_lines");
            stmt.execute("DELETE FROM test.orders");
            stmt.execute("DELETE FROM test.materials");
            stmt.execute("DELETE FROM test.users");

            stmt.execute("INSERT INTO test.users (user_id, email, password, role, name, address, zip, phone) VALUES " +
                    "('" + CUSTOMER_ID + "', 'anna@test.dk', '1234', 'customer', 'Anna', 'Testvej 1', 2800, '11111111'), " +
                    "('" + OTHER_CUSTOMER_ID + "', 'bo@test.dk', '1234', 'customer', 'Bo', 'Testvej 2', 2800, '22222222'), " +
                    "('" + SALESPERSON_ID + "', 'seller@test.dk', '1234', 'salesperson', 'Seller', NULL, NULL, NULL)");

            stmt.execute("INSERT INTO test.materials (material_id, name, type, unit, length, price) VALUES " +
                    "('" + POST_ID + "', '97x97 mm trykimp. stolpe', 'STOLPE', 'stk', 300, 75.00), " +
                    "('" + RAFTER_ID + "', '45x195 mm spærtræ ubehandlet', 'SPAERTRAE', 'stk', 600, 100.00)");
            // To ordre. Annas forespørgsel, og bo der venter på betalings bekræftelse.

            stmt.execute("INSERT INTO test.orders (order_id, customer_id, width, length, status, creation_date) VALUES " +
                    "('" + REQUEST_ORDER_ID + "', '" + CUSTOMER_ID + "', 600, 780, 'request', '2026-12-01 10:00:00'), " +
                    "('" + PAYMENT_SENT_ORDER_ID + "', '" + OTHER_CUSTOMER_ID + "', 300, 480, 'payment_sent', '2026-12-02 10:00:00')");
            // forespørgsel med en stykliste med en line. 4 poste.

            stmt.execute("INSERT INTO test.order_lines (order_id, material_id, quantity, description) VALUES " +
                    "('" + REQUEST_ORDER_ID + "', '" + POST_ID + "', 4, 'Stolper nedgraves 90 cm i jord')");

        } catch (SQLException e) {
            fail("Database setup failed: " + e.getMessage());
        }
    }
}
