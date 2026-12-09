package styklistetest;

import app.entities.Material;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class TestMaterialer {
    public static final Material BEAM_480 = material("45x195 mm spærtræ", "SPAERTRAE", 480);
    public static final Material BEAM_600 = material("45x195 mm spærtræ", "SPAERTRAE", 600);
    public static final Material POST = material("97x97 mm stolpe", "STOLPE", 300);
    public static final Material BESLAG_RIGHT = material("Universalbeslag højre", "BESLAG_HOEJRE", 0);
    public static final Material BESLAG_LEFT = material("Universalbeslag venstre", "BESLAG_VENSTRE", 0);
    public static final Material BOLT = material("Bræddebolt 10x120 mm", "BRAEDDEBOLT", 0);

    public static final List<Material> ALL =
            List.of(BEAM_600, BEAM_480, POST, BESLAG_RIGHT, BESLAG_LEFT, BOLT);

    private static Material material(String name, String type, int lengthCm) {
        return new Material(UUID.randomUUID(), name, type, "stk", lengthCm, new BigDecimal("10.00"));
    }
}
