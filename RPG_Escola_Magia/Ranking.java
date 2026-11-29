import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;

// Ranking com pontos, vitórias e derrotas, salvo em ranking.txt.
public class Ranking {
    public static boolean ativo = false;  // só o Menu liga (testes e robô não entram)
    static String arquivo = "ranking.txt";

    // Para cada nome guardamos: {pontos, vitórias, derrotas}
    private static Map<String, int[]> carregar() {
        Map<String, int[]> dados = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        File file = new File(arquivo);
        if (!file.exists()) return dados;

        try (Scanner leitor = new Scanner(file, "UTF-8")) {
            while (leitor.hasNextLine()) {
                String[] p = leitor.nextLine().split(";");
                if (p.length == 4) {
                    dados.put(p[0], new int[]{Integer.parseInt(p[1]),
                            Integer.parseInt(p[2]), Integer.parseInt(p[3])});
                }
            }
        } catch (Exception e) {
            System.out.println("(Não consegui ler o ranking.)");
        }
        return dados;
    }

    // Registra o resultado de uma batalha.
    public static void registrar(String nome, boolean venceu) {
        if (!ativo) return;
        Map<String, int[]> dados = carregar();
        String chave = nome.replace(";", " ").trim();
        int[] d = dados.computeIfAbsent(chave, n -> new int[3]);
        if (venceu) {
            d[0] += 100 * Dificuldade.atual.getMultPontos();
            d[1]++;
        } else {
            d[2]++;
        }

        try (PrintWriter escritor = new PrintWriter(arquivo, "UTF-8")) {
            for (Map.Entry<String, int[]> e : dados.entrySet()) {
                int[] v = e.getValue();
                escritor.println(e.getKey() + ";" + v[0] + ";" + v[1] + ";" + v[2]);
            }
        } catch (Exception e) {
            System.out.println("(Não consegui salvar o ranking.)");
        }
    }

    public static void mostrar() {
        ArrayList<Map.Entry<String, int[]>> lista = new ArrayList<>(carregar().entrySet());
        System.out.println("\n========== RANKING ==========");
        if (lista.isEmpty()) {
            System.out.println("Ainda não há ninguém no ranking.");
            return;
        }
        // Mais pontos primeiro; no empate, menos derrotas.
        lista.sort((a, b) -> a.getValue()[0] != b.getValue()[0]
                ? b.getValue()[0] - a.getValue()[0]
                : a.getValue()[2] - b.getValue()[2]);

        for (int i = 0; i < lista.size() && i < 10; i++) {
            int[] v = lista.get(i).getValue();
            int aproveitamento = v[1] * 100 / Math.max(1, v[1] + v[2]);
            System.out.println((i + 1) + "º " + lista.get(i).getKey() + " — " + v[0] + " pontos | Vitórias: "
                    + v[1] + " | Derrotas: " + v[2] + " | Aproveitamento: " + aproveitamento + "%");
        }
    }
}
