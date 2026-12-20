package app.calculators;

import app.entities.Material;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

// Shared test data for the calculator tests.
// Types and lengths are the same as the materials in init.sql.
public class TestMaterials {

    public static final Material BEAM_480 = material("45x195 mm spærtræ ubehandlet", "SPAERTRAE", 480);
    public static final Material BEAM_600 = material("45x195 mm spærtræ ubehandlet", "SPAERTRAE", 600);
    public static final Material POST = material("97x97 mm trykimp. stolpe", "STOLPE", 300);

    public static final Material LOWER_FASCIA_360 = material("25x200 mm trykimp. brædt", "UNDERSTERN", 360);
    public static final Material LOWER_FASCIA_540 = material("25x200 mm trykimp. brædt", "UNDERSTERN", 540);
    public static final Material UPPER_FASCIA_360 = material("25x125 mm trykimp. brædt", "OVERSTERN", 360);
    public static final Material UPPER_FASCIA_540 = material("25x125 mm trykimp. brædt", "OVERSTERN", 540);
    public static final Material WATER_BOARD_360 = material("19x100 mm trykimp. brædt", "VANDBRAEDT", 360);
    public static final Material WATER_BOARD_540 = material("19x100 mm trykimp. brædt", "VANDBRAEDT", 540);

    public static final Material ROOF_360 = material("Plastmo Ecolite blåtonet tagplade", "TAGPLADE", 360);
    public static final Material ROOF_600 = material("Plastmo Ecolite blåtonet tagplade", "TAGPLADE", 600);

    public static final Material BRACKET_LEFT = material("Universalbeslag 190 mm venstre", "BESLAG_VENSTRE", 0);
    public static final Material BRACKET_RIGHT = material("Universalbeslag 190 mm højre", "BESLAG_HOEJRE", 0);
    public static final Material BOLT = material("Bræddebolt 10x120 mm", "BRAEDDEBOLT", 0);
    public static final Material WASHER = material("Firkantskive 40x40x11 mm", "FIRKANTSKIVE", 0);

    public static final Material ROOF_SCREWS = material("Plastmo bundskruer 200 stk.", "BUNDSKRUE", 0);
    public static final Material FASCIA_SCREWS = material("4,5x60 mm skruer 200 stk.", "SKRUE_STERN", 0);
    public static final Material BRACKET_SCREWS = material("4,0x50 mm beslagskruer 250 stk.", "BESLAGSKRUE", 0);

    public static final Material STRAP = material("Hulbånd 1x20 mm 10 m", "HULBAAND", 1000);

    // The list is not sorted by length on purpose: the calculators must sort it themselves.
    public static List<Material> all() {
        return List.of(
                BEAM_600, BEAM_480, POST,
                LOWER_FASCIA_540, LOWER_FASCIA_360, UPPER_FASCIA_540, UPPER_FASCIA_360,
                WATER_BOARD_540, WATER_BOARD_360,
                ROOF_600, ROOF_360,
                BRACKET_LEFT, BRACKET_RIGHT, BOLT, WASHER,
                ROOF_SCREWS, FASCIA_SCREWS, BRACKET_SCREWS, STRAP);
    }

    private static Material material(String name, String type, int lengthCm) {
        return new Material(UUID.randomUUID(), name, type, "stk", lengthCm, new BigDecimal("10.00"));
    }
}
