import java.util.List;
import java.util.Scanner;

public class DesafioElemental {
    public static final String PERGUNTA = "Qual elemento utilizar?";
    public static final String MARCA_SITUACAO = "Situação ";
    public static final String MARCA_ERRO = "Resposta incorreta";

    private static final Elemento[] OPCOES = Elemento.values();

    private final Scanner sc;
    private final Jogador jogador;
    private final int danoPorErro;

    public DesafioElemental(Scanner sc, Jogador jogador, int danoPorErro) {
        this.sc = sc;
        this.jogador = jogador;
        this.danoPorErro = danoPorErro;
    }

    public int executar(List<SituacaoElemental> situacoes) {
        int erros = 0;
        for (int i = 0; i < situacoes.size(); i++) {
            erros += resolver(situacoes.get(i), i + 1, situacoes.size());
        }
        return erros;
    }

    private int resolver(SituacaoElemental situacao, int numero, int total) {
        int erros = 0;
        System.out.println("\n--- " + MARCA_SITUACAO + numero + "/" + total + " ---");
        System.out.println(situacao.getDescricao());
        while (true) {
            System.out.println(PERGUNTA);
            for (int i = 0; i < OPCOES.length; i++) {
                System.out.println((i + 1) + ") " + OPCOES[i].getNome());
            }
            System.out.println((OPCOES.length + 1) + ") Consultar o ciclo elemental");
            int escolha = lerOpcao(1, OPCOES.length + 1);

            if (escolha == OPCOES.length + 1) {
                mostrarCiclo();
                continue;
            }

            Elemento escolhido = OPCOES[escolha - 1];
            if (situacao.acertou(escolhido)) {
                System.out.println("Correto! " + escolhido.getNome() + " é a escolha certa.");
                System.out.println(situacao.getSucesso());
                return erros;
            }

            erros++;
            System.out.println(MARCA_ERRO + "! " + situacao.explicar(escolhido));
            System.out.println(situacao.getConsequenciaErro());
            aplicarConsequencia();
            System.out.println("Tente novamente.");
        }
    }

    private void aplicarConsequencia() {
        if (danoPorErro <= 0) {
            return;
        }
        int dano = Math.min(danoPorErro, jogador.getVida() - 1);
        if (dano <= 0) {
            return;
        }
        jogador.tomaDanoContinuo(dano, "corrupção");
        jogador.mostraVida();
    }

    public static void mostrarCiclo() {
        System.out.println("\nCiclo elemental (quem tem vantagem sobre quem):");
        for (Elemento e : OPCOES) {
            System.out.println("• " + e.getNome() + " vence " + RelacaoElemental.vantagemContra(e).getNome());
        }
        System.out.println("Usar o mesmo elemento do alvo causa pouco efeito.\n");
    }

    private int lerOpcao(int minimo, int maximo) {
        while (true) {
            System.out.print("Escolha: ");
            try {
                int opcao = Integer.parseInt(sc.nextLine().trim());
                if (opcao >= minimo && opcao <= maximo) {
                    return opcao;
                }
            } catch (NumberFormatException e) {
            }
            System.out.println("Opção inválida. Escolha entre " + minimo + " e " + maximo + ".");
        }
    }
}
