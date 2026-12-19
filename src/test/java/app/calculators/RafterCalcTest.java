package java.app.calculators;

import app.entities.Material;
import app.services.calculators.RafterCalc;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


public class RafterCalcTest {




    private static final UUID RAFTER_300 = UUID.randomUUID();
    private static final UUID RAFTER_360 = UUID.randomUUID();
    private static final UUID RAFTER_600 = UUID.randomUUID();

    private RafterCalc rafterCalc;

    @BeforeEach
    void setUp(){
        List<Material> materials = new ArrayList<>();
        materials.add(rafter(RAFTER_600, 600));
        materials.add(rafter(RAFTER_300, 300));
        materials.add(rafter(RAFTER_360, 360));

        materials.add(new Material(UUID.randomUUID(), "97x97 mm. trykimp. Stolpe",
                "STOLPE", "Stk", 300, new BigDecimal("150.00")));

        rafterCalc = new RafterCalc(materials);
    }
    private Material rafter(UUID id, int length) {
        return new Material(id, "45x195 mm. spærtræ ubh.",
                "SPAERTRAE", "Stk", length, new BigDecimal("200.00"));
    }

    //I raftercalc anter vi max 50 cm mellem spær. Der skal være et ekstra spær per mellemrum. 12 mellemrum = 13 spær.
    // forventet 600cm/50cm = 12 + 1 spær

    @Test
    void rafterCount( ) {
        int raftercount = rafterCalc.rafterCount(600);

        assertEquals(13 , raftercount);
    }

    @Test
    void calcRafterSpacingForLongestCarport() {
        // 780cm/16spær = 48,75cm
        assertEquals(48.75, rafterCalc.calcRafterSpacing(780), 0.001);
    }

    @Test
    void maxMellemrumMellemRaftersTest() {
        //tjekker alle tilladte længde (fra 240 til 780 med 30cm mellem)
        for (int length = 240; length <= 780; length += 30) {
            double spacing = rafterCalc.calcRafterSpacing(length);
            assertTrue(spacing <= 50.0, "Afstand " + spacing + " cm er over 50 cm ved længde " + length);
        }
    }

    @Test
    void calcRafter() {
    }
}
