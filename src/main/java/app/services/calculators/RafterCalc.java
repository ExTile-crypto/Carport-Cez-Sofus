package app.services.calculators;

import app.entities.Material;

import app.entities.OrderLine;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RafterCalc {
    // Spær

    //Antagelse
    private static final int max_spacing_Cm = 50;
    private static final String RAFTER_TYPE = "SPAERTRAE";

    private final List<Material> rafterList = new ArrayList<>();

    public RafterCalc(List<Material> materials) {
        for (Material m : materials){
            if (m.getType()!=null && m.getType().equals(RAFTER_TYPE)){
                rafterList.add(m);
            }
        }
        rafterList.sort(Comparator.comparingInt(Material::getLength));
    }



    public int rafterCount(int carportlengthCm) {
        int raftercount = (int) Math.ceil((double) carportlengthCm / max_spacing_Cm);
        return raftercount + 1;
    }


    public double calcRafterSpacing(int carportlengthCm) {
        return (double) carportlengthCm / (rafterCount(carportlengthCm) - 1);
    }

    public List<OrderLine> calcRafter(int carportWidthCm, int carportlengthCm) {
        Material pick = null;
        for(Material m : rafterList) {
            if (m.getLength() >= carportWidthCm) {
                pick = m;
                break;
            }
        }
        List<OrderLine> lines = new ArrayList<>();
        lines.add(new OrderLine(pick.getMaterialId(), rafterCount(carportlengthCm), "Spær" ));
        return lines;
    }


}
