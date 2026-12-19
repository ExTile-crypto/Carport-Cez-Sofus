package app.services.calculators;

import app.entities.Material;
import app.entities.OrderLine;

import java.util.ArrayList;
import java.util.List;

public class BracketCalc {
    private static final String BESLAG_LEFT = "BESLAG_VENSTRE";
    private static final String BESLAG_RIGHT = "BESLAG_HOEJRE";
    List<Material> beslagList = new ArrayList<>();

    private Material left;
    private Material right;


    public BracketCalc(List<Material> materials){
        Material pickedLeft = null;
        Material pickedRight = null;

        for (Material m : materials){
            if (m.getType()!=null && m.getType().equals(BESLAG_LEFT)){
                pickedLeft = m;
            } else if (m.getType().equals(BESLAG_RIGHT)){
                pickedRight = m;
            }
        }
        left = pickedLeft;
        right = pickedRight;
    }

    public List<OrderLine> calcBracket(int rafterCount){
        List<OrderLine> lines = new ArrayList<>();
        lines.add(new OrderLine(left.getMaterialId(), rafterCount, "Universal beslag venstre"));
        lines.add(new OrderLine(right.getMaterialId(), rafterCount, "Universal beslag hoejre"));
        return lines;
    }
    }

