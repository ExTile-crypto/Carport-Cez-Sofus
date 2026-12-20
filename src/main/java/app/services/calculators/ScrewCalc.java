package app.services.calculators;

import app.entities.Material;
import app.entities.OrderLine;

import java.util.ArrayList;
import java.util.List;



public class ScrewCalc {
    private static final String BOTTOM_SCREW = "BUNDSKRUE";
    private static final int BOTTOM_SCREW_PER_PACK = 200;
    // Skruer beregnes proportionelt ud fra guide eksemplet.
    // Fx 3 pakker af 200 bundskruer til 6*7,8 m (46,8m2 tag ca.) carport = 600/46,8 = 12,8 skruer pr m2
    private static final double BOTTOM_SCREWS_PER_M2 = 12.8;

    private static final String FASCIA_SCREW = "SKRUE_STERN";

    private static final int FASCIA_SCREW_PACKS_PER_CARPORT = 1;


    private static final String BRACKET_SCREW = "BESLAGSKRUE";
    private static final int BRACKET_SCREWS_PER_PACK = 250;
    // 750 skruer på 780cm carportlængde som i guide rundet op. 750/780 = 0.96
    private static final double BRACKET_SCREWS_PER_CM_LENGTH = 0.96;




    List<Material> bottomScrews = new ArrayList<>();
    List<Material> fasciaScrews = new ArrayList<>();
    List<Material> bracketScrews = new ArrayList<>();

    public ScrewCalc(List<Material> materials){
        for (Material m : materials){
            if(m.getType().equals(BOTTOM_SCREW)){
                bottomScrews.add(m);
            } else if (m.getType().equals(FASCIA_SCREW)){
                fasciaScrews.add(m);
            } else if (m.getType().equals(BRACKET_SCREW)){
                bracketScrews.add(m);
            }
        }
    }



    public int minimumBottomScrewPacks(int carportLengthCm, int carportWidthCm) {
        double areaM2 = carportLengthCm * carportWidthCm / 10000.0;
        double screwsNeeded = areaM2 * BOTTOM_SCREWS_PER_M2;
        return (int) Math.ceil(screwsNeeded / BOTTOM_SCREW_PER_PACK);
    }
    public int minimumBracketScrewPacks(int carportLengthCm){
        double screwsNeeded = carportLengthCm * BRACKET_SCREWS_PER_CM_LENGTH;
        return (int) Math.ceil(screwsNeeded / BRACKET_SCREWS_PER_PACK);
    }

    public int minimumFasciaScrewPacks(){
    return FASCIA_SCREW_PACKS_PER_CARPORT;



    }

    public List<OrderLine> calcScrew(int carportWidthCm , int carportLengthCm){
        List<OrderLine> lines = new ArrayList<>();

        lines.add(new OrderLine (bottomScrews.getFirst().getMaterialId(), minimumBottomScrewPacks(carportLengthCm,carportWidthCm), "Bundskruer til tagplader"));

        lines.add(new OrderLine (fasciaScrews.getFirst().getMaterialId(), minimumFasciaScrewPacks(), "Sternskruer til montering af stern"));

        lines.add(new OrderLine (bracketScrews.getFirst().getMaterialId(), minimumBracketScrewPacks(carportLengthCm), "Beslagskruer til beslag og hulbånd"));

        return lines;
    }



}






