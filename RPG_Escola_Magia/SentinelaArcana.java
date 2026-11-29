public class SentinelaArcana extends Inimigo {
    private static final String PRISAO = "Prisão Congelante";

    public SentinelaArcana() {
        super("Sentinela Arcana", 350, 40, Elemento.GELO);
    }

    @Override
    public void fraseApresentacao() {
        System.out.println("\nSentinela Arcana: Identifique-se, intruso. O gelo guarda estas salas.");
    }

    @Override
    public void fraseMorte() {
        System.out.println("\nSentinela Arcana: Protocolo encerrado... o gelo se parte em mil pedaços.");
    }

    @Override
    protected boolean habilidadeEspecial1Util(Criatura alvo) {
        return !alvo.temEfeito(PRISAO);
    }

    @Override
    protected int chanceHabilidadeEspecial2() {
        return 40;
    }

    @Override
    protected void ataqueBasico(Criatura alvo) {
        atacar(alvo, "Lança de Gelo", "A Sentinela arremessa uma lança de gelo cortante!", getAtaque(), getElemento());
    }

    @Override
    protected void habilidadeEspecial1(Criatura alvo) {
        atacar(alvo, "Prisão Congelante", "Correntes de gelo prendem os braços do aprendiz!", 30, getElemento());
        if (alvo.estaVivo()) {
            alvo.aplicarEfeito(new Enfraquecimento(PRISAO, 40, 1));
        }
    }

    @Override
    protected void habilidadeEspecial2(Criatura alvo) {
        atacar(alvo, "Avalanche", "Uma avalanche de gelo desaba sobre o alvo!", 65, getElemento());
    }
}
