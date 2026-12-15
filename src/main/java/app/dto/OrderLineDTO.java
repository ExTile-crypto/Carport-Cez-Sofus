package app.dto;

import java.math.BigDecimal;

public class OrderLineDTO {

    private String name;
    private int length;
    private int quantity;
    private String unit;
    private String description;
    private BigDecimal linePrice;

    public OrderLineDTO(String name, int length, int quantity , String description, BigDecimal linePrice, String unit) {
        this.quantity = quantity;
        this.length = length;
        this.name = name;
        this.description = description;
        this.linePrice = linePrice;
        this.unit = unit;
    }

    public String getName() {
        return name;
    }

    public int getLength() {
        return length;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getUnit() {
        return unit;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getLinePrice() {
        return linePrice;
    }
}
