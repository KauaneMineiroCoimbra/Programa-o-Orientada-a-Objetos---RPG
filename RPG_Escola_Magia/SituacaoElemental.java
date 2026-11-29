public class SituacaoElemental {
    private final String descricao;
    private final Elemento alvo;
    private final String sucesso;
    private final String consequenciaErro;

    public SituacaoElemental(String descricao, Elemento alvo, String sucesso, String consequenciaErro) {
        this.descricao = descricao;
        this.alvo = alvo;
        this.sucesso = sucesso;
        this.consequenciaErro = consequenciaErro;
    }

    public String getDescricao() {
        return descricao;
    }

    public Elemento getAlvo() {
        return alvo;
    }

    public Elemento getCorreto() {
        return RelacaoElemental.fraquezaDe(alvo);
    }

    public String getSucesso() {
        return sucesso;
    }

    public String getConsequenciaErro() {
        return consequenciaErro;
    }

    public boolean acertou(Elemento escolhido) {
        return escolhido == getCorreto();
    }

    public String explicar(Elemento escolhido) {
        if (escolhido == alvo) {
            return "Usar " + escolhido.getNome() + " contra algo de " + alvo.getNome()
                    + " só reforça o alvo: ele resiste ao próprio elemento.";
        }
        return escolhido.getNome() + " não tem vantagem sobre " + alvo.getNome() + ". "
                + getCorreto().getNome() + " tem vantagem sobre " + alvo.getNome()
                + ", então " + alvo.getNome() + " é fraco contra " + getCorreto().getNome() + ".";
    }
}
