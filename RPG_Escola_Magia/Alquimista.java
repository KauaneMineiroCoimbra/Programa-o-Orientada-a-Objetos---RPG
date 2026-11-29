import java.util.Scanner;

public class Alquimista {
    public void conversar(Scanner sc, Jogador jogador) {
        System.out.println("\nMira, alquimista: As plantas do jardim guardam uma energia especial.");
        System.out.println("1) Comprar Elixir de Concentração (25 moedas): +2 conhecimento");
        System.out.println("2) Trocar 1 poção pelo Amuleto do Jardim");
        System.out.println("3) Pedir conselho");
        System.out.println("4) Sair");
        int opcao = lerOpcao(sc);
        if (opcao == 1) {
            if (jogador.gastarMoedas(25)) {
                jogador.aumentarConhecimento(2);
                jogador.desbloquear("raio");
                System.out.println("Mira: O elixir fortaleceu sua concentração e despertou o elemento Raio!");
            } else System.out.println("Mira: Você precisa de mais moedas.");
        } else if (opcao == 2) {
            if (jogador.temAmuleto()) {
                System.out.println("Mira: Você já tem o Amuleto do Jardim.");
            } else if (jogador.getPocoes() > 0) {
                jogador.consumirPocao();
                jogador.adicionarAmuleto();
                System.out.println("Mira: O Amuleto do Jardim é seu! Ele reduz o primeiro dano da batalha final.");
            } else System.out.println("Mira: Traga uma poção para fazermos a troca.");
        } else if (opcao == 3) {
            System.out.println("Mira: Converse com as pessoas antes de partir; cada uma sabe algo diferente.");
        } else System.out.println("Mira: Que a magia acompanhe você!");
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
