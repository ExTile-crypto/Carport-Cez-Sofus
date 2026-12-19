package app.persistence;

import app.entities.Order;
import app.exceptions.DatabaseException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class OrderMapperTest extends DatabaseTestBefore {

    @Test
    void createOrderSavesOrderAsNewRequest() throws DatabaseException {
        // Arrange
        OrderMapper orderMapper = new OrderMapper(connectionPool);
        Order newOrder = new Order(null, CUSTOMER_ID, null, 360, 540, null, null, null);

        // Act
        UUID orderId = orderMapper.createOrder(newOrder);

        // Assert
        Order savedOrder = orderMapper.getOrderById(orderId);
        assertEquals(CUSTOMER_ID, savedOrder.getCustomerId());
        assertEquals(360, savedOrder.getWidth());
        assertEquals(540, savedOrder.getLength());
        assertEquals("request", savedOrder.getStatus());
    }
}