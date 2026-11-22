import java.util.Scanner;

public class Comerciante {
    public void conversar(Scanner sc, Jogador jogador) {
        System.out.println("\nLia, comerciante: Olá, " + jogador.getNome() + "! O que você procura?");
        System.out.println("1) Poção de cura (20 moedas)");
        System.out.println("2) Trocar 1 poção por 12 moedas");
        System.out.println("3) Saber como funciona a feira");
        System.out.println("4) Sair");
        int opcao = lerOpcao(sc, 1, 4);
        if (opcao == 1) {
            if (jogador.gastarMoedas(20)) {
                jogador.adicionarPocao();
                System.out.println("Lia: Uma poção para sua mochila. Boa aventura!");
            } else System.out.println("Lia: Você ainda não tem moedas suficientes.");
        } else if (opcao == 2) {
            if (jogador.getPocoes() > 0) {
                jogador.consumirPocao();
                jogador.ganharMoedas(12);
                System.out.println("Lia: Feito! Você trocou uma poção por 12 moedas.");
            } else System.out.println("Lia: Você não tem poção para trocar.");
        } else if (opcao == 3) {
            System.out.println("Lia: Ajudar moradores rende moedas. Cuide do seu inventário!");
        } else System.out.println("Lia: Até a próxima!");
    }

    private int lerOpcao(Scanner sc, int min, int max) {
        while (true) {
            System.out.print("Escolha: ");
            try {
                int valor = Integer.parseInt(sc.nextLine());
                if (valor >= min && valor <= max) return valor;
            } catch (NumberFormatException e) { }
            System.out.println("Digite um número de " + min + " a " + max + ".");
        }
    }
}
