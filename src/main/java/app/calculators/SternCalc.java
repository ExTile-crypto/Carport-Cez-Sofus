package app.calculators;

import app.entities.Material;
import app.entities.OrderLine;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SternCalc {
    private static final String OVER_STERN_TYPE = "OVERSTERN";
    private static final String UNDER_STERN_TYPE = "UNDERSTERN";
    List<Material> overstern = new ArrayList<>();
    List<Material> understern = new ArrayList<>();

    public SternCalc(List<Material> materials){

            for (Material m : materials){
                if(m.getType()!=null && m.getType().equals(OVER_STERN_TYPE)){
                    overstern.add(m);
                }
                if(m.getType()!=null && m.getType().equals(UNDER_STERN_TYPE)){
                    understern.add(m);
                }
            }
            overstern.sort(Comparator.comparingInt(Material::getLength));
            understern.sort(Comparator.comparingInt(Material::getLength));

    }

    public List<OrderLine> calcStern(int carportWidthCm, int carportlengthCm){
        List<OrderLine> lines = new ArrayList<>();


    }


    private OrderLine coverEdges(int lengthCm, List<Material> Stern, String description){
        Material stern = null;


    }

}
