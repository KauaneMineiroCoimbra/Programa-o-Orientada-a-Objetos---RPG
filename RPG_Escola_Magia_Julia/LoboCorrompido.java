public class LoboCorrompido extends Inimigo {
    private static final String UIVO = "Uivo Corrompido";

    public LoboCorrompido() {
        super("Lobo Corrompido", 180, 25, Elemento.VENTO);
    }

    @Override
    public void fraseApresentacao() {
        System.out.println("\nO Lobo Corrompido uiva e o vento gira em volta dele!");
    }

    @Override
    public void fraseMorte() {
        System.out.println("\nO Lobo Corrompido se dissolve numa rajada silenciosa...");
    }

    @Override
    protected int chanceHabilidadeEspecial2() {
        return 60;
    }

    @Override
    protected boolean habilidadeEspecial2Util(Criatura alvo) {
        return !alvo.temEfeito(UIVO);
    }

    @Override
    protected void ataqueBasico(Criatura alvo) {
        atacar(alvo, "Mordida", "O Lobo Corrompido crava os dentes no alvo!", getAtaque(), getElemento());
    }

    @Override
    protected void habilidadeEspecial1(Criatura alvo) {
        atacar(alvo, "Investida", "O Lobo Corrompido salta com todo o peso do corpo!", 40, null);
    }

    @Override
    protected void habilidadeEspecial2(Criatura alvo) {
        anunciar("Uivo Corrompido", "Um uivo sombrio ecoa e atordoa o aprendiz!");
        alvo.aplicarEfeito(new Enfraquecimento(UIVO, 30, 2));
    }
}
