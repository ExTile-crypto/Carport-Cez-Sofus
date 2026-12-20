package app.services.calculators;

import app.entities.Material;
import app.entities.OrderLine;

import java.util.ArrayList;
import java.util.List;

public class BoltCalc {
    private static final String BOLT_TYPE = "BRAEDDEBOLT";
    private static final int BOLTS_PER_POST = 2;
    private static final int BOLTS_PER_JOINT = 2;


    private static final String WASHER_TYPE = "FIRKANTSKIVE";
    private static final int WASHERS_PER_BOLT = 1;

    private final Material bolt;
    private final Material washer;



    public BoltCalc(List<Material> materials){
        Material pickedBolt = null;
        Material pickedWasher = null;
        for (Material m : materials){
            if(m.getType()!=null && m.getType().equals(BOLT_TYPE)) {
                pickedBolt = m;
            }
            if(m.getType()!=null && m.getType().equals(WASHER_TYPE)) {
                pickedWasher = m;
            }
        }
        bolt = pickedBolt;
        washer = pickedWasher;
    }

    public int boltCountPost(int postCount, boolean hasJoint) {
        int boltCount = postCount * BOLTS_PER_POST;
        if (hasJoint) {
            return boltCount + BOLTS_PER_JOINT;
        } else {
            return boltCount;
        }
    }
    public int washerCount(int boltCount){
        int washers = boltCount * WASHERS_PER_BOLT;
        return washers;
    }

    public List<OrderLine> calcBolt(int postCount, boolean hasJoint){
        List<OrderLine> lines = new ArrayList<>();
        lines.add(new OrderLine(bolt.getMaterialId(), boltCountPost(postCount,hasJoint) , "bolte"));
        lines.add(new OrderLine(washer.getMaterialId(), washerCount(boltCountPost(postCount,hasJoint)) , "skiver"));
        return lines;
    }

}
