import java.util.Scanner;

public class MissaoSecundaria {
    private boolean concluida;

    public void iniciar(Scanner sc, Jogador jogador) {
        if (concluida) {
            System.out.println("Téo: Você já me ajudou a recuperar as sementes. Obrigado de novo!");
            return;
        }
        System.out.println("\nTéo, jardineiro: O vento espalhou minhas sementes mágicas pelo pátio.");
        System.out.println("1) Usar Vento para encontrá-las");
        System.out.println("2) Usar Terra para abrir o canteiro com cuidado");
        System.out.println("3) Perguntar mais detalhes antes de aceitar");
        System.out.println("4) Deixar para depois");
        int escolha = lerOpcao(sc);
        if (escolha == 3) {
            System.out.println("Téo: Há sementes perto da fonte. O vento pode reuni-las sem machucar as plantas.");
            System.out.println("1) Tentar agora  2) Deixar para depois");
            escolha = lerOpcao(sc, 1, 2);
            if (escolha == 2) return;
            escolha = 1;
        }
        if (escolha == 4) {
            System.out.println("Téo: Tudo bem. Estarei por aqui se mudar de ideia.");
            return;
        }
        concluida = true;
        System.out.println(escolha == 1
                ? "Uma brisa reúne as sementes junto à fonte."
                : "A terra se abre delicadamente e revela as sementes escondidas.");
        System.out.println("Téo: Você salvou meu plantio! Aqui está sua recompensa.");
        jogador.ganharMoedas(30);
        jogador.aumentarConhecimento(1);
        jogador.desbloquear("gelo");
        System.out.println("Nova magia desbloqueada: Lança de Gelo (comando vv)!");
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
