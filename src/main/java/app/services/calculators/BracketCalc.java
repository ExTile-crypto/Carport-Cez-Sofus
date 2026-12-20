package app.services.calculators;

import app.entities.Material;
import app.entities.OrderLine;

import java.util.ArrayList;
import java.util.List;

public class BracketCalc {
    private static final String BRACKET_LEFT_TYPE = "BESLAG_VENSTRE";
    private static final String BRACKET_RIGHT_TYPE = "BESLAG_HOEJRE";
    List<Material> bracketList = new ArrayList<>();

    private Material left;
    private Material right;


    public BracketCalc(List<Material> materials){
        Material pickedLeft = null;
        Material pickedRight = null;

        for (Material m : materials){
            if (m.getType()!=null && m.getType().equals(BRACKET_LEFT_TYPE)){
                pickedLeft = m;
            } else if (m.getType().equals(BRACKET_RIGHT_TYPE)){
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

