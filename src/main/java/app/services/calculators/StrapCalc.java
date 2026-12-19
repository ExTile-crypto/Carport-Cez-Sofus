package app.services.calculators;

import app.entities.Material;
import app.entities.OrderLine;

import java.util.ArrayList;
import java.util.List;

public class StrapCalc {
    private static final String STRAP_TYPE = "HULBAAND";
    private static final String DESCRIPTION = " Hulbånd til vindkryds";


    private static final int DIAGONALS = 2;


    //En rulle er 10m = 1000cm.
    private static final int ROLL_LENGTH_CM = 1000;

    private final Material strap;

    public StrapCalc(List<Material> materials) {
        Material found = null;
        for (Material m : materials){
            if(m.getType() != null && m.getType().equals(STRAP_TYPE)){
                found = m;
            }
        }
        strap = found;
    }

//Hvis hulbåndet er en diagonal på en rektangel(Hjørne til hjørne), er længden tilsvarende med diagonalens længde. Vi bruger pythagoras.
    public double strapLengthCm(int carportWidthCm, int carportLengthCm){
        double diagonalCm = Math.sqrt(carportWidthCm * carportWidthCm + carportLengthCm * carportLengthCm);

        return diagonalCm * DIAGONALS;
    }

    public int rollCount(int carportWidthCm, int carportLengthCm){
        double neededCm = strapLengthCm(carportWidthCm, carportLengthCm);
        return (int) Math.ceil(neededCm/ROLL_LENGTH_CM);
    }

    public List<OrderLine> calcStrap(int carportWidthCm, int carportLengthCm){
        List<OrderLine> lines = new ArrayList<>();
        lines.add(new OrderLine(strap.getMaterialId(), rollCount(carportWidthCm,carportLengthCm), DESCRIPTION));
        return lines;
    }

}
