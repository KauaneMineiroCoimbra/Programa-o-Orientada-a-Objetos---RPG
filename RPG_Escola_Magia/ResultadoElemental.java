public enum ResultadoElemental {
    VANTAGEM(1.5),
    RESISTENCIA(0.5),
    NORMAL(1.0);

    private final double multiplicador;

    ResultadoElemental(double multiplicador) {
        this.multiplicador = multiplicador;
    }

    public double getMultiplicador() {
        return multiplicador;
    }
}
