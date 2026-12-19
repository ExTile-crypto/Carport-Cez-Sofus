package app.services.calculators;

import app.entities.Material;
import app.entities.OrderLine;

import java.util.ArrayList;
import java.util.List;


public class CarportCalculator {
    private final List<Material> materials;


    public CarportCalculator(List<Material> materials){
        this.materials = materials;
    }

    public List<OrderLine> calcPartsList(int widthCm, int lengthCm){

        BeamCalc beamCalc = new BeamCalc(materials);
        RafterCalc rafterCalc = new RafterCalc(materials);
        PostCalc postCalc = new PostCalc(materials);
        BracketCalc bracketCalc = new BracketCalc(materials);
        BoltCalc boltCalc = new BoltCalc(materials);
        FasciaCalc fasciaCalc = new FasciaCalc(materials);
        ScrewCalc screwCalc = new ScrewCalc(materials);
        RoofCalc roofCalc = new RoofCalc(materials);
        StrapCalc strapCalc = new StrapCalc(materials);


        List<OrderLine> lines = new ArrayList<>(beamCalc.calcBeams(lengthCm));
        boolean hasJoint = beamCalc.hasJoint(lengthCm);

        lines.addAll(postCalc.calcPosts(lengthCm, hasJoint));
        int postCount = postCalc.calcPostsRow(lengthCm,hasJoint)*2;

        lines.addAll(rafterCalc.calcRafter(widthCm, lengthCm));
        int rafterCount = rafterCalc.rafterCount(lengthCm);

        lines.addAll(bracketCalc.calcBracket(rafterCount));
        lines.addAll(boltCalc.calcBolt(postCount,hasJoint));

        lines.addAll(fasciaCalc.calcFascia(widthCm, lengthCm));

        lines.addAll(screwCalc.calcScrew(widthCm,lengthCm));

        lines.addAll(roofCalc.calcRoof(widthCm, lengthCm));

        lines.addAll(strapCalc.calcStrap(widthCm, lengthCm));

        return lines;
    }





}
