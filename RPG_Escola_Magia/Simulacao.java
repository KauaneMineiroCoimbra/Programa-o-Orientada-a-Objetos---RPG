import java.io.PrintStream;
import java.util.Scanner;

// Simulação automática: o PilotoAutomatico joga a campanha inteira.
public class Simulacao {
    private static final int LIMITE_DERROTAS = 20;  // depois disso o robô desiste
    private static final String[] ROTEIRO = {
            "Robô", "", "1", "",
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

    // Devolve {concluiu (1 ou 0), vitórias, derrotas}.
    public static int[] jogar(Dificuldade nivel, int chanceAcerto, boolean mostrar) {
        Dificuldade nivelAnterior = Dificuldade.atual;
        boolean rankingAnterior = Ranking.ativo;
        PrintStream tela = System.out;
        StringBuilder saida = new StringBuilder();

        PilotoAutomatico piloto = new PilotoAutomatico(saida, "Robô", null, true, ROTEIRO) {
            @Override
            public int read(byte[] destino, int inicio, int tamanho) {
                if (contar(saida.toString(), "Você foi derrotado") >= LIMITE_DERROTAS) {
                    throw new FimDoRoteiro();
                }
                return super.read(destino, inicio, tamanho);
            }
        };
        piloto.chanceAcerto = chanceAcerto;

        boolean concluiu = false;
        try {
            Dificuldade.atual = nivel;
            Ranking.ativo = false;
            System.setOut(PilotoAutomatico.capturar(saida, mostrar ? tela : null));
            Jogo.prepararSessao(null, new Scanner(piloto, "UTF-8"));
            Jogo.main(new String[0]);
            concluiu = Jogo.getProgresso().campanhaConcluida();
        } catch (PilotoAutomatico.FimDoRoteiro e) {
            // o robô desistiu
        } finally {
            System.setOut(tela);
            Dificuldade.atual = nivelAnterior;
            Ranking.ativo = rankingAnterior;
        }

        int derrotas = contar(saida.toString(), "Você foi derrotado");
        int tentativas = contar(saida.toString(), "BATALHA — TENTATIVA");
        int vitorias = Math.max(0, tentativas - derrotas);
        return new int[]{concluiu ? 1 : 0, vitorias, derrotas};
    }

    public static void comparar(int chanceAcerto, int partidas) {
        System.out.println("\nSimulando " + partidas + " campanhas por nível (acerto: " + chanceAcerto + "%)...");
        for (Dificuldade nivel : Dificuldade.values()) {
            int concluidas = 0;
            int derrotas = 0;
            for (int i = 0; i < partidas; i++) {
                int[] r = jogar(nivel, chanceAcerto, false);
                concluidas += r[0];
                derrotas += r[2];
            }
            System.out.println(nivel.getNome() + ": concluiu " + concluidas + "/" + partidas
                    + " | média de derrotas: " + String.format("%.1f", (double) derrotas / partidas));
        }
    }

    private static int contar(String texto, String trecho) {
        int total = 0;
        for (int i = texto.indexOf(trecho); i >= 0; i = texto.indexOf(trecho, i + 1)) {
            total++;
        }
        return total;
    }
}
