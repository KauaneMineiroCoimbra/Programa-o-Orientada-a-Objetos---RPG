public class Boots extends Inimigo {
    private static final int CHANCE_ABALO = 50;
    private static final String ABALO = "Abalo Sísmico";

    public Boots() {
        super("Boots, o Monstro das Ferramentas Perdidas", 360, 35, Elemento.TERRA);
    }

    @Override
    public void fraseApresentacao() {
        System.out.println("\nBOOTs: BIIIIIP! BZZZT! Quem ousa mexer no meu jardim?");
        System.out.println("BOOTs: Eu sou o guardiao dos comandos perdidos!");
    }

    @Override
    public void fraseMorte() {
        System.out.println("\nBOOTs: Bzz... talvez... eu só precisasse de uma manutenção...");
        System.out.println("BOOTs se desfaz em pequenas engrenagens luminosas.");
    }

    @Override
    public String getNomeCurto() {
        return "Boots";
    }

    @Override
    protected int chanceHabilidadeEspecial1() {
        return 60;
    }

    @Override
    protected int chanceHabilidadeEspecial2() {
        return 60;
    }

    @Override
    protected void ataqueBasico(Criatura alvo) {
        atacar(alvo, "Pancada Mecânica", "Um braço de metal desce com um CLANG!", getAtaque(), getElemento());
    }

    @Override
    protected void habilidadeEspecial1(Criatura alvo) {
        atacar(alvo, "Chuva de Ferramentas", "Chaves, martelos e parafusos despencam das engrenagens!", 50, getElemento());
    }

    @Override
    protected void habilidadeEspecial2(Criatura alvo) {
        atacar(alvo, "Terremoto Artificial", "Os pistões de Boots batem no chão e o jardim estremece! BZZZT!", 40, getElemento());
        if (!alvo.estaVivo()) {
            return;
        }
        if (sorteio(CHANCE_ABALO)) {
            alvo.aplicarEfeito(new Enfraquecimento(ABALO, 30, 1));
        } else {
            System.out.println("Você mantém o equilíbrio e o tremor não afeta seu próximo ataque.");
        }
    }
}
