import java.util.function.BooleanSupplier;

public class EtapaCampanha {
    private final String titulo;
    private final Runnable acao;
    private final BooleanSupplier concluida;
    private final boolean opcional;

    public EtapaCampanha(String titulo, Runnable acao, BooleanSupplier concluida, boolean opcional) {
        this.titulo = titulo;
        this.acao = acao;
        this.concluida = concluida;
        this.opcional = opcional;
    }

    public String getTitulo() {
        return titulo;
    }

    public boolean isOpcional() {
        return opcional;
    }

    public boolean isConcluida() {
        return concluida.getAsBoolean();
    }

    public void executar() {
        acao.run();
    }

    public String rotulo() {
        return titulo + (opcional ? " (opcional)" : "") + (isConcluida() ? " [concluído]" : "");
    }
}
