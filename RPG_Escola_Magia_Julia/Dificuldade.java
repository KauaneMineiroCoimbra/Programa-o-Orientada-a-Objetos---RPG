// Níveis de dificuldade: mudam a vida e o dano dos inimigos.
public enum Dificuldade {
    FACIL("Fácil", 0.8, 0.75, 1),
    NORMAL("Normal", 1.0, 1.0, 2),
    DIFICIL("Difícil", 1.15, 1.15, 3);

    public static Dificuldade atual = NORMAL;  // nível escolhido no menu

    private final String nome;
    private final double multVida;
    private final double multDano;
    private final int multPontos;

    Dificuldade(String nome, double multVida, double multDano, int multPontos) {
        this.nome = nome;
        this.multVida = multVida;
        this.multDano = multDano;
        this.multPontos = multPontos;
    }

    public String getNome() { return nome; }
    public double getMultVida() { return multVida; }
    public double getMultDano() { return multDano; }
    public int getMultPontos() { return multPontos; }
}
