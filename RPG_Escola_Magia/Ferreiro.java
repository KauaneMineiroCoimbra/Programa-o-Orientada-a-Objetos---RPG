import java.util.Scanner;

public class Ferreiro {
    public void conversar(Scanner sc, Jogador jogador) {
        System.out.println("\nBento, ferreiro: Bem-vindo à oficina! Um bom escudo ajuda muito.");
        System.out.println("1) Comprar escudo protetor (30 moedas)");
        System.out.println("2) Trocar um escudo por 15 moedas");
        System.out.println("3) Ouvir uma dica");
        System.out.println("4) Sair");
        int opcao = lerOpcao(sc);
        if (opcao == 1) {
            if (jogador.gastarMoedas(30)) {
                jogador.adicionarEscudo();
                System.out.println("Bento: Escudo equipado! Ele reduz o próximo dano em até 20 pontos.");
            } else System.out.println("Bento: Junte mais moedas e volte.");
        } else if (opcao == 2) {
            if (jogador.getEscudo() > 0) {
                jogador.removerEscudo();
                jogador.ganharMoedas(15);
                System.out.println("Bento: Negócio fechado. Obrigado pela troca!");
            } else System.out.println("Bento: Você não tem escudo para trocar.");
        } else if (opcao == 3) {
            System.out.println("Bento: Escudos protegem de um ataque. Poções podem ser usadas no seu turno.");
        } else System.out.println("Bento: Volte quando precisar de equipamento.");
    }

    private int lerOpcao(Scanner sc) {
        while (true) {
            System.out.print("Escolha: ");
            try {
                int valor = Integer.parseInt(sc.nextLine());
                if (valor >= 1 && valor <= 4) return valor;
            } catch (NumberFormatException e) { }
            System.out.println("Digite um número de 1 a 4.");
        }
    }
}
