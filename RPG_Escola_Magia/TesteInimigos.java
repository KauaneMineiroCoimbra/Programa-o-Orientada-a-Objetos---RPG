import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Random;
import java.util.Scanner;

public class TesteInimigos {
    private static int total = 0;
    private static int falhas = 0;

    private static class Manequim extends Criatura {
        private final Elemento elemento;

        Manequim(Elemento elemento) {
            super("Manequim", 100000);
            this.elemento = elemento;
        }

        @Override public Elemento getElemento() { return elemento; }
        @Override public void fazAtaque(Criatura alvo) { }
        @Override public void fraseApresentacao() { }
        @Override public void fraseMorte() { }

        int danoRecebido() { return 100000 - getVida(); }
    }

    public static void main(String[] args) {
        testeElementosEVidas();
        testeDanoDeCadaAtaque();
        testeEfeitoAbaloDeBoots();
        testeQueimaduraDeDemonion();
        testeDrenagemDeMalignus();
        testeUivoDoLobo();
        testePrisaoDaSentinela();
        testeRegrasDosEfeitos();
        testeAlternanciaDeAtaques();
        testeIntegracaoComSistemaElemental();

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

    private static Random sempre(final int valor) {
        return new Random() {
            @Override public int nextInt(int limite) { return valor; }
        };
    }

    private static String capturar(Runnable acao) {
        PrintStream original = System.out;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buf, true, "UTF-8"));
            acao.run();
            return buf.toString("UTF-8");
        } catch (java.io.UnsupportedEncodingException ex) {
            throw new RuntimeException(ex);
        } finally {
            System.setOut(original);
        }
    }

    private static Jogador jogadorCompleto() {
        Jogador j = new Jogador("Teste");
        j.desbloquear("fogo");
        j.desbloquear("terra");
        j.desbloquear("vento");
        j.desbloquear("gelo");
        j.desbloquear("raio");
        return j;
    }

    private static int danoDeTerra(Jogador j, Inimigo alvo) {
        int antes = alvo.getVida();
        capturar(() -> j.lancarMagia("terra", alvo, new Scanner("<<\n")));
        return antes - alvo.getVida();
    }

    private static boolean usou(String saida, String ataque) {
        return saida.contains("usa " + ataque.toUpperCase() + "!");
    }

    private static void testeElementosEVidas() {
        System.out.println("\n--- Inimigos: elementos, vidas e ataques ---");
        Inimigo[] inimigos = {new Boots(), new Demonion(), new Malignus(), new LoboCorrompido(), new SentinelaArcana()};
        String[] nomes = {"Boots", "Demonion", "Malignus", "Lobo Corrompido", "Sentinela Arcana"};
        Elemento[] elementos = {Elemento.TERRA, Elemento.FOGO, Elemento.RAIO, Elemento.VENTO, Elemento.GELO};
        int[] vidas = {360, 500, 1000, 180, 350};
        int[] basicos = {35, 45, 45, 25, 40};
        for (int i = 0; i < inimigos.length; i++) {
            Inimigo e = inimigos[i];
            verifica(nomes[i] + ": elemento " + elementos[i] + ", vida " + vidas[i] + ", ataque básico " + basicos[i],
                    e.getNome().startsWith(nomes[i]) && e.getElemento() == elementos[i]
                    && e.getVida() == vidas[i] && e.getVidaMaxima() == vidas[i] && e.getAtaque() == basicos[i]);
        }
    }

    private static void testeDanoDeCadaAtaque() {
        System.out.println("\n--- Dano de cada ataque (3 por inimigo) ---");
        Object[][] casos = {
            {new Boots(), new String[]{"Pancada Mecânica", "Chuva de Ferramentas", "Terremoto Artificial"}, new int[]{35, 50, 40}},
            {new Demonion(), new String[]{"Garra Flamejante", "Explosão Infernal", "Maldição das Chamas"}, new int[]{45, 70, 35}},
            {new Malignus(), new String[]{"Descarga Elétrica", "Tempestade Arcana", "Drenagem Vital"}, new int[]{45, 75, 40}},
            {new LoboCorrompido(), new String[]{"Mordida", "Investida", "Uivo Corrompido"}, new int[]{25, 40, 0}},
            {new SentinelaArcana(), new String[]{"Lança de Gelo", "Prisão Congelante", "Avalanche"}, new int[]{40, 30, 65}},
        };
        for (Object[] caso : casos) {
            final Inimigo e = (Inimigo) caso[0];
            String[] nomes = (String[]) caso[1];
            int[] danos = (int[]) caso[2];
            e.setAleatorio(sempre(0));
            for (int k = 0; k < 3; k++) {
                final Jogador j = new Jogador("Teste");
                final int tipo = k;
                String saida = capturar(() -> {
                    if (tipo == 0) e.ataqueBasico(j);
                    else if (tipo == 1) e.habilidadeEspecial1(j);
                    else e.habilidadeEspecial2(j);
                });
                int dano = j.getVidaMaxima() - j.getVida();
                verifica(e.getNomeCurto() + " - " + nomes[k] + ": dano " + dano + " (esperado " + danos[k] + ") e mensagem do ataque",
                        dano == danos[k] && usou(saida, nomes[k]));
            }
        }
    }

    private static void testeEfeitoAbaloDeBoots() {
        System.out.println("\n--- Boots: Terremoto Artificial (efeito com chance) ---");
        Boots boots = new Boots();
        Jogador j = jogadorCompleto();
        boots.setAleatorio(sempre(0));
        String saida = capturar(() -> boots.habilidadeEspecial2(j));
        verifica("Com sorte baixa o Abalo Sísmico é aplicado e informado",
                j.temEfeito("Abalo Sísmico") && saida.contains("Efeito aplicado em Teste: Abalo Sísmico"));

        Demonion alvo = new Demonion();
        verifica("Próximo ataque do jogador reduzido em 30%: Terra 24 -> 17 (obtido " + danoDeTerra(j, alvo) + ")",
                alvo.getVida() == 500 - 17);
        verifica("O efeito dura exatamente 1 ataque", !j.temEfeito("Abalo Sísmico"));
        int segundo = danoDeTerra(j, alvo);
        verifica("O ataque seguinte volta ao normal: 24 (obtido " + segundo + ")", segundo == 24);

        Jogador j2 = jogadorCompleto();
        boots.setAleatorio(sempre(99));
        String saida2 = capturar(() -> boots.habilidadeEspecial2(j2));
        verifica("Sem sorte o efeito não é aplicado, mas o dano (40) é causado",
                !j2.temEfeito("Abalo Sísmico") && j2.getVidaMaxima() - j2.getVida() == 40
                && saida2.contains("mantém o equilíbrio"));
    }

    private static void testeQueimaduraDeDemonion() {
        System.out.println("\n--- Demonion: Maldição das Chamas (queimadura por 2 turnos) ---");
        Demonion d = new Demonion();
        Jogador j = new Jogador("Teste");
        String saida = capturar(() -> d.habilidadeEspecial2(j));
        verifica("Dano inicial 35 e queimadura aplicada (vida " + j.getVida() + ")",
                j.getVida() == 85 && j.temEfeito("Queimadura") && saida.contains("Efeito aplicado em Teste: Queimadura"));
        String t1 = capturar(j::finalizarTurno);
        verifica("Turno 1: 10 de dano de queimadura (vida " + j.getVida() + ")",
                j.getVida() == 75 && j.temEfeito("Queimadura") && t1.contains("sofreu 10 de dano de Queimadura"));
        String t2 = capturar(j::finalizarTurno);
        verifica("Turno 2: mais 10 de dano e o efeito termina (vida " + j.getVida() + ")",
                j.getVida() == 65 && !j.temEfeito("Queimadura") && t2.contains("Queimadura em Teste terminou"));
        capturar(j::finalizarTurno);
        verifica("Turno 3: nenhum dano extra (duração total = 2 turnos)", j.getVida() == 65);

        Jogador protegido = new Jogador("Protegido");
        protegido.adicionarEscudo();
        protegido.adicionarAmuleto();
        protegido.aplicarEfeito(new Queimadura(10, 2));
        capturar(protegido::finalizarTurno);
        verifica("Queimadura ignora escudo e amuleto (vida " + protegido.getVida() + ", escudo " + protegido.getEscudo() + ")",
                protegido.getVida() == 110 && protegido.getEscudo() == 1 && protegido.temAmuleto());

        Jogador fraco = new Jogador("Fraco");
        capturar(() -> {
            fraco.tomaDano(115);
            fraco.aplicarEfeito(new Queimadura(10, 2));
        });
        capturar(fraco::finalizarTurno);
        verifica("Queimadura pode derrotar o jogador sem vida negativa", !fraco.estaVivo() && fraco.getVida() == 0);

        Jogador queimado = new Jogador("Queimado");
        queimado.aplicarEfeito(new Queimadura(10, 2));
        String ativos = capturar(queimado::mostraEfeitos);
        verifica("mostraEfeitos lista a queimadura com turnos restantes",
                ativos.contains("Queimadura") && ativos.contains("2 turnos restantes"));
    }

    private static void testeDrenagemDeMalignus() {
        System.out.println("\n--- Malignus: Drenagem Vital (recupera 75% do dano causado) ---");
        Malignus m = new Malignus();
        capturar(() -> m.tomaDano(100));
        Jogador j = new Jogador("Teste");
        String saida = capturar(() -> m.habilidadeEspecial2(j));
        verifica("Dano 40 no jogador e Malignus recupera 30 = 75% do dano (vida " + m.getVida() + ")",
                j.getVida() == 80 && m.getVida() == 930 && saida.contains("Malignus recupera 30 pontos de vida"));

        Malignus quaseCheio = new Malignus();
        capturar(() -> quaseCheio.tomaDano(10));
        Jogador j2 = new Jogador("Teste");
        String saida2 = capturar(() -> quaseCheio.habilidadeEspecial2(j2));
        verifica("A cura respeita a vida máxima (recupera apenas 10; vida " + quaseCheio.getVida() + ")",
                quaseCheio.getVida() == 1000 && saida2.contains("recupera 10 pontos"));
    }

    private static void testeUivoDoLobo() {
        System.out.println("\n--- Lobo Corrompido: Uivo Corrompido (ataque reduzido por 2 ataques) ---");
        LoboCorrompido lobo = new LoboCorrompido();
        Jogador j = jogadorCompleto();
        String saida = capturar(() -> lobo.habilidadeEspecial2(j));
        verifica("Uivo não causa dano e aplica o efeito",
                j.getVida() == 120 && j.temEfeito("Uivo Corrompido") && saida.contains("Efeito aplicado em Teste: Uivo Corrompido"));
        Demonion alvo = new Demonion();
        int a1 = danoDeTerra(j, alvo);
        boolean aindaAtivo = j.temEfeito("Uivo Corrompido");
        int a2 = danoDeTerra(j, alvo);
        boolean terminou = !j.temEfeito("Uivo Corrompido");
        int a3 = danoDeTerra(j, alvo);
        verifica("Ataques 1 e 2 reduzidos (24 -> 17), o efeito continua após o 1º (obtido " + a1 + " e " + a2 + ")",
                a1 == 17 && a2 == 17 && aindaAtivo);
        verifica("Efeito termina após o 2º ataque e o 3º é normal (obtido " + a3 + ")", terminou && a3 == 24);
    }

    private static void testePrisaoDaSentinela() {
        System.out.println("\n--- Sentinela Arcana: Prisão Congelante (reduz o próximo ataque) ---");
        SentinelaArcana s = new SentinelaArcana();
        Jogador j = jogadorCompleto();
        String saida = capturar(() -> s.habilidadeEspecial1(j));
        verifica("Dano 30 e efeito aplicado (vida " + j.getVida() + ")",
                j.getVida() == 90 && j.temEfeito("Prisão Congelante") && saida.contains("Efeito aplicado em Teste: Prisão Congelante"));
        Demonion alvo = new Demonion();
        int a1 = danoDeTerra(j, alvo);
        int a2 = danoDeTerra(j, alvo);
        verifica("Próximo ataque reduzido em 40%: 24 -> 14 e depois normal (obtido " + a1 + " e " + a2 + ")",
                a1 == 14 && a2 == 24 && !j.temEfeito("Prisão Congelante"));
    }

    private static void testeRegrasDosEfeitos() {
        System.out.println("\n--- Regras gerais dos efeitos ---");
        Jogador j = jogadorCompleto();
        capturar(() -> {
            j.aplicarEfeito(new Enfraquecimento("Uivo Corrompido", 30, 2));
            j.aplicarEfeito(new Enfraquecimento("Uivo Corrompido", 30, 2));
        });
        Demonion alvo = new Demonion();
        int dano = danoDeTerra(j, alvo);
        verifica("Reaplicar o mesmo efeito renova a duração, sem acumular (24 -> 17; obtido " + dano + ")", dano == 17);

        Jogador j2 = jogadorCompleto();
        capturar(() -> j2.aplicarEfeito(new Enfraquecimento("Prisão Congelante", 40, 1)));
        capturar(j2::usarPocao);
        verifica("Usar poção não consome o efeito de redução de ataque", j2.temEfeito("Prisão Congelante"));

        Jogador j3 = jogadorCompleto();
        capturar(() -> {
            j3.aplicarEfeito(new Queimadura(10, 2));
            j3.aplicarEfeito(new Enfraquecimento("Uivo Corrompido", 30, 2));
        });
        j3.restauraVida();
        verifica("restauraVida remove todos os efeitos (retomada da batalha)",
                !j3.temEfeito("Queimadura") && !j3.temEfeito("Uivo Corrompido"));

        Jogador j4 = jogadorCompleto();
        capturar(() -> {
            j4.aplicarEfeito(new Enfraquecimento("Abalo Sísmico", 30, 1));
            j4.aplicarEfeito(new Enfraquecimento("Uivo Corrompido", 30, 2));
        });
        Demonion alvo2 = new Demonion();
        int combinado = danoDeTerra(j4, alvo2);
        verifica("Efeitos de origens diferentes se combinam (24 x 0,7 x 0,7 ≈ 12; obtido " + combinado + ")", combinado == 12);
    }

    private static String[] sequencia(Inimigo e, Criatura alvo, String[] ataques, int turnos) {
        String[] usados = new String[turnos];
        for (int t = 0; t < turnos; t++) {
            String saida = capturar(() -> e.fazAtaque(alvo));
            usados[t] = "?";
            for (String a : ataques) {
                if (usou(saida, a)) usados[t] = a;
            }
        }
        return usados;
    }

    private static void confere(String titulo, String[] obtido, String[] esperado) {
        verifica(titulo + ": " + String.join(" | ", obtido), java.util.Arrays.equals(obtido, esperado));
    }

    private static void testeAlternanciaDeAtaques() {
        System.out.println("\n--- Lógica de alternância (turnos 1 a 6, sorteio sempre favorável) ---");
        String[] boots = {"Pancada Mecânica", "Chuva de Ferramentas", "Terremoto Artificial"};
        String[] demonion = {"Garra Flamejante", "Explosão Infernal", "Maldição das Chamas"};
        String[] malignus = {"Descarga Elétrica", "Tempestade Arcana", "Drenagem Vital"};
        String[] lobo = {"Mordida", "Investida", "Uivo Corrompido"};
        String[] sentinela = {"Lança de Gelo", "Prisão Congelante", "Avalanche"};

        Boots b = new Boots();
        b.setAleatorio(sempre(0));
        confere("Boots", sequencia(b, new Manequim(null), boots, 6),
                new String[]{boots[0], boots[1], boots[2], boots[1], boots[0], boots[2]});

        Demonion d = new Demonion();
        d.setAleatorio(sempre(0));
        confere("Demonion (não repete Maldição enquanto o alvo queima)", sequencia(d, new Manequim(null), demonion, 6),
                new String[]{demonion[0], demonion[1], demonion[2], demonion[1], demonion[0], demonion[1]});

        Malignus m = new Malignus();
        m.setAleatorio(sempre(0));
        capturar(() -> m.tomaDano(100));
        confere("Malignus ferido na fase 1 (ainda não usa Drenagem)", sequencia(m, new Manequim(null), malignus, 6),
                new String[]{malignus[0], malignus[1], malignus[0], malignus[1], malignus[0], malignus[1]});

        Malignus fase2 = new Malignus();
        fase2.setAleatorio(sempre(0));
        capturar(() -> fase2.tomaDano(500));
        capturar(() -> fase2.tomaDano(1));
        confere("Malignus na fase 2 (usa Drenagem para se curar)", sequencia(fase2, new Manequim(null), malignus, 6),
                new String[]{malignus[0], malignus[1], malignus[2], malignus[1], malignus[0], malignus[2]});

        Malignus saudavel = new Malignus();
        saudavel.setAleatorio(sempre(0));
        confere("Malignus com vida cheia (não gasta Drenagem)", sequencia(saudavel, new Manequim(null), malignus, 6),
                new String[]{malignus[0], malignus[1], malignus[0], malignus[1], malignus[0], malignus[1]});

        LoboCorrompido l = new LoboCorrompido();
        l.setAleatorio(sempre(0));
        confere("Lobo Corrompido (não repete Uivo enquanto ativo)", sequencia(l, new Manequim(null), lobo, 6),
                new String[]{lobo[0], lobo[1], lobo[2], lobo[1], lobo[0], lobo[1]});

        SentinelaArcana s = new SentinelaArcana();
        s.setAleatorio(sempre(0));
        confere("Sentinela Arcana (não repete Prisão enquanto ativa)", sequencia(s, new Manequim(null), sentinela, 6),
                new String[]{sentinela[0], sentinela[1], sentinela[2], sentinela[0], sentinela[0], sentinela[2]});

        Inimigo[] todos = {new Boots(), new Demonion(), new Malignus(), new LoboCorrompido(), new SentinelaArcana()};
        String[][] basicos = {boots, demonion, malignus, lobo, sentinela};
        for (int i = 0; i < todos.length; i++) {
            todos[i].setAleatorio(sempre(99));
            String[] usados = sequencia(todos[i], new Manequim(null), basicos[i], 6);
            boolean soBasico = true;
            for (String u : usados) soBasico = soBasico && u.equals(basicos[i][0]);
            verifica(todos[i].getNomeCurto() + ": sorteio desfavorável usa só o ataque básico nos 6 turnos", soBasico);
        }

        Boots aleatorio = new Boots();
        Manequim alvo = new Manequim(null);
        String primeiro = capturar(() -> aleatorio.fazAtaque(alvo));
        verifica("Turno 1 é sempre ataque básico, independentemente do sorteio", usou(primeiro, boots[0]));

        int especiais = 0;
        for (int rodada = 0; rodada < 200; rodada++) {
            Demonion dem = new Demonion();
            Manequim m2 = new Manequim(null);
            capturar(() -> dem.fazAtaque(m2));
            String saida = capturar(() -> dem.fazAtaque(m2));
            if (usou(saida, demonion[1])) especiais++;
        }
        verifica("Sorteio real: Explosão Infernal no turno 2 ocorre em ~40% (obtido " + especiais + "/200)",
                especiais > 50 && especiais < 110);
    }

    private static void testeIntegracaoComSistemaElemental() {
        System.out.println("\n--- Ataques dos inimigos x sistema elemental ---");
        Boots boots = new Boots();
        Manequim alvoVento = new Manequim(Elemento.VENTO);
        capturar(() -> boots.ataqueBasico(alvoVento));
        verifica("Terra vs alvo de Vento: dano normal 35 (obtido " + alvoVento.danoRecebido() + ")", alvoVento.danoRecebido() == 35);

        SentinelaArcana s = new SentinelaArcana();
        Manequim vento = new Manequim(Elemento.VENTO);
        String saida = capturar(() -> s.ataqueBasico(vento));
        verifica("Gelo vs alvo de Vento: vantagem 40 x 1,5 = 60 (obtido " + vento.danoRecebido() + ")",
                vento.danoRecebido() == 60 && saida.contains("Ataque superefetivo"));

        Manequim gelo = new Manequim(Elemento.GELO);
        capturar(() -> s.habilidadeEspecial2(gelo));
        verifica("Gelo vs alvo de Gelo: resistência 65 x 0,5 = 33 (obtido " + gelo.danoRecebido() + ")", gelo.danoRecebido() == 33);

        LoboCorrompido lobo = new LoboCorrompido();
        Manequim alvoVento2 = new Manequim(Elemento.VENTO);
        capturar(() -> lobo.ataqueBasico(alvoVento2));
        Manequim alvoVento3 = new Manequim(Elemento.VENTO);
        String fisico = capturar(() -> lobo.habilidadeEspecial1(alvoVento3));
        verifica("Mordida (Vento) é resistida por alvo de Vento: 25 x 0,5 = 13 (obtido " + alvoVento2.danoRecebido() + ")",
                alvoVento2.danoRecebido() == 13);
        verifica("Investida é física: ignora elementos, dano 40 (obtido " + alvoVento3.danoRecebido() + ")",
                alvoVento3.danoRecebido() == 40 && fisico.contains("ataque físico"));

        Demonion d = new Demonion();
        Manequim agua = new Manequim(Elemento.AGUA);
        capturar(() -> d.habilidadeEspecial1(agua));
        verifica("Fogo vs alvo de Água: dano normal 70 (obtido " + agua.danoRecebido() + ")", agua.danoRecebido() == 70);
        Manequim gelo2 = new Manequim(Elemento.GELO);
        capturar(() -> d.habilidadeEspecial1(gelo2));
        verifica("Fogo vs alvo de Gelo: vantagem 70 x 1,5 = 105 (obtido " + gelo2.danoRecebido() + ")", gelo2.danoRecebido() == 105);
    }
}
