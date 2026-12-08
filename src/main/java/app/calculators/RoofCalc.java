package app.calculators;

import app.entities.Material;
import app.entities.OrderLine;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RoofCalc {
    private static final String ROOF_TYPE = "TAGPLADE";
    private static final int COVER_WIDTH_CM = 100;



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
        return carportWidthCm / COVER_WIDTH_CM;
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
        int rows = carportWidthCm / COVER_WIDTH_CM;

        Material longest = sheets.getLast();
        List<OrderLine> lines = new ArrayList<>();

        if(carportLengthCm <= longest.getLength()){
            Material sheet = shortestFit(carportLengthCm) ;

        }


        return lines;
    }

}
