import java.util.Scanner;
import java.util.function.Supplier;

public class Batalha {
    private static final String[] ELEMENTOS = {"agua", "fogo", "terra", "vento", "gelo", "raio"};
    private static final String[] ROTULOS = {
            "Lança de Água — ataque seguro",
            "Lança de Fogo — ataque forte",
            "Lança de Terra — ataque equilibrado",
            "Lança de Vento — ataque veloz",
            "Lança de Gelo (se desbloqueada)",
            "Lança de Raio (se desbloqueada)"
    };
    private static final int OPCAO_STATUS = 7;
    private static final int OPCAO_POCAO = 8;
    private static final int OPCAO_POCAO_ESPECIAL = 9;

    private final Jogador jogador;
    private final Supplier<Inimigo> fabrica;
    private final Scanner sc;
    private Historico historico = new Historico();

    public Batalha(Jogador jogador, Supplier<Inimigo> fabrica, Scanner sc) {
        this.jogador = jogador;
        this.fabrica = fabrica;
        this.sc = sc;
    }

    public void executar() {
        int pocoes = jogador.getPocoes();
        int pocoesEspeciais = jogador.getPocoesEspeciais();
        int escudo = jogador.getEscudo();
        boolean amuleto = jogador.temAmuleto();
        int tentativa = 1;

        while (true) {
            System.out.println("\n========== BATALHA — TENTATIVA " + tentativa + " ==========");
            jogador.restaurarItens(pocoes, pocoesEspeciais, escudo, amuleto);
            jogador.restauraVida();
            Inimigo inimigo = fabrica.get();
            // Ajusta a vida do inimigo conforme a dificuldade.
            inimigo.aumentarVidaMaxima((int) Math.round(
                    inimigo.getVidaMaxima() * (Dificuldade.atual.getMultVida() - 1)));
            historico = new Historico();
            inimigo.fraseApresentacao();
            inimigo.mostraAfinidade();

            boolean venceu = lutar(inimigo);
            historico.encerrar(jogador.getNome() + " x " + inimigo.getNomeCurto() + " | "
                    + Dificuldade.atual.getNome() + " | tentativa " + tentativa, venceu);
            Ranking.registrar(jogador.getNome(), venceu);

            if (venceu) {
                jogador.limparEfeitos();
                inimigo.fraseMorte();
                return;
            }

            System.out.println("\nVocê foi derrotado, mas isso não é o fim!");
            System.out.println("Walter: Um aprendiz pode tentar novamente.");
            System.out.println("Você retorna ao início da batalha, com os itens que tinha antes dela.");
            tentativa++;
        }
    }

    public boolean lutar(Inimigo inimigo) {
        while (jogador.estaVivo() && inimigo.estaVivo()) {
            jogador.mostraVida();
            inimigo.mostraVida();
            jogador.mostraEfeitos();

            if (turnoDoJogador(inimigo)) {
                turnoDoInimigo(inimigo);
            }
        }
        return jogador.estaVivo();
    }

    private boolean turnoDoJogador(Inimigo inimigo) {
        System.out.println("\nEscolha sua estratégia:");
        for (int i = 0; i < ROTULOS.length; i++) {
            System.out.println((i + 1) + ") " + ROTULOS[i]);
        }
        System.out.println(OPCAO_STATUS + ") Ver status");
        System.out.println(OPCAO_POCAO + ") Usar poção de cura (+" + jogador.getCuraPocao() + " vida) — "
                + jogador.getPocoes() + " disponível(is)");
        if (jogador.getPocoesEspeciais() > 0) {
            System.out.println(OPCAO_POCAO_ESPECIAL + ") Usar Poção da Floresta Renascida (+"
                    + jogador.getCuraPocaoEspecial() + " vida) — restante: " + jogador.getPocoesEspeciais());
        }
        int escolha = lerOpcao(1, jogador.getPocoesEspeciais() > 0 ? OPCAO_POCAO_ESPECIAL : OPCAO_POCAO);

        if (escolha == OPCAO_STATUS) {
            jogador.mostraStatus();
            return false;
        }
        if (escolha == OPCAO_POCAO) {
            if (jogador.getPocoes() <= 0) {
                System.out.println("Você não tem poções.");
                return false;
            }
            int antes = jogador.getVida();
            jogador.usarPocao();
            historico.pocao(jogador.getVida() - antes, jogador);
            return true;
        }

        if (escolha == OPCAO_POCAO_ESPECIAL) {
            int antes = jogador.getVida();
            jogador.usarPocaoEspecial();
            historico.pocao(jogador.getVida() - antes, jogador);
            return true;
        }

        String elemento = ELEMENTOS[escolha - 1];
        if (!jogador.magiaDesbloqueada(elemento)) {
            System.out.println("Essa magia ainda está bloqueada.");
            return false;
        }
        int antes = inimigo.getVida();
        boolean acertou = jogador.lancarMagia(elemento, inimigo, sc);
        historico.magia(Elemento.deChave(elemento), acertou, antes - inimigo.getVida(), inimigo);
        return true;
    }

    private void turnoDoInimigo(Inimigo inimigo) {
        if (!inimigo.estaVivo()) {
            return;
        }
        System.out.println("\n" + inimigo.getNomeCurto() + " prepara seu ataque...");
        int antes = jogador.getVida();
        inimigo.fazAtaque(jogador);
        if (jogador.estaVivo()) {
            jogador.finalizarTurno();
        }
        historico.inimigo(inimigo.getNomeCurto(), antes - jogador.getVida(), jogador);
        if (inimigo.estaVivo()) {
            inimigo.finalizarTurno();
        }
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
