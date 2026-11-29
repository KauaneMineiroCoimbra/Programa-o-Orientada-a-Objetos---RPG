public abstract class Efeito {
    private final String nome;
    private int duracao;

    protected Efeito(String nome, int duracao) {
        this.nome = nome;
        this.duracao = duracao;
    }

    public String getNome() {
        return nome;
    }

    public int getDuracao() {
        return duracao;
    }

    public boolean expirou() {
        return duracao <= 0;
    }

    protected void reduzirDuracao() {
        duracao--;
    }

    public abstract String getDescricao();

    public void aoFinalDoTurno(Criatura alvo) {
    }

    public int aoAtacar(int dano) {
        return dano;
    }
}
