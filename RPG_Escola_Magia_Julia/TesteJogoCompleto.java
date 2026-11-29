import java.io.PrintStream;

public class TesteJogoCompleto {
    private static final String[] ROTEIRO_INICIAL = {
        "Teste", "", "1", "",
        ">>", "1",
        "1", "^^", "1",
        "1", "<<", "1",
        "1", ">>", "1",
        "4", "3", "1", "",
        "4", "1", "1", "1", "6",
        "",
        "1", "1", "1", "1", "1", "1", "1", "1", "1", "1", "1", "1", "1", "1", "1",
        ""
    };

    private static final StringBuilder saida = new StringBuilder();

    public static void main(String[] args) throws Exception {
        boolean mostrar = args.length > 0 && args[0].equals("-v");
        PrintStream original = System.out;
        System.setOut(PilotoAutomatico.capturar(saida, mostrar ? original : null));
        System.setIn(new PilotoAutomatico(saida, "Teste", null, true, ROTEIRO_INICIAL));
        Jogo.main(new String[0]);
        System.setOut(original);

        String s = saida.toString();
        int tentativasBoots = contar(s, "TENTATIVA");
        boolean ok = s.contains("TESTE DOS ELEMENTOS CONCLUÍDO") && s.contains("PLANTAS PURIFICADAS")
                && s.contains("GUARDIÕES LIBERTADOS") && s.contains("CORREDOR ELEMENTAL SUPERADO")
                && s.contains("GUARDIÃO DAS RUÍNAS DERROTADO") && s.contains("libertadas da corrupção")
                && Jogo.getProgresso().campanhaConcluida() && s.contains("RECOMPENSA: Poção da Floresta Renascida")
                && s.contains("MESTRE DAS QUATRO LANÇAS") && s.contains("PURIFICADOR DA FLORESTA")
                && s.contains("FIM DE MALIGNUS") && s.contains("GUARDIÃO DE VALE-LUME");
        System.out.println("Partida completa automática: " + (ok ? "CONCLUÍDA" : "FALHOU"));
        System.out.println("Fúria ativada: " + s.contains("ESTADO DE FÚRIA") + " | Segunda fase: " + s.contains("SEGUNDA FASE")
                + " | Drenagem usada: " + s.contains("usa DRENAGEM VITAL"));
        System.out.println("Tentativas de batalha no total: " + tentativasBoots);
        if (!ok) System.exit(1);
    }

    private static int contar(String texto, String trecho) {
        int c = 0, i = 0;
        while ((i = texto.indexOf(trecho, i)) >= 0) { c++; i += trecho.length(); }
        return c;
    }
}
