package app.services.calculators;

import app.entities.Material;
import app.entities.OrderLine;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class FasciaCalc {
    private static final String UPPER_FASCIA_TYPE = "OVERSTERN";
    private static final String LOWER_FASCIA_TYPE = "UNDERSTERN";
    private static final String WATER_BOARD_TYPE = "VANDBRAEDT";

    List<Material> upperFascia = new ArrayList<>();
    List<Material> lowerFascia = new ArrayList<>();
    List<Material> waterBoards = new ArrayList<>();

    public FasciaCalc(List<Material> materials){

            for (Material m : materials){
                if(m.getType()!=null && m.getType().equals(UPPER_FASCIA_TYPE)){
                    upperFascia.add(m);
                }
                if(m.getType()!=null && m.getType().equals(LOWER_FASCIA_TYPE)){
                    lowerFascia.add(m);
                }
                if(m.getType()!=null && m.getType().equals(WATER_BOARD_TYPE)){
                    waterBoards.add(m);
                }
            }
            upperFascia.sort(Comparator.comparingInt(Material::getLength));
            lowerFascia.sort(Comparator.comparingInt(Material::getLength));
            waterBoards.sort(Comparator.comparingInt(Material::getLength));
    }

    private OrderLine coverEdges(int lengthCm, int edgeCount, List<Material> boards, String description){

        int longest = boards.getLast().getLength();

        //Færrest stern til en side rundet op.
        int boardPerEdge = (int) Math.ceil((double) lengthCm / longest);

        //Længden af stern for a dække
        int lengthPerBoardCm = (int) Math.ceil((double) lengthCm / boardPerEdge);


        //Sorteret liste finder første board der kan dække.
        Material pick = null;
        for (Material m : boards){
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
        lines.add(coverEdges(carportWidthCm, 2, lowerFascia, "Understern til forside og bagside"));
        lines.add(coverEdges(carportWidthCm, 1, upperFascia, "overstern til forside"));

        // Stern i siderne.
        lines.add(coverEdges(carportLengthCm, 2, lowerFascia, "Understern til siderne"));
        lines.add(coverEdges(carportLengthCm, 2, upperFascia, "Overstern til siderne"));

        lines.add(coverEdges(carportWidthCm, 1, waterBoards, "Vandbrædt på stern til forside"));
        lines.add(coverEdges(carportLengthCm, 2, waterBoards, "Vandbrædt på stern til siderne"));

        return lines;
    }



}
