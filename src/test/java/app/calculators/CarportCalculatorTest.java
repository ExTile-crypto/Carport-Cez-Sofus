package app.calculators;

import app.entities.Material;
import app.entities.OrderLine;
import app.services.calculators.CarportCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CarportCalculatorTest {

    private CarportCalculator carportCalculator;

    @BeforeEach
    void setUp() {
        carportCalculator = new CarportCalculator(TestMaterials.all());
    }

    // Adds up the quantity of one material across the whole parts list.
    private int quantityOf(List<OrderLine> lines, Material material) {
        int quantity = 0;
        for (OrderLine line : lines) {
            if (line.getMaterialId().equals(material.getMaterialId())) {
                quantity += line.getQuantity();
            }
        }
        return quantity;
    }

    @Test
    void calcPartsListForLargestCarport() {
        // 600 x 780 cm, the carport from Fog's guide.
        List<OrderLine> lines = carportCalculator.calcPartsList(600, 780);

        // 1 remme + 1 stolper + 1 spær + 2 beslag + 2 bolte/skiver + 6 stern + 3 skruer + 2 tagplader + 1 hulbånd
        assertEquals(19, lines.size());
        // 4 remme + 17 spær are the same material (600 cm spærtræ).
        assertEquals(21, quantityOf(lines, TestMaterials.BEAM_600));
        assertEquals(10, quantityOf(lines, TestMaterials.POST));
        assertEquals(17, quantityOf(lines, TestMaterials.BRACKET_LEFT));
        assertEquals(22, quantityOf(lines, TestMaterials.BOLT));
        assertEquals(6, quantityOf(lines, TestMaterials.ROOF_600));
    }

    @Test
    void calcPartsListForSmallestCarport() {
        // 240 x 240 cm: no joint in the remme and only one roof sheet per row.
        List<OrderLine> lines = carportCalculator.calcPartsList(240, 240);

        assertEquals(18, lines.size());
        // 2 remme + 6 spær, all 480 cm spærtræ.
        assertEquals(8, quantityOf(lines, TestMaterials.BEAM_480));
        assertEquals(4, quantityOf(lines, TestMaterials.POST));
        assertEquals(8, quantityOf(lines, TestMaterials.BOLT));
        assertEquals(3, quantityOf(lines, TestMaterials.ROOF_360));
        assertEquals(1,quantityOf(lines, TestMaterials.STRAP));

    }
}
