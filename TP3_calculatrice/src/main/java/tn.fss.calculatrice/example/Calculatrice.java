package tn.fss.calculatrice.example;

public class Calculatrice {
    public double addition(double a, double b) { return a + b; }
    public double soustraction(double a, double b) { return a - b; }
    public double multiplication(double a, double b) { return a * b; }

    public double division(double a, double b) {
        if (b == 0) throw new IllegalArgumentException("Division par zéro impossible");
        return a / b;
    }
}
