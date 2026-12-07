package app.calculators;

import app.entities.Material;
import app.entities.OrderLine;

import java.util.ArrayList;
import java.util.List;

public class BoltCalc {
    private static final String BOLT_TYPE = "BRAEDDEBOLT";
    private static final int BOLTS_PER_POST = 2;
    private static final int BOLTS_PER_JOINT = 2;

    private final Material bolt;



    public BoltCalc(List<Material> materials){
        Material pickedBolt = null;
        for (Material m : materials){
            if(m.getType()!=null && m.getType().equals(BOLT_TYPE)) {
                pickedBolt = m;
            }
        }
        bolt = pickedBolt;
    }
    public int boltCountPost(int postCount, boolean hasJoint) {
        int boltCount = postCount * BOLTS_PER_POST;
        if (hasJoint) {
            return boltCount + BOLTS_PER_JOINT;
        } else {
            return boltCount;
        }
    }
    public List<OrderLine> calcBolt(int postCount, boolean hasJoint){
        List<OrderLine> lines = new ArrayList<>();
        lines.add(new OrderLine(bolt.getMaterialId(), boltCountPost(postCount,hasJoint) , "bolte"));
        return lines;
    }

}
