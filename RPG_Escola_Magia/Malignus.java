public class Malignus extends Inimigo {
    private static final int DRENAGEM = 40;
    private static final int PERCENTUAL_RECUPERADO = 75;
    private static final double BONUS_DANO_FASE_2 = 1.3;
    private static final String SOBRECARGA = "Sobrecarga";

    private int fase = 1;

    public Malignus() {
        super("Malignus", 1000, 45, Elemento.RAIO);
    }

    public int getFase() {
        return fase;
    }

    @Override
    public void fraseApresentacao() {
        System.out.println("\nMalignus: Finalmente livre! A magia desta escola será minha!");
        System.out.println("Malignus: Eu vou te mataaaaar!");
    }

    @Override
    public void fraseMorte() {
        System.out.println("\nMalignus: Nããããããããããão!");
        System.out.println("Os raios se dispersam, o selo das ruínas brilha de novo e a escuridão some.");
    }

    @Override
    protected double multiplicadorDanoCausado() {
        return fase == 2 ? BONUS_DANO_FASE_2 : 1.0;
    }

    @Override
    protected void aoSofrerDano() {
        if (fase == 1 && getVida() * 2 <= getVidaMaxima()) {
            iniciarSegundaFase();
        }
    }

    private void iniciarSegundaFase() {
        fase = 2;
        System.out.println("\n*** SEGUNDA FASE ***");
        System.out.println("O céu das ruínas se parte em relâmpagos. Malignus ri, e a voz dele ecoa por toda a floresta:");
        System.out.println("Malignus: Você realmente me feriu... agora vai conhecer o meu verdadeiro poder!");
        System.out.println("A energia roubada de Demonion e da floresta flui para ele. Seus ataques ficam mais fortes, "
                + "e ele aprende a drenar a vida de quem o enfrenta!");
    }

    @Override
    protected int chanceHabilidadeEspecial1() {
        return fase == 2 ? 60 : 50;
    }

    @Override
    protected int chanceHabilidadeEspecial2() {
        return 80;
    }

    @Override
    protected boolean habilidadeEspecial2Util(Criatura alvo) {
        return fase == 2 && getVida() <= getVidaMaxima() - DRENAGEM;
    }

    @Override
    protected void ataqueBasico(Criatura alvo) {
        atacar(alvo, "Descarga Elétrica", "Um raio estala entre as mãos de Malignus!", getAtaque(), getElemento());
    }

    @Override
    protected void habilidadeEspecial1(Criatura alvo) {
        atacar(alvo, "Tempestade Arcana", "Nuvens negras se abrem e raios arcanos caem do céu!", 75, getElemento());
        if (fase == 2 && alvo.estaVivo()) {
            alvo.aplicarEfeito(new Enfraquecimento(SOBRECARGA, 25, 1));
        }
    }

    @Override
    protected void habilidadeEspecial2(Criatura alvo) {
        int vidaAntes = alvo.getVida();
        atacar(alvo, "Drenagem Vital", "Fios de eletricidade sugam a energia vital do alvo!", DRENAGEM, getElemento());
        int drenado = vidaAntes - alvo.getVida();
        int antes = getVida();
        cura(drenado * PERCENTUAL_RECUPERADO / 100);
        System.out.println("Malignus recupera " + (getVida() - antes) + " pontos de vida! ("
                + getVida() + "/" + getVidaMaxima() + ")");
    }
}
