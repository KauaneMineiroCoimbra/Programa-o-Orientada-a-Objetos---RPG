import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

// Histórico das jogadas de uma tentativa de batalha.
public class Historico {
    static String arquivo = "historico.txt";

    private final ArrayList<String> jogadas = new ArrayList<>();
    private int turno = 0;
    private int danoCausado = 0;
    private int vidaPerdida = 0;
    private int magias = 0;
    private int acertos = 0;

    public void magia(Elemento elemento, boolean acertou, int dano, Criatura inimigo) {
        turno++;
        magias++;
        if (acertou) acertos++;
        danoCausado += dano;
        jogadas.add("Turno " + turno + ": você usou " + elemento.getNome()
                + (acertou ? " (acertou)" : " (errou o comando)") + " -> " + dano + " de dano"
                + " (inimigo: " + inimigo.getVida() + "/" + inimigo.getVidaMaxima() + ")");
    }

    public void pocao(int cura, Criatura jogador) {
        turno++;
        jogadas.add("Turno " + turno + ": você usou poção -> +" + cura + " de vida"
                + " (você: " + jogador.getVida() + "/" + jogador.getVidaMaxima() + ")");
    }

    public void inimigo(String nome, int perda, Criatura jogador) {
        vidaPerdida += perda;
        jogadas.add("Turno " + turno + ": " + nome + " atacou -> você perdeu " + perda + " de vida"
                + " (você: " + jogador.getVida() + "/" + jogador.getVidaMaxima() + ")");
    }

    // Mostra o resumo e, se for um jogo de verdade, salva no arquivo.
    public void encerrar(String titulo, boolean venceu) {
        String resultado = venceu ? "VITÓRIA" : "DERROTA";
        System.out.println("\n----- RESUMO: " + resultado + " -----");
        System.out.println("Turnos: " + turno + " | Comandos certos: " + acertos + "/" + magias);
        System.out.println("Dano causado: " + danoCausado + " | Vida perdida: " + vidaPerdida);

        if (!Ranking.ativo) return;
        try (PrintWriter escritor = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(arquivo, true), "UTF-8"))) {
            escritor.println("=== " + titulo + " | " + resultado);
            for (String jogada : jogadas) {
                escritor.println(jogada);
            }
        } catch (Exception e) {
            System.out.println("(Não consegui salvar o histórico.)");
        }
    }

    // Mostra as últimas 60 linhas salvas.
    public static void mostrarSalvo() {
        ArrayList<String> linhas = new ArrayList<>();
        try (Scanner leitor = new Scanner(new File(arquivo), "UTF-8")) {
            while (leitor.hasNextLine()) {
                linhas.add(leitor.nextLine());
            }
        } catch (Exception e) {
            System.out.println("Ainda não há batalhas salvas.");
        }
        for (int i = Math.max(0, linhas.size() - 60); i < linhas.size(); i++) {
            System.out.println(linhas.get(i));
        }
    }
}
