public class Demonion extends Inimigo {
    private static final double BONUS_DANO_FURIA = 1.25;
    private static final double VULNERABILIDADE_FURIA = 1.3;

    private boolean furia = false;

    public Demonion() {
        super("Demonion", 500, 45, Elemento.FOGO);
    }

    public boolean emFuria() {
        return furia;
    }

    @Override
    public void fraseApresentacao() {
        System.out.println("\nDemonion: Eu sou o pior inimigo de todos! Muhahahaha!");
        System.out.println("Demonion: Esta floresta agora me pertence!");
    }

    @Override
    public void fraseMorte() {
        System.out.println("\nDemonion: Eu vou me vingar... O Mestre... não vai perdoar...");
        System.out.println("As chamas negras se apagam e o corpo de Demonion se desfaz em cinzas.");
    }

    @Override
    protected double multiplicadorDanoCausado() {
        return furia ? BONUS_DANO_FURIA : 1.0;
    }

    @Override
    protected double multiplicadorDanoRecebido() {
        return furia ? VULNERABILIDADE_FURIA : 1.0;
    }

    @Override
    protected void aoSofrerDano() {
        if (!furia && getVida() * 2 <= getVidaMaxima()) {
            entrarEmFuria();
        }
    }

    private void entrarEmFuria() {
        furia = true;
        System.out.println("\n*** ESTADO DE FÚRIA! ***");
        System.out.println("Demonion ruge e as chamas ao redor dele ficam negras!");
        System.out.println("Seus ataques ficam mais poderosos, mas a armadura de fogo racha e ele passa a receber mais dano!");
    }

    @Override
    protected int chanceHabilidadeEspecial1() {
        return furia ? 55 : 40;
    }

    @Override
    protected int chanceHabilidadeEspecial2() {
        return 70;
    }

    @Override
    protected boolean habilidadeEspecial2Util(Criatura alvo) {
        return !alvo.temEfeito("Queimadura");
    }

    @Override
    protected void ataqueBasico(Criatura alvo) {
        atacar(alvo, "Garra Flamejante", "Demonion rasga o ar com garras em chamas!", getAtaque(), getElemento());
    }

    @Override
    protected void habilidadeEspecial1(Criatura alvo) {
        atacar(alvo, "Explosão Infernal", "Uma explosão de fogo infernal engole tudo ao redor!", 70, getElemento());
    }

    @Override
    protected void habilidadeEspecial2(Criatura alvo) {
        atacar(alvo, "Maldição das Chamas", "Demonion sussurra uma maldição e chamas negras envolvem o alvo!", 35, getElemento());
        if (alvo.estaVivo()) {
            alvo.aplicarEfeito(new Queimadura(10, 2));
        }
    }
}
