package java.app.calculators;

import app.entities.OrderLine;
import app.services.calculators.BeamCalc;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BeamCalcTest {

    private BeamCalc beamCalc;

    @BeforeEach
    void setUp() {
        beamCalc = new BeamCalc(TestMaterials.all());
    }

    @Test
    void calcBeamsPicksShortestBeamThatCoversTheLength() {
        // 480 cm carport: the 480 cm beam is enough, one beam on each side.
        List<OrderLine> lines = beamCalc.calcBeams(480);

        assertEquals(1, lines.size());
        assertEquals(TestMaterials.BEAM_480.getMaterialId(), lines.get(0).getMaterialId());
        assertEquals(2, lines.get(0).getQuantity());
    }

    @Test
    void calcBeamsUsesTwoBeamsPerSideWhenCarportIsLongerThanLongestBeam() {
        // 780 cm carport: longest beam is 600 cm, so 2 beams per side = 4.
        List<OrderLine> lines = beamCalc.calcBeams(780);

        assertEquals(TestMaterials.BEAM_600.getMaterialId(), lines.get(0).getMaterialId());
        assertEquals(4, lines.get(0).getQuantity());
    }

    @Test
    void hasJointOnlyWhenCarportIsLongerThanLongestBeam() {
        assertFalse(beamCalc.hasJoint(600));
        assertTrue(beamCalc.hasJoint(630));
    }
}
