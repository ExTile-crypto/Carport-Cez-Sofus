package app.calculators;

import app.entities.Material;
import app.entities.Order;
import app.entities.OrderLine;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class BeamCalc {

    //Remme
    private static final String BEAM_TYPE = "SPAERTRAE";

    List<Material> beamList = new ArrayList<>();


    public BeamCalc(List<Material> materials){
        for (Material m : materials){
            if (m.getType()!=null && m.getType().equals(BEAM_TYPE)){
                beamList.add(m);
            }
        }
        beamList.sort(Comparator.comparingInt(Material::getLength));
    }

    public List<OrderLine> calcBeams(int carportLengthCm){
        Material longest = beamList.get(beamList.size() - 1);
        Material pick = null;

        for(Material m : beamList){
            if (m.getLength() >= carportLengthCm){
                pick = m;
                break;
            }
        }
        if (pick == null) {
            pick = longest;
        }
        int row = carportLengthCm / pick.getLength();
        if (carportLengthCm % pick.getLength() != 0){
            row++;
        }
        // Minimum to spær per carport.
        int quantity = row*2;

        List<OrderLine> lines = new ArrayList<>();
        lines.add(new OrderLine(pick.getMaterialId(), quantity,"remme"));
        return lines;
    }
    public boolean hasJoint(int carportLengthCm){
        return carportLengthCm > beamList.get(beamList.size() - 1).getLength();

    }


}
