import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

public class TesteSistemaElemental {
    private static int total = 0;
    private static int falhas = 0;

    public static void main(String[] args) {
        testeTabelaDeRelacoes();
        testeAfinidadesDosInimigos();
        testeTodasAsMagiasContraTodosOsInimigos();
        testeComandoErrado();
        testeAtaqueDoInimigo();
        testeItensDefensivosContinuamFuncionando();

        System.out.println("\n==============================");
        System.out.println("Testes: " + total + " | Falhas: " + falhas);
        System.out.println(falhas == 0 ? "TODOS OS TESTES PASSARAM" : "HÁ FALHAS");
        if (falhas > 0) System.exit(1);
    }

    private static void verifica(String descricao, boolean ok) {
        total++;
        if (!ok) falhas++;
        System.out.println((ok ? "[OK]    " : "[FALHA] ") + descricao);
    }

    private static String comando(Elemento e) {
        switch (e) {
            case AGUA: return ">>";
            case FOGO: return "^^";
            case TERRA: return "<<";
            case VENTO: return ">>";
            case GELO: return "vv";
            default: return "**";
        }
    }

    private static Jogador jogadorComTudoDesbloqueado() {
        Jogador j = new Jogador("Teste");
        j.desbloquear("fogo");
        j.desbloquear("terra");
        j.desbloquear("vento");
        j.desbloquear("gelo");
        j.desbloquear("raio");
        return j;
    }

    private static int poderBase(Elemento e) {
        switch (e) {
            case AGUA: return 10;
            case FOGO: return 18;
            case TERRA: return 24;
            case VENTO: return 30;
            case GELO: return 27;
            default: return 34;
        }
    }

    private static String capturar(Runnable acao) {
        PrintStream original = System.out;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buf, true, "UTF-8"));
            acao.run();
        } catch (java.io.UnsupportedEncodingException ex) {
            throw new RuntimeException(ex);
        } finally {
            System.setOut(original);
        }
        try { return buf.toString("UTF-8"); } catch (Exception ex) { return ""; }
    }

    private static void testeTabelaDeRelacoes() {
        System.out.println("\n--- Tabela de vantagens ---");
        Elemento[][] pares = {
            {Elemento.AGUA, Elemento.FOGO}, {Elemento.FOGO, Elemento.GELO},
            {Elemento.GELO, Elemento.VENTO}, {Elemento.VENTO, Elemento.TERRA},
            {Elemento.TERRA, Elemento.RAIO}, {Elemento.RAIO, Elemento.AGUA}};
        for (Elemento[] p : pares) {
            verifica(p[0] + " tem vantagem contra " + p[1],
                    RelacaoElemental.avaliar(p[0], p[1]) == ResultadoElemental.VANTAGEM);
        }
        for (Elemento e : Elemento.values()) {
            verifica(e + " vs " + e + " = resistência",
                    RelacaoElemental.avaliar(e, e) == ResultadoElemental.RESISTENCIA);
        }
        verifica("Multiplicadores 1.5 / 0.5 / 1.0",
                ResultadoElemental.VANTAGEM.getMultiplicador() == 1.5
                && ResultadoElemental.RESISTENCIA.getMultiplicador() == 0.5
                && ResultadoElemental.NORMAL.getMultiplicador() == 1.0);
        int vantagens = 0, resistencias = 0, normais = 0;
        for (Elemento a : Elemento.values()) {
            for (Elemento d : Elemento.values()) {
                ResultadoElemental r = RelacaoElemental.avaliar(a, d);
                if (r == ResultadoElemental.VANTAGEM) vantagens++;
                else if (r == ResultadoElemental.RESISTENCIA) resistencias++;
                else normais++;
            }
        }
        verifica("Matriz 6x6: 6 vantagens, 6 resistências, 24 normais (obtido "
                + vantagens + "/" + resistencias + "/" + normais + ")",
                vantagens == 6 && resistencias == 6 && normais == 24);
    }

    private static void testeAfinidadesDosInimigos() {
        System.out.println("\n--- Afinidades dos inimigos ---");
        Inimigo[] inimigos = {new Boots(), new Demonion(), new Malignus(),
                new LoboCorrompido(), new SentinelaArcana()};
        Elemento[] elementos = {Elemento.TERRA, Elemento.FOGO, Elemento.RAIO, Elemento.VENTO, Elemento.GELO};
        Elemento[] fraquezas = {Elemento.VENTO, Elemento.AGUA, Elemento.TERRA, Elemento.GELO, Elemento.FOGO};
        for (int i = 0; i < inimigos.length; i++) {
            verifica(inimigos[i].getNome() + ": elemento " + elementos[i] + ", fraqueza " + fraquezas[i],
                    inimigos[i].getElemento() == elementos[i] && inimigos[i].getFraqueza() == fraquezas[i]);
        }
        String saida = capturar(() -> new Boots().mostraAfinidade());
        verifica("mostraAfinidade() exibe \"Afinidade: Terra | Fraqueza: Vento\"",
                saida.contains("Afinidade: Terra | Fraqueza: Vento"));
    }

    private static void testeTodasAsMagiasContraTodosOsInimigos() {
        System.out.println("\n--- 6 magias x 5 inimigos (fluxo real: Jogador.lancarMagia) ---");
        for (int i = 0; i < 5; i++) {
            for (Elemento magia : Elemento.values()) {
                final Inimigo alvo = novoInimigo(i);
                final Jogador j = jogadorComTudoDesbloqueado();
                final Scanner sc = new Scanner(comando(magia) + "\n");
                final int vidaAntes = alvo.getVida();

                String saida = capturar(() -> j.lancarMagia(magia.getChave(), alvo, sc));

                ResultadoElemental esperado = RelacaoElemental.avaliar(magia, alvo.getElemento());
                int danoEsperado = (int) Math.round(poderBase(magia) * esperado.getMultiplicador());
                int danoReal = vidaAntes - alvo.getVida();
                String msgEsperada = esperado == ResultadoElemental.VANTAGEM
                        ? "Ataque superefetivo! O inimigo é vulnerável a " + magia.getNome() + "!"
                        : esperado == ResultadoElemental.RESISTENCIA
                        ? "O inimigo resistiu ao ataque de " + magia.getNome() + "!"
                        : "O ataque causou dano normal.";

                verifica(magia + " -> " + alvo.getElemento() + " [" + esperado + "] dano " + danoReal
                        + " (esperado " + danoEsperado + ") e mensagem correta",
                        danoReal == danoEsperado && saida.contains(msgEsperada)
                        && saida.contains("FEITIÇO CONJURADO"));
            }
        }
    }

    private static Inimigo novoInimigo(int i) {
        switch (i) {
            case 0: return new Boots();
            case 1: return new Demonion();
            case 2: return new Malignus();
            case 3: return new LoboCorrompido();
            default: return new SentinelaArcana();
        }
    }

    private static void testeComandoErrado() {
        System.out.println("\n--- Comando errado (dano reduzido + multiplicador elemental) ---");
        Inimigo sentinela = new SentinelaArcana();
        Jogador j = jogadorComTudoDesbloqueado();
        int antes = sentinela.getVida();
        capturar(() -> j.lancarMagia("fogo", sentinela, new Scanner("xx\n")));
        verifica("Fogo errado vs Sentinela (vantagem): 6 x 1,5 = 9 (obtido " + (antes - sentinela.getVida()) + ")",
                antes - sentinela.getVida() == 9);

        Inimigo demonion = new Demonion();
        antes = demonion.getVida();
        Jogador j2 = jogadorComTudoDesbloqueado();
        capturar(() -> j2.lancarMagia("agua", demonion, new Scanner("xx\n")));
        verifica("Água errada vs Demonion (vantagem): 5 x 1,5 = 7,5 -> 8 (obtido " + (antes - demonion.getVida()) + ")",
                antes - demonion.getVida() == 8);

        Inimigo boots = new Boots();
        antes = boots.getVida();
        Jogador j3 = jogadorComTudoDesbloqueado();
        capturar(() -> j3.lancarMagia("terra", boots, new Scanner("xx\n")));
        verifica("Terra errada vs Boots (resistência): 8 x 0,5 = 4 (obtido " + (antes - boots.getVida()) + ")",
                antes - boots.getVida() == 4);

        verifica("Dano mínimo de 1 quando o dano base é positivo",
                RelacaoElemental.calcularDano(1, ResultadoElemental.RESISTENCIA) == 1);
    }

    private static void testeAtaqueDoInimigo() {
        System.out.println("\n--- Ataques dos inimigos ---");
        Boots boots = new Boots();
        Jogador j = new Jogador("Teste");
        int antes = j.getVida();
        String saida = capturar(() -> boots.fazAtaque(j));
        verifica("Boots (Terra) ataca o jogador (sem elemento único): dano normal 35 (obtido "
                + (antes - j.getVida()) + ")", antes - j.getVida() == 35);
        verifica("Ataque do inimigo informa o elemento", saida.contains("O ataque carrega o poder de Terra!"));

        Criatura alvoElemental = new Criatura("Guardião de Água", 100) {
            @Override public Elemento getElemento() { return Elemento.FOGO; }
            @Override public void fazAtaque(Criatura c) { }
            @Override public void fraseApresentacao() { }
            @Override public void fraseMorte() { }
        };
        Inimigo agressor = new Inimigo("Teste", 10, 20, Elemento.AGUA) {
            @Override public void fraseApresentacao() { }
            @Override public void fraseMorte() { }
            @Override protected void ataqueBasico(Criatura alvo) {
                atacar(alvo, "Jato", "Um jato de água!", getAtaque(), getElemento());
            }
            @Override protected void habilidadeEspecial1(Criatura alvo) { }
            @Override protected void habilidadeEspecial2(Criatura alvo) { }
        };
        agressor.fazAtaque(alvoElemental);
        verifica("Inimigo de Água ataca alvo de Fogo: 20 x 1,5 = 30 (obtido " + (100 - alvoElemental.getVida()) + ")",
                100 - alvoElemental.getVida() == 30);
    }

    private static void testeItensDefensivosContinuamFuncionando() {
        System.out.println("\n--- Regressão: escudo e amuleto ---");
        Jogador j = new Jogador("Teste");
        j.adicionarEscudo();
        Boots boots = new Boots();
        boots.setAleatorio(new java.util.Random() {
            @Override public int nextInt(int limite) { return 99; }
        });
        int antes = j.getVida();
        capturar(() -> boots.fazAtaque(j));
        verifica("Escudo reduz 20 do ataque de 35 do inimigo (obtido " + (antes - j.getVida()) + ")",
                antes - j.getVida() == 15 && j.getEscudo() == 0);
        j.adicionarAmuleto();
        antes = j.getVida();
        capturar(() -> boots.fazAtaque(j));
        verifica("Amuleto reduz 30 do ataque de 35 (obtido " + (antes - j.getVida()) + ")",
                antes - j.getVida() == 5 && !j.temAmuleto());
    }
}
