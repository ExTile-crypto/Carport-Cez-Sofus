package app.calculators;

import app.entities.Material;
import app.entities.Order;
import app.entities.OrderLine;

import java.util.ArrayList;
import java.util.List;

public class PostCalc {

    private static final String POST_TYPE = "STOLPE";

    //Antagelse
    private static final int MAX_DISTANCE_CM = 300;
    //Antagelse
    private static final int FRONT_OVERHANG_CM = 100;
    //Antagelse
    private static final int BACK_OVERHANG_CM = 30;
    private static final int ROWS = 2;
    private final Material post;
    private final String description = "description";

    List<Material> postList = new ArrayList<>();


    public PostCalc(List<Material> materials) {
        Material found = null;
        for (Material m : materials) {
            if (m.getType() != null && m.getType().equals(POST_TYPE)) {
                found = m;
                postList.add(m);
            }
        }
        post = found;
    }
    public int calcPostsRow(int carportLengthCm, boolean beamHasJoint) {
        int span = carportLengthCm - FRONT_OVERHANG_CM - BACK_OVERHANG_CM;
        int gaps = span / MAX_DISTANCE_CM;
        if (span % MAX_DISTANCE_CM != 0) {
            gaps++;
        }
        int posts = gaps + 1;
        if (beamHasJoint) {
            posts++;
        }
        return posts;

    }
    public List<OrderLine> calcPosts(int carportLengthCm, boolean beamHasJoint){
        int quantity = calcPostsRow(carportLengthCm, beamHasJoint)*ROWS;
        List<OrderLine> lines = new ArrayList<>();
        lines.add(new OrderLine(post.getMaterialId(),quantity,description));
        return lines;
    }


}
