package app.calculators;

import app.entities.OrderLine;
import app.services.calculators.RoofCalc;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RoofCalcTest {

    private RoofCalc roofCalc;

    @BeforeEach
    void setUp() {
        roofCalc = new RoofCalc(TestMaterials.all());
    }

    @Test
    void rowsRoundsUp() {
        // One sheet covers 100 cm of the width.
        assertEquals(6, roofCalc.rows(600));
        assertEquals(4, roofCalc.rows(330));
    }

    @Test
    void calcRoofUsesOneSheetPerRowWhenOneSheetIsLongEnough() {
        // 360 cm long carport: the 360 cm sheet covers the whole length.
        List<OrderLine> lines = roofCalc.calcRoof(600, 360);

        assertEquals(1, lines.size());
        assertEquals(TestMaterials.ROOF_360.getMaterialId(), lines.get(0).getMaterialId());
        assertEquals(6, lines.get(0).getQuantity());
    }

    @Test
    void calcRoofAddsSecondSheetWhenCarportIsLongerThanLongestSheet() {
        // 780 cm long carport: a 600 cm sheet, then 780 - 600 + 20 cm overlap = 200 cm,
        // which the 360 cm sheet covers. 6 rows of each.
        List<OrderLine> lines = roofCalc.calcRoof(600, 780);

        assertEquals(2, lines.size());
        assertEquals(TestMaterials.ROOF_600.getMaterialId(), lines.get(0).getMaterialId());
        assertEquals(6, lines.get(0).getQuantity());
        assertEquals(TestMaterials.ROOF_360.getMaterialId(), lines.get(1).getMaterialId());
        assertEquals(6, lines.get(1).getQuantity());
    }

    @Test
    void shortestFitThrowsWhenNoSheetIsLongEnough() {
        assertThrows(IllegalArgumentException.class, () -> roofCalc.shortestFit(700));
    }
}
