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

    public List<OrderLine> calcPartsList(int carportWidthCm, int carportLengthCm){

        BeamCalc beamCalc = new BeamCalc(materials);
        RafterCalc rafterCalc = new RafterCalc(materials);
        PostCalc postCalc = new PostCalc(materials);
        BracketCalc bracketCalc = new BracketCalc(materials);
        BoltCalc boltCalc = new BoltCalc(materials);
        FasciaCalc fasciaCalc = new FasciaCalc(materials);
        ScrewCalc screwCalc = new ScrewCalc(materials);
        RoofCalc roofCalc = new RoofCalc(materials);
        StrapCalc strapCalc = new StrapCalc(materials);


        List<OrderLine> lines = new ArrayList<>(beamCalc.calcBeams(carportLengthCm));
        boolean hasJoint = beamCalc.hasJoint(carportLengthCm);

        lines.addAll(postCalc.calcPosts(carportLengthCm, hasJoint));
        int postCount = postCalc.calcPostsRow(carportLengthCm,hasJoint)*2;

        lines.addAll(rafterCalc.calcRafter(carportWidthCm, carportLengthCm));
        int rafterCount = rafterCalc.rafterCount(carportLengthCm);

        lines.addAll(bracketCalc.calcBracket(rafterCount));
        lines.addAll(boltCalc.calcBolt(postCount,hasJoint));

        lines.addAll(fasciaCalc.calcFascia(carportWidthCm, carportLengthCm));

        lines.addAll(screwCalc.calcScrew(carportWidthCm,carportLengthCm));

        lines.addAll(roofCalc.calcRoof(carportWidthCm, carportLengthCm));

        lines.addAll(strapCalc.calcStrap(carportWidthCm, carportLengthCm));

        return lines;
    }





}
