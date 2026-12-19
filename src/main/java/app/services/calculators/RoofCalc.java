package app.services.calculators;

import app.entities.Material;
import app.entities.OrderLine;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RoofCalc {
    private static final String ROOF_TYPE = "TAGPLADE";


    private static final int COVER_WIDTH_CM = 100;
    private static final int OVERLAP_LENGTH_CM = 20;



    private static final String DESCRIPTION = "Tagplader";

    private final List<Material> sheets = new ArrayList<>();

    public RoofCalc(List<Material> materials){
        for(Material m : materials){
            if(m.getType()!=null && m.getType().equals(ROOF_TYPE)){
                sheets.add(m);
            }
        }
        sheets.sort(Comparator.comparingInt(Material::getLength));
    }

    public int rows(int carportWidthCm){
        return (int) Math.ceil((double) carportWidthCm / COVER_WIDTH_CM);
    }

    public Material shortestFit(int neededCm) {
        for (Material m : sheets) {
            if (m.getLength() >= neededCm) {
                return m;
            }
        }
        throw new IllegalArgumentException("Ingen tagplader der er lang nok.");
    }

    public List<OrderLine> calcRoof(int carportWidthCm, int carportLengthCm){
        int rows = rows(carportWidthCm);
        Material longest = sheets.getLast();
        List<OrderLine> lines = new ArrayList<>();

        if(carportLengthCm <= longest.getLength()){
            Material sheet = shortestFit(carportLengthCm);
            lines.add(new OrderLine(sheet.getMaterialId(), rows, "Tagplader"));
        } else {
            int restCm = carportLengthCm - longest.getLength() + OVERLAP_LENGTH_CM;
            Material second = shortestFit(restCm);
            lines.add(new OrderLine(longest.getMaterialId(), rows, "Tagplader"));
            lines.add(new OrderLine(second.getMaterialId(), rows, "Tagplader"));
        }

        return lines;
    }

}
