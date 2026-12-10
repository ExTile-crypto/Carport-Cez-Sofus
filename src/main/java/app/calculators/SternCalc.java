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

    private OrderLine coverEdges(int lengthCm, int edgeCount, List<Material> Stern, String description){

        int longest = Stern.getLast().getLength();

        //Færrest stern til en side rundet op.
        int boardPerEdge = (int) Math.ceil((double) lengthCm / longest);

        //Længden af stern for a dække
        int lengthPerBoardCm = (int) Math.ceil((double) lengthCm / boardPerEdge);


        //Sorteret liste finder første board der kan dække.
        Material pick = null;
        for (Material m : Stern){
            if(m.getLength() >= lengthPerBoardCm){
                pick = m;
                break;
            }
        }
        return new OrderLine(pick.getMaterialId(),  boardPerEdge*edgeCount, description);
    }


    public List<OrderLine> calcStern(int carportWidthCm, int carportlengthCm){
        List<OrderLine> lines = new ArrayList<>();

        // Forside og bagside stern. Kun overstern i forenden.
        lines.add(coverEdges(carportWidthCm, 2, understern, "Understern til forside og bagside"));
        lines.add(coverEdges(carportWidthCm, 1, overstern, "Understern til forside og bagside"));

        // Stern i siderne.
        lines.add(coverEdges(carportlengthCm, 2, understern, "Understern til siderne"));
        lines.add(coverEdges(carportlengthCm, 2, overstern, "Overstern til siderne"));

        return lines;
    }



}
