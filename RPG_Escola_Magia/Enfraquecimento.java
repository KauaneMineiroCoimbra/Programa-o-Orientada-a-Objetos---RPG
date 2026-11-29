public class Enfraquecimento extends Efeito {
    private final int percentual;

    public Enfraquecimento(String nome, int percentual, int ataques) {
        super(nome, ataques);
        this.percentual = percentual;
    }

    @Override
    public String getDescricao() {
        return getNome() + " (-" + percentual + "% de dano "
                + (getDuracao() == 1 ? "no próximo ataque)" : "nos próximos " + getDuracao() + " ataques)");
    }

    @Override
    public int aoAtacar(int dano) {
        int reduzido = Math.max(1, (int) Math.round(dano * (100 - percentual) / 100.0));
        System.out.println("Efeito " + getNome() + ": seu ataque perde " + percentual
                + "% de força (de " + dano + " para " + reduzido + ").");
        reduzirDuracao();
        return reduzido;
    }
}
