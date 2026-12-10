package app.calculators;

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
        List<OrderLine> lines = new ArrayList<>();

        BeamCalc beamCalc = new BeamCalc(materials);
        RafterCalc rafterCalc = new RafterCalc(materials);
        PostCalc postCalc = new PostCalc(materials);
        BeslagCalc beslagCalc = new BeslagCalc(materials);
        BoltCalc boltCalc = new BoltCalc(materials);
        SternCalc sternCalc = new SternCalc(materials);
        SkrueCalc skrueCalc = new SkrueCalc(materials);
        RoofCalc roofCalc = new RoofCalc(materials);


        lines.addAll(beamCalc.calcBeams(lengthCm));
        boolean hasJoint = beamCalc.hasJoint(lengthCm);

        lines.addAll(postCalc.calcPosts(lengthCm, hasJoint));
        int postCount = postCalc.calcPostsRow(lengthCm,hasJoint)*2;

        lines.addAll(rafterCalc.calcRafter(widthCm, lengthCm));
        int rafterCount = rafterCalc.rafterCount(lengthCm);

        lines.addAll(beslagCalc.calcBeslag(rafterCount));
        lines.addAll(boltCalc.calcBolt(postCount,hasJoint));

        lines.addAll(sternCalc.calcStern(widthCm, lengthCm));

        lines.addAll(skrueCalc.calcSkrue(widthCm,lengthCm));

        lines.addAll(roofCalc.calcRoof(widthCm, lengthCm));

        return lines;
    }





}
