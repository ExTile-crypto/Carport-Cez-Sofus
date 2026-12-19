package app.services.calculators;

import app.entities.Material;
import app.entities.OrderLine;

import java.util.ArrayList;
import java.util.List;



public class ScrewCalc {
    private static final String BUND_SKRUE = "BUNDSKRUE";
    private static final int BUND_SKRUE_PER_PAKKE = 200;
    // Skruer beregnes proportionelt ud fra guide eksemplet.
    // Fx 3 pakker af 200 bundskruer til 6*7,8 m (46,8m2 tag ca.) carport = 600/46,8 = 12,8 skruer pr m2
    private static final double BUND_SKRUER_PER_M2 = 12.8;

    private static final String STERN_SKRUE = "SKRUE_STERN";

    private static final int STERN_SKRUE_PAKKE_PER_CARPORT = 1;


    private static final String BESLAG_SKRUE = "BESLAGSKRUE";
    private static final int BESLAG_SKRUE_PER_PAKKE = 250;
    // 750 skruer på 780cm carportlængde som i guide rundet op. 750/780 = 0.96
    private static final double BESLAG_SKRUER_PER_CMLAENGDE = 0.96;




    List<Material> BundSkruer = new ArrayList<>();
    List<Material> SternSkruer = new ArrayList<>();
    List<Material> BeslagSkruer = new ArrayList<>();

    public ScrewCalc(List<Material> materials){
        for (Material m : materials){
            if(m.getType().equals(BUND_SKRUE)){
                BundSkruer.add(m);
            } else if (m.getType().equals(STERN_SKRUE)){
                SternSkruer.add(m);
            } else if (m.getType().equals(BESLAG_SKRUE)){
                BeslagSkruer.add(m);
            }
        }
    }



    public int minimumBottomScrewPacks(int carportLengthCm, int carportWidthCm) {
        double areaM2 = carportLengthCm * carportWidthCm / 10000.0;
        double screwsNeeded = areaM2 * BUND_SKRUER_PER_M2;
        return (int) Math.ceil(screwsNeeded / BUND_SKRUE_PER_PAKKE);
    }
    public int minimumBrackScrewPacks(int carportLengthCm){
        double screwsNeeded = carportLengthCm * BESLAG_SKRUER_PER_CMLAENGDE;
        return (int) Math.ceil(screwsNeeded / BESLAG_SKRUE_PER_PAKKE);
    }

    public int minimumSternSkruePakke(){
    return STERN_SKRUE_PAKKE_PER_CARPORT;



    }

    public List<OrderLine> calcScrew(int carportWidthCm , int carportLengthCm){
        List<OrderLine> lines = new ArrayList<>();

        lines.add(new OrderLine (BundSkruer.getFirst().getMaterialId(), minimumBottomScrewPacks(carportLengthCm,carportWidthCm), "Bundskruer til tagplader"));

        lines.add(new OrderLine (SternSkruer.getFirst().getMaterialId(), minimumSternSkruePakke(), "Sternskruer til montering af stern"));

        lines.add(new OrderLine (BeslagSkruer.getFirst().getMaterialId(), minimumBrackScrewPacks(carportLengthCm), "Beslagskruer til beslag og hulbånd"));

        return lines;
    }



}






