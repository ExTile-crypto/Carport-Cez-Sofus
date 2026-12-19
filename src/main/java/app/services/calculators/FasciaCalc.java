package app.services.calculators;

import app.entities.Material;
import app.entities.OrderLine;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class FasciaCalc {
    private static final String OVER_STERN_TYPE = "OVERSTERN";
    private static final String UNDER_STERN_TYPE = "UNDERSTERN";
    private static final String VAND_BRAEDT = "VANDBRAEDT";

    List<Material> overstern = new ArrayList<>();
    List<Material> understern = new ArrayList<>();
    List<Material> vandbraedt = new ArrayList<>();

    public FasciaCalc(List<Material> materials){

            for (Material m : materials){
                if(m.getType()!=null && m.getType().equals(OVER_STERN_TYPE)){
                    overstern.add(m);
                }
                if(m.getType()!=null && m.getType().equals(UNDER_STERN_TYPE)){
                    understern.add(m);
                }
                if(m.getType()!=null && m.getType().equals(VAND_BRAEDT)){
                    vandbraedt.add(m);
                }
            }
            overstern.sort(Comparator.comparingInt(Material::getLength));
            understern.sort(Comparator.comparingInt(Material::getLength));
            vandbraedt.sort(Comparator.comparingInt(Material::getLength));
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


    public List<OrderLine> calcFascia(int carportWidthCm, int carportLengthCm){
        List<OrderLine> lines = new ArrayList<>();

        // Forside og bagside stern. Kun overstern i forenden.
        lines.add(coverEdges(carportWidthCm, 2, understern, "Understern til forside og bagside"));
        lines.add(coverEdges(carportWidthCm, 1, overstern, "overstern til forside"));

        // Stern i siderne.
        lines.add(coverEdges(carportLengthCm, 2, understern, "Understern til siderne"));
        lines.add(coverEdges(carportLengthCm, 2, overstern, "Overstern til siderne"));

        lines.add(coverEdges(carportWidthCm, 1, vandbraedt, "Vandbrædt på stern til forside"));
        lines.add(coverEdges(carportLengthCm, 2, vandbraedt, "Vandbrædt på stern til siderne"));

        return lines;
    }



}
