import java.util.Scanner;

// Menu principal. Execute esta classe.
public class Menu {
    private static final Scanner teclado = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n========== MENU PRINCIPAL ==========");
            System.out.println("1) Jogar a aventura");
            System.out.println("2) Simulação automática");
            System.out.println("3) Ver ranking");
            System.out.println("4) Ver histórico das batalhas");
            System.out.println("5) Sair");
            int opcao = ler(1, 5);

            if (opcao == 1) {
                Dificuldade.atual = escolherNivel();
                Ranking.ativo = true;
                Jogo.prepararSessao(null, teclado);
                Jogo.main(new String[0]);
                Ranking.ativo = false;
            } else if (opcao == 2) {
                simular();
            } else if (opcao == 3) {
                Ranking.mostrar();
            } else if (opcao == 4) {
                Historico.mostrarSalvo();
            } else {
                return;
            }
        }
    }

    private static void simular() {
        System.out.println("\n1) Assistir a uma partida");
        System.out.println("2) Comparar os níveis (10 partidas cada)");
        int modo = ler(1, 2);
        System.out.println("\nO robô acerta os comandos: 1) 30%  2) 50%  3) 100%");
        int[] chances = {30, 50, 100};
        int chance = chances[ler(1, 3) - 1];

        if (modo == 1) {
            int[] r = Simulacao.jogar(escolherNivel(), chance, true);
            System.out.println("\nSIMULAÇÃO: " + (r[0] == 1 ? "campanha concluída" : "o robô desistiu")
                    + " | Vitórias: " + r[1] + " | Derrotas: " + r[2]);
        } else {
            Simulacao.comparar(chance, 10);
        }
    }

    private static Dificuldade escolherNivel() {
        System.out.println("\nDificuldade: 1) Fácil  2) Normal  3) Difícil");
        return Dificuldade.values()[ler(1, 3) - 1];
    }

    private static int ler(int minimo, int maximo) {
        while (true) {
            System.out.print("Escolha: ");
            try {
                int valor = Integer.parseInt(teclado.nextLine().trim());
                if (valor >= minimo && valor <= maximo) return valor;
            } catch (NumberFormatException e) {
                // não era número
            }
            System.out.println("Opção inválida.");
        }
    }
}
