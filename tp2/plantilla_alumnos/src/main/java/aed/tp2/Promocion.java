package aed.tp2;

public class Promocion {
    private double factor;
    private boolean conTope; //Si es true, la promocion tiene tope y se tiene en cuenta el valor de tope
    private double tope;

    Promocion(double a, boolean b, double c) { //Deberían ser nombres más declarativos pero solo se usan una vez y se prefiere no terminar con algo como "factor = factor"
        factor = a;
        conTope = b;
        tope = c;
    }

    public double devolverFactor() {
        return factor;
    }

    public boolean devolverConTope() {
        return conTope;
    }
    
    public double devolverTope() {
        return tope;
    }

    public void bajarTope(double millas) {
        tope = tope - millas;
    }


}