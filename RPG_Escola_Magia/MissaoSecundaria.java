import java.util.Scanner;
import java.util.function.Consumer;

public class MissaoSecundaria {
    private final String npc;
    private final String nomeNpc;
    private final String pedido;
    private final String detalhes;
    private final String opcao1;
    private final String resultado1;
    private final String opcao2;
    private final String resultado2;
    private final String agradecimento;
    private final Consumer<Jogador> recompensa;
    private boolean concluida;

    public MissaoSecundaria() {
        this("Téo, jardineiro", "Téo",
                "O vento espalhou minhas sementes mágicas pelo pátio.",
                "Há sementes perto da fonte. O vento pode reuni-las sem machucar as plantas.",
                "Usar Vento para encontrá-las", "Uma brisa reúne as sementes junto à fonte.",
                "Usar Terra para abrir o canteiro com cuidado", "A terra se abre delicadamente e revela as sementes escondidas.",
                "Você salvou meu plantio! Aqui está sua recompensa.",
                jogador -> {
                    jogador.ganharMoedas(30);
                    jogador.aumentarConhecimento(1);
                    jogador.desbloquear("gelo");
                    System.out.println("Nova magia desbloqueada: Lança de Gelo (comando vv)!");
                });
    }

    public MissaoSecundaria(String npc, String nomeNpc, String pedido, String detalhes,
                            String opcao1, String resultado1, String opcao2, String resultado2,
                            String agradecimento, Consumer<Jogador> recompensa) {
        this.npc = npc;
        this.nomeNpc = nomeNpc;
        this.pedido = pedido;
        this.detalhes = detalhes;
        this.opcao1 = opcao1;
        this.resultado1 = resultado1;
        this.opcao2 = opcao2;
        this.resultado2 = resultado2;
        this.agradecimento = agradecimento;
        this.recompensa = recompensa;
    }

    public boolean isConcluida() {
        return concluida;
    }

    public void iniciar(Scanner sc, Jogador jogador) {
        if (concluida) {
            System.out.println(nomeNpc + ": Você já me ajudou com isso. Obrigado de novo!");
            return;
        }
        System.out.println("\n" + npc + ": " + pedido);
        System.out.println("1) " + opcao1);
        System.out.println("2) " + opcao2);
        System.out.println("3) Perguntar mais detalhes antes de aceitar");
        System.out.println("4) Deixar para depois");
        int escolha = lerOpcao(sc);
        if (escolha == 3) {
            System.out.println(nomeNpc + ": " + detalhes);
            System.out.println("1) Tentar agora  2) Deixar para depois");
            escolha = lerOpcao(sc, 1, 2);
            if (escolha == 2) return;
            escolha = 1;
        }
        if (escolha == 4) {
            System.out.println(nomeNpc + ": Tudo bem. Estarei por aqui se mudar de ideia.");
            return;
        }
        concluida = true;
        System.out.println(escolha == 1 ? resultado1 : resultado2);
        System.out.println(nomeNpc + ": " + agradecimento);
        recompensa.accept(jogador);
    }

    private int lerOpcao(Scanner sc) {
        return lerOpcao(sc, 1, 4);
    }

    private int lerOpcao(Scanner sc, int minimo, int maximo) {
        while (true) {
            System.out.print("Escolha: ");
            try {
                int valor = Integer.parseInt(sc.nextLine());
                if (valor >= minimo && valor <= maximo) return valor;
            } catch (NumberFormatException e) { }
            System.out.println("Digite um número de " + minimo + " a " + maximo + ".");
        }
    }
}
