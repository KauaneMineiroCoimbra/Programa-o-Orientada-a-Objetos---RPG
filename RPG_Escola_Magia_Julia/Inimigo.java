import java.util.Random;

public abstract class Inimigo extends Criatura {
    private int ataque;
    private Elemento elemento;
    private int turno = 0;
    private Random aleatorio = new Random();

    public Inimigo(String nome, int vida, int ataque, Elemento elemento) {
        super(nome, vida);
        this.ataque = ataque;
        this.elemento = elemento;
    }

    @Override
    public Elemento getElemento() {
        return elemento;
    }

    public Elemento getFraqueza() {
        return RelacaoElemental.fraquezaDe(elemento);
    }

    public void mostraAfinidade() {
        System.out.println("Afinidade: " + elemento.getNome() + " | Fraqueza: " + getFraqueza().getNome());
    }

    public int getAtaque() {
        return ataque;
    }

    public String getNomeCurto() {
        return getNome();
    }

    public void setAleatorio(Random aleatorio) {
        this.aleatorio = aleatorio;
    }

    protected boolean sorteio(int chance) {
        return aleatorio.nextInt(100) < chance;
    }

    protected int chanceHabilidadeEspecial1() {
        return 50;
    }

    protected int chanceHabilidadeEspecial2() {
        return 50;
    }

    protected boolean habilidadeEspecial1Util(Criatura alvo) {
        return true;
    }

    protected boolean habilidadeEspecial2Util(Criatura alvo) {
        return true;
    }

    protected double multiplicadorDanoCausado() {
        return 1.0;
    }

    protected double multiplicadorDanoRecebido() {
        return 1.0;
    }

    protected void aoSofrerDano() {
    }

    protected abstract void ataqueBasico(Criatura alvo);

    protected abstract void habilidadeEspecial1(Criatura alvo);

    protected abstract void habilidadeEspecial2(Criatura alvo);

    @Override
    public void fazAtaque(Criatura alvo) {
        turno++;
        if (turno % 3 == 0 && habilidadeEspecial2Util(alvo) && sorteio(chanceHabilidadeEspecial2())) {
            habilidadeEspecial2(alvo);
        } else if (turno % 2 == 0 && habilidadeEspecial1Util(alvo) && sorteio(chanceHabilidadeEspecial1())) {
            habilidadeEspecial1(alvo);
        } else {
            ataqueBasico(alvo);
        }
    }

    @Override
    public void tomaDano(int dano) {
        double multiplicador = multiplicadorDanoRecebido();
        if (dano > 0 && multiplicador != 1.0) {
            int ampliado = (int) Math.round(dano * multiplicador);
            System.out.println(getNomeCurto() + " está vulnerável! O dano recebido aumenta de "
                    + dano + " para " + ampliado + ".");
            dano = ampliado;
        }
        super.tomaDano(dano);
        if (estaVivo()) {
            aoSofrerDano();
        }
    }

    protected void anunciar(String nomeAtaque, String descricao) {
        System.out.println(getNomeCurto() + " usa " + nomeAtaque.toUpperCase() + "!");
        System.out.println(descricao);
    }

    protected void atacar(Criatura alvo, String nomeAtaque, String descricao, int dano, Elemento elementoAtaque) {
        anunciar(nomeAtaque, descricao);
        dano = (int) Math.round(dano * multiplicadorDanoCausado() * Dificuldade.atual.getMultDano());
        if (elementoAtaque != null) {
            System.out.println("O ataque carrega o poder de " + elementoAtaque.getNome() + "!");
        } else {
            System.out.println("É um ataque físico, sem elemento.");
        }
        alvo.tomaDanoElemental(dano, elementoAtaque);
    }
}
