package app.calculators;

import app.entities.OrderLine;
import app.services.calculators.FasciaCalc;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class FasciaCalcTest {

    private FasciaCalc fasciaCalc;

    @BeforeEach
    void setUp() {
        fasciaCalc = new FasciaCalc(TestMaterials.all());
    }

    // Order of the lines from calcStern:
    // 0 understern front and back, 1 overstern front, 2 understern sides,
    // 3 overstern sides, 4 vandbrædt front, 5 vandbrædt sides.

    @Test
    void calcFasciaForSmallCarportUsesOneShortBoardPerEdge() {
        // 300 x 360 cm: every edge is covered by one 360 cm board.
        List<OrderLine> lines = fasciaCalc.calcFascia(300, 360);

        assertEquals(6, lines.size());
        assertEquals(TestMaterials.LOWER_FASCIA_360.getMaterialId(), lines.get(0).getMaterialId());
        assertEquals(2, lines.get(0).getQuantity());
        assertEquals(TestMaterials.UPPER_FASCIA_360.getMaterialId(), lines.get(1).getMaterialId());
        assertEquals(1, lines.get(1).getQuantity());
        assertEquals(TestMaterials.WATER_BOARD_360.getMaterialId(), lines.get(5).getMaterialId());
        assertEquals(2, lines.get(5).getQuantity());
    }

    @Test
    void calcFasciaForLargestCarportUsesTwoBoardsPerEdge() {
        // 600 x 780 cm: longest board is 540 cm, so every edge needs 2 boards.
        // Front/back: 600 / 2 = 300 cm per board, so the 360 cm board is picked.
        // Sides: 780 / 2 = 390 cm per board, so the 540 cm board is picked.
        List<OrderLine> lines = fasciaCalc.calcFascia(600, 780);

        assertEquals(TestMaterials.LOWER_FASCIA_360.getMaterialId(), lines.get(0).getMaterialId());
        assertEquals(4, lines.get(0).getQuantity());
        assertEquals(TestMaterials.UPPER_FASCIA_360.getMaterialId(), lines.get(1).getMaterialId());
        assertEquals(2, lines.get(1).getQuantity());
        assertEquals(TestMaterials.LOWER_FASCIA_540.getMaterialId(), lines.get(2).getMaterialId());
        assertEquals(4, lines.get(2).getQuantity());
        assertEquals(TestMaterials.UPPER_FASCIA_540.getMaterialId(), lines.get(3).getMaterialId());
        assertEquals(4, lines.get(3).getQuantity());
    }
}
