import java.io.PrintStream;
import java.util.Random;
import java.util.Scanner;
import java.util.function.Supplier;

public class TesteBatalhas {
    private static int total = 0;
    private static int falhas = 0;

    private static class Fantoche extends Inimigo {
        private final boolean queima;

        Fantoche(String nome, int vida, int ataque, boolean queima) {
            super(nome, vida, ataque, Elemento.GELO);
            this.queima = queima;
        }

        @Override public void fraseApresentacao() { }
        @Override public void fraseMorte() { System.out.println(getNome() + " caiu."); }
        @Override public void fazAtaque(Criatura alvo) { ataqueBasico(alvo); }
        @Override protected void ataqueBasico(Criatura alvo) {
            atacar(alvo, "Golpe", "O fantoche golpeia!", getAtaque(), null);
            if (queima && alvo.estaVivo()) alvo.aplicarEfeito(new Queimadura(10, 2));
        }
        @Override protected void habilidadeEspecial1(Criatura alvo) { }
        @Override protected void habilidadeEspecial2(Criatura alvo) { }
    }

    public static void main(String[] args) {
        testeBootsContinuaFuncionando();
        testeFuriaDeDemonion();
        testeDanoEmFuria();
        testeDemonionDerrotado();
        testeSegundaFaseDeMalignus();
        testeDrenagemVital();
        testeAtaquesEspeciais();
        testeMalignusDerrotado();
        testeElementosNaBatalha();
        testeEstruturaDaBatalha();
        testeVitoriaEDerrota();
        testeEquilibrio();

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
        StringBuilder sb = new StringBuilder();
        try {
            System.setOut(PilotoAutomatico.capturar(sb, null));
            acao.run();
            return sb.toString();
        } finally {
            System.setOut(original);
        }
    }

    private static String lutarComPiloto(Jogador j, Supplier<Inimigo> fabrica, String elementoFixo, boolean[] venceu, String... roteiro) {
        PrintStream original = System.out;
        StringBuilder sb = new StringBuilder();
        try {
            System.setOut(PilotoAutomatico.capturar(sb, null));
            Batalha batalha = new Batalha(j, fabrica, new Scanner(
                    new PilotoAutomatico(sb, j.getNome(), elementoFixo, roteiro.length == 0, roteiro)));
            Inimigo inimigo = fabrica.get();
            inimigo.mostraAfinidade();
            venceu[0] = batalha.lutar(inimigo);
            return sb.toString();
        } catch (PilotoAutomatico.FimDoRoteiro e) {
            venceu[0] = false;
            return sb.toString();
        } finally {
            System.setOut(original);
        }
    }

    private static Jogador jogadorParaBoots() {
        Jogador j = new Jogador("Teste");
        j.desbloquear("fogo");
        j.desbloquear("terra");
        j.desbloquear("vento");
        capturar(() -> {
            for (int i = 0; i < 9; i++) j.aumentarConhecimento(1);
            j.ganharVidaMaxima(60);
            j.garantirPocoes(2);
        });
        j.restauraVida();
        return j;
    }

    private static Jogador jogadorParaDemonion() {
        Jogador j = jogadorParaBoots();
        capturar(() -> {
            j.aumentarConhecimento(3);
            j.ganharVidaMaxima(30);
            j.evoluir("agua", 30, 10);
            j.garantirPocoes(5);
        });
        j.restauraVida();
        return j;
    }

    private static Jogador jogadorParaMalignus() {
        Jogador j = jogadorParaDemonion();
        capturar(() -> {
            j.aumentarConhecimento(3);
            j.ganharVidaMaxima(30);
            j.evoluir("terra", 46, 14);
            j.garantirPocoes(6);
        });
        j.restauraVida();
        return j;
    }

    private static int contar(String texto, String trecho) {
        int c = 0, i = 0;
        while ((i = texto.indexOf(trecho, i)) >= 0) { c++; i += trecho.length(); }
        return c;
    }

    private static int danoDe(Jogador j, String elemento, String comando, Inimigo alvo) {
        int antes = alvo.getVida();
        capturar(() -> j.lancarMagia(elemento, alvo, new Scanner(comando + "\n")));
        return antes - alvo.getVida();
    }

    private static void testeBootsContinuaFuncionando() {
        System.out.println("\n--- 1. Boots continua funcionando na estrutura reutilizável ---");
        int vitorias = 0;
        boolean[] v = new boolean[1];
        String ultima = "";
        for (int i = 0; i < 30; i++) {
            Jogador j = jogadorParaBoots();
            ultima = lutarComPiloto(j, Boots::new, null, v);
            if (v[0]) vitorias++;
        }
        verifica("Jogador com a preparação mínima vence Boots usando a fraqueza (" + vitorias + "/30)", vitorias >= 27);
        verifica("O ataque de Boots e a vantagem de Vento aparecem na batalha",
                ultima.contains("Boots usa") && ultima.contains("Ataque superefetivo"));
        Boots b = new Boots();
        verifica("Boots mantém Terra, 360 de vida e fraqueza a Vento",
                b.getElemento() == Elemento.TERRA && b.getVida() == 360 && b.getFraqueza() == Elemento.VENTO);
    }

    private static void testeFuriaDeDemonion() {
        System.out.println("\n--- 2 e 3. Demonion: Estado de Fúria ---");
        Demonion d = new Demonion();
        verifica("Demonion: Fogo, 500 de vida, fraqueza Água",
                d.getElemento() == Elemento.FOGO && d.getVida() == 500 && d.getFraqueza() == Elemento.AGUA);

        String s1 = capturar(() -> d.tomaDano(249));
        verifica("Com 251 de vida (acima de 50%) a fúria ainda não começou", !d.emFuria() && !s1.contains("FÚRIA"));
        String s2 = capturar(() -> d.tomaDano(1));
        verifica("Ao chegar a 250 (50%) a fúria é ativada e informada no terminal",
                d.emFuria() && s2.contains("ESTADO DE FÚRIA") && s2.contains("mais poderosos"));
        String s3 = capturar(() -> {
            d.tomaDano(50);
            d.tomaDano(50);
        });
        verifica("A fúria ocorre uma única vez por batalha (sem nova mensagem)", !s3.contains("ESTADO DE FÚRIA") && d.emFuria());

        Demonion golpeFatal = new Demonion();
        capturar(() -> golpeFatal.tomaDano(500));
        verifica("Golpe que derrota Demonion de uma vez não ativa a fúria", !golpeFatal.estaVivo() && !golpeFatal.emFuria());

        Demonion novo = new Demonion();
        verifica("Uma nova batalha começa sem fúria", !novo.emFuria());
    }

    private static void testeDanoEmFuria() {
        System.out.println("\n--- Demonion: efeitos numéricos da fúria ---");
        Demonion normal = new Demonion();
        Jogador alvo1 = new Jogador("Alvo");
        capturar(() -> normal.ataqueBasico(alvo1));
        int danoNormal = alvo1.getVidaMaxima() - alvo1.getVida();

        Demonion furioso = new Demonion();
        capturar(() -> furioso.tomaDano(250));
        Jogador alvo2 = new Jogador("Alvo");
        String saida = capturar(() -> furioso.ataqueBasico(alvo2));
        int danoFuria = alvo2.getVidaMaxima() - alvo2.getVida();
        verifica("Garra Flamejante: " + danoNormal + " normal -> " + danoFuria + " em fúria (esperado 45 -> 56)",
                danoNormal == 45 && danoFuria == 56 && saida.contains("usa GARRA FLAMEJANTE"));

        Jogador j = jogadorParaDemonion();
        Demonion fresco = new Demonion();
        int terraNormal = danoDe(j, "terra", "<<", fresco);
        Demonion ferido = new Demonion();
        capturar(() -> ferido.tomaDano(250));
        String saidaMagia = capturar(() -> j.lancarMagia("terra", ferido, new Scanner("<<\n")));
        int terraFuria = 250 - ferido.getVida();
        verifica("Terra neutra: " + terraNormal + " normal -> " + terraFuria + " em fúria (+30% de dano recebido)",
                terraNormal == 34 && terraFuria == 44 && saidaMagia.contains("vulnerável"));

        Demonion e1 = new Demonion();
        Demonion e2 = new Demonion();
        capturar(() -> e2.tomaDano(250));
        Jogador forte = jogadorParaDemonion();
        int agua1 = danoDe(forte, "agua", ">>", e1);
        int antes = e2.getVida();
        capturar(() -> forte.lancarMagia("agua", e2, new Scanner(">>\n")));
        int agua2 = antes - e2.getVida();
        verifica("Água (fraqueza): " + agua1 + " normal -> " + agua2 + " em fúria", agua1 == 60 && agua2 == 78);

        Demonion special = new Demonion();
        capturar(() -> special.tomaDano(250));
        special.setAleatorio(sempre(0));
        Jogador alvo3 = new Jogador("Alvo");
        capturar(() -> special.habilidadeEspecial1(alvo3));
        verifica("Explosão Infernal em fúria: 70 -> 88 (obtido " + (alvo3.getVidaMaxima() - alvo3.getVida()) + ")",
                alvo3.getVidaMaxima() - alvo3.getVida() == 88);
    }

    private static void testeDemonionDerrotado() {
        System.out.println("\n--- 2. Demonion pode ser enfrentado e derrotado ---");
        boolean[] v = new boolean[1];
        int vitorias = 0;
        int comFuria = 0;
        boolean unicaFuria = true;
        String amostra = "";
        for (int i = 0; i < 30; i++) {
            Jogador j = jogadorParaDemonion();
            String saida = lutarComPiloto(j, Demonion::new, null, v);
            if (v[0]) vitorias++;
            if (saida.contains("ESTADO DE FÚRIA")) comFuria++;
            if (contar(saida, "ESTADO DE FÚRIA") > 1) unicaFuria = false;
            amostra = saida;
        }
        verifica("Usando Água (fraqueza) o jogador vence Demonion (" + vitorias + "/30)", vitorias >= 27);
        verifica("A fúria foi ativada em todas as batalhas vencidas (" + comFuria + "/30) e nunca mais de uma vez", comFuria >= vitorias && unicaFuria);
        verifica("Os três ataques de Demonion aparecem em batalha",
                amostra.contains("GARRA FLAMEJANTE") && (amostra.contains("EXPLOSÃO INFERNAL") || amostra.contains("MALDIÇÃO DAS CHAMAS")));
    }

    private static void testeSegundaFaseDeMalignus() {
        System.out.println("\n--- 4 e 5. Malignus: duas fases ---");
        Malignus m = new Malignus();
        verifica("Malignus: Raio, 1000 de vida, fraqueza Terra, começa na fase 1",
                m.getElemento() == Elemento.RAIO && m.getVida() == 1000 && m.getFraqueza() == Elemento.TERRA && m.getFase() == 1);

        String s1 = capturar(() -> m.tomaDano(499));
        verifica("Com 501 de vida segue na fase 1 sem mensagem", m.getFase() == 1 && !s1.contains("SEGUNDA FASE"));
        String s2 = capturar(() -> m.tomaDano(1));
        verifica("Com 500 (50%) a segunda fase começa com mensagem narrativa",
                m.getFase() == 2 && s2.contains("SEGUNDA FASE") && s2.contains("Malignus:") && s2.contains("drenar"));
        String s3 = capturar(() -> m.tomaDano(100));
        verifica("A transição acontece só uma vez", !s3.contains("SEGUNDA FASE") && m.getFase() == 2);

        Malignus fatal = new Malignus();
        capturar(() -> fatal.tomaDano(1000));
        verifica("Golpe que derrota Malignus de uma vez não inicia a fase 2", !fatal.estaVivo() && fatal.getFase() == 1);

        Malignus f1 = new Malignus();
        Jogador a1 = new Jogador("Alvo");
        capturar(() -> f1.ataqueBasico(a1));
        Malignus f2 = new Malignus();
        capturar(() -> f2.tomaDano(500));
        Jogador a2 = new Jogador("Alvo");
        capturar(() -> f2.ataqueBasico(a2));
        int d1 = a1.getVidaMaxima() - a1.getVida();
        int d2 = a2.getVidaMaxima() - a2.getVida();
        verifica("Descarga Elétrica: " + d1 + " na fase 1 -> " + d2 + " na fase 2 (+30%)", d1 == 45 && d2 == 59);

        Malignus f3 = new Malignus();
        Jogador a3 = new Jogador("Alvo");
        capturar(() -> f3.habilidadeEspecial1(a3));
        verifica("Tempestade Arcana na fase 1 não aplica Sobrecarga", !a3.temEfeito("Sobrecarga") && a3.getVidaMaxima() - a3.getVida() == 75);
        Jogador a4 = new Jogador("Alvo");
        String s4 = capturar(() -> f2.habilidadeEspecial1(a4));
        verifica("Tempestade Arcana na fase 2: 75 -> 98 e aplica Sobrecarga",
                a4.getVidaMaxima() - a4.getVida() == 98 && a4.temEfeito("Sobrecarga") && s4.contains("Sobrecarga"));
    }

    private static void testeDrenagemVital() {
        System.out.println("\n--- 6. Drenagem Vital ---");
        Malignus fase1 = new Malignus();
        capturar(() -> fase1.tomaDano(100));
        fase1.setAleatorio(sempre(0));
        Jogador alvo = new Jogador("Alvo");
        String antes = capturar(() -> {
            for (int i = 0; i < 6; i++) fase1.fazAtaque(alvo);
        });
        verifica("Na fase 1 Malignus não usa Drenagem Vital", !antes.contains("DRENAGEM VITAL"));

        Malignus m = new Malignus();
        capturar(() -> m.tomaDano(600));
        Jogador j = new Jogador("Alvo");
        int vidaM = m.getVida();
        String saida = capturar(() -> m.habilidadeEspecial2(j));
        int dano = j.getVidaMaxima() - j.getVida();
        verifica("Fase 2: causa 52 de dano e recupera 39 (75%): dano " + dano + ", vida " + vidaM + " -> " + m.getVida(),
                dano == 52 && m.getVida() == vidaM + 39 && saida.contains("Malignus recupera 39 pontos de vida"));

        Malignus protegido = new Malignus();
        capturar(() -> protegido.tomaDano(600));
        Jogador comEscudo = new Jogador("Alvo");
        comEscudo.adicionarEscudo();
        int vidaP = protegido.getVida();
        capturar(() -> protegido.habilidadeEspecial2(comEscudo));
        int danoEscudo = comEscudo.getVidaMaxima() - comEscudo.getVida();
        verifica("Com escudo o dano é menor (" + danoEscudo + ") e a cura acompanha o dano real (+" + (protegido.getVida() - vidaP) + ")",
                danoEscudo == 32 && protegido.getVida() - vidaP == 24);

        Malignus quaseCheio = new Malignus();
        capturar(() -> {
            quaseCheio.tomaDano(500);
            quaseCheio.cura(485);
        });
        Jogador j2 = new Jogador("Alvo");
        String s2 = capturar(() -> quaseCheio.habilidadeEspecial2(j2));
        verifica("A cura respeita a vida máxima (vida " + quaseCheio.getVida() + ")",
                quaseCheio.getVida() == 1000 && s2.contains("recupera 15 pontos"));

        Malignus curado = new Malignus();
        capturar(() -> {
            curado.tomaDano(520);
            curado.cura(100);
        });
        Jogador j3 = new Jogador("Alvo");
        String s3 = capturar(() -> curado.habilidadeEspecial2(j3));
        verifica("Se a cura levar a vida acima de 50%, a fase 2 continua sem repetir a mensagem",
                curado.getVida() > 500 && curado.getFase() == 2 && !s3.contains("SEGUNDA FASE"));

        Malignus sorte = new Malignus();
        capturar(() -> sorte.tomaDano(600));
        sorte.setAleatorio(sempre(0));
        Jogador alvoSorte = new Jogador("Alvo");
        String ciclo = capturar(() -> {
            for (int i = 0; i < 6; i++) sorte.fazAtaque(alvoSorte);
        });
        verifica("Na fase 2 a Drenagem é usada nos turnos 3 e 6 (" + contar(ciclo, "usa DRENAGEM VITAL") + " vezes)",
                contar(ciclo, "usa DRENAGEM VITAL") == 2);
    }

    private static void testeAtaquesEspeciais() {
        System.out.println("\n--- 7. Ataques especiais ---");
        Demonion d = new Demonion();
        d.setAleatorio(sempre(0));
        Jogador alvo = new Jogador("Alvo");
        capturar(() -> {
            d.habilidadeEspecial2(alvo);
        });
        verifica("Maldição das Chamas aplica Queimadura", alvo.temEfeito("Queimadura") && alvo.getVida() == 85);

        Demonion furioso = new Demonion();
        capturar(() -> furioso.tomaDano(250));
        Jogador alvo2 = new Jogador("Alvo");
        capturar(() -> furioso.habilidadeEspecial2(alvo2));
        verifica("Maldição das Chamas em fúria: 35 -> 44 de dano e Queimadura (obtido " + (alvo2.getVidaMaxima() - alvo2.getVida()) + ")",
                alvo2.getVidaMaxima() - alvo2.getVida() == 44 && alvo2.temEfeito("Queimadura"));

        Boots b = new Boots();
        b.setAleatorio(sempre(0));
        Jogador alvo3 = new Jogador("Alvo");
        capturar(() -> b.habilidadeEspecial2(alvo3));
        verifica("Terremoto Artificial de Boots aplica Abalo Sísmico", alvo3.temEfeito("Abalo Sísmico"));
    }

    private static void testeMalignusDerrotado() {
        System.out.println("\n--- 4. Malignus pode ser enfrentado e derrotado ---");
        boolean[] v = new boolean[1];
        int vitorias = 0;
        int comFase2 = 0;
        int comDrenagem = 0;
        boolean unicaTransicao = true;
        for (int i = 0; i < 30; i++) {
            Jogador j = jogadorParaMalignus();
            String saida = lutarComPiloto(j, Malignus::new, null, v);
            if (v[0]) vitorias++;
            if (saida.contains("SEGUNDA FASE")) comFase2++;
            if (saida.contains("usa DRENAGEM VITAL")) comDrenagem++;
            if (contar(saida, "SEGUNDA FASE") > 1) unicaTransicao = false;
        }
        verifica("Usando Terra (fraqueza) o jogador vence Malignus (" + vitorias + "/30)", vitorias >= 27);
        verifica("A segunda fase ocorreu em todas as vitórias (" + comFase2 + "/30) e apenas uma vez por batalha", comFase2 >= vitorias && unicaTransicao);
        verifica("A Drenagem Vital foi usada na maioria das batalhas (" + comDrenagem + "/30)", comDrenagem >= 25);
    }

    private static void testeElementosNaBatalha() {
        System.out.println("\n--- 8. Vantagens e resistências elementais nas batalhas ---");
        Jogador j = jogadorParaDemonion();
        Demonion d = new Demonion();
        String agua = capturar(() -> j.lancarMagia("agua", d, new Scanner(">>\n")));
        verifica("Água contra Demonion (Fogo): vantagem 40 x 1,5 = 60 (obtido " + (500 - d.getVida()) + ")",
                agua.contains("superefetivo") && d.getVida() == 440);
        Demonion d2 = new Demonion();
        String fogo = capturar(() -> j.lancarMagia("fogo", d2, new Scanner("^^\n")));
        verifica("Fogo contra Demonion (Fogo): resistência 28 x 0,5 = 14 (obtido " + (500 - d2.getVida()) + ")",
                fogo.contains("resistiu") && d2.getVida() == 486);
        Demonion d3 = new Demonion();
        capturar(() -> j.lancarMagia("vento", d3, new Scanner(">>\n")));
        verifica("Vento contra Demonion: dano normal 40 (obtido " + (500 - d3.getVida()) + ")", d3.getVida() == 460);

        Jogador t = jogadorParaMalignus();
        Malignus m = new Malignus();
        String terra = capturar(() -> t.lancarMagia("terra", m, new Scanner("<<\n")));
        verifica("Terra contra Malignus (Raio): vantagem 80 x 1,5 = 120 (obtido " + (1000 - m.getVida()) + ")",
                terra.contains("superefetivo") && m.getVida() == 880);
        Malignus m2 = new Malignus();
        String raio = capturar(() -> {
            t.desbloquear("raio");
            t.lancarMagia("raio", m2, new Scanner("**\n"));
        });
        verifica("Raio contra Malignus (Raio): resistência", raio.contains("resistiu"));
        verifica("Malignus e Demonion informam afinidade e fraqueza",
                capturar(() -> new Demonion().mostraAfinidade()).contains("Fraqueza: Água")
                && capturar(() -> new Malignus().mostraAfinidade()).contains("Fraqueza: Terra"));
    }

    private static void testeEstruturaDaBatalha() {
        System.out.println("\n--- Estrutura reutilizável: turnos, poções e efeitos ---");
        boolean[] v = new boolean[1];

        Jogador j1 = new Jogador("Teste");
        String s1 = lutarComPiloto(j1, () -> new Fantoche("Fraco", 1, 10, false), null, v, "5", "1", ">>");
        verifica("Magia bloqueada não gasta o turno nem causa ataque inimigo",
                s1.contains("ainda está bloqueada") && !s1.contains("prepara seu ataque") && v[0]);

        Jogador j2 = new Jogador("Teste");
        capturar(() -> j2.tomaDano(60));
        String s2 = lutarComPiloto(j2, () -> new Fantoche("Medio", 20, 10, false), null, v, "8", "1", ">>", "1", ">>");
        verifica("Poção cura, consome 1 poção e gasta o turno (inimigo ataca depois dela)",
                s2.contains("Poção de Cura restaurou") && j2.getPocoes() == 0 && contar(s2, "prepara seu ataque") == 2 && v[0]);

        Jogador j3 = new Jogador("Teste");
        capturar(() -> j3.consumirPocao());
        String s3 = lutarComPiloto(j3, () -> new Fantoche("Fraco", 1, 10, false), null, v, "8", "1", ">>");
        verifica("Sem poções, a opção avisa e não gasta o turno", s3.contains("Você não tem poções") && !s3.contains("prepara seu ataque"));

        Jogador j4 = new Jogador("Teste");
        String s4 = lutarComPiloto(j4, () -> new Fantoche("Fogo", 25, 5, true), null, v, "1", ">>", "1", ">>", "1", ">>");
        verifica("Efeitos são aplicados e processados a cada turno (queimadura causou 2x10; vida " + j4.getVida() + ")",
                contar(s4, "sofreu 10 de dano de Queimadura") == 2 && j4.getVida() == j4.getVidaMaxima() - 30 && v[0]);

        Jogador j5 = new Jogador("Teste");
        String s5 = lutarComPiloto(j5, () -> new Fantoche("Fraco", 1, 10, false), null, v, "1", ">>");
        verifica("Vitória: inimigo derrotado ao final do turno do jogador, sem contra-ataque",
                v[0] && !s5.contains("prepara seu ataque") && j5.estaVivo());
    }

    private static void testeVitoriaEDerrota() {
        System.out.println("\n--- 9. Condições de vitória e derrota ---");
        boolean[] v = new boolean[1];

        Jogador fraco = new Jogador("Teste");
        String derrota = lutarComPiloto(fraco, () -> new Fantoche("Algoz", 1000, 1000, false), null, v, "1", ">>");
        verifica("Derrota: jogador sem vida encerra a batalha como perdida", !v[0] && !fraco.estaVivo());

        Jogador queimado = new Jogador("Teste");
        capturar(() -> queimado.tomaDano(100));
        lutarComPiloto(queimado, () -> new Fantoche("Fogo", 100, 5, true), null, v, "1", ">>", "1", ">>");
        verifica("Derrota também é identificada quando o efeito contínuo derrota o jogador", !v[0] && !queimado.estaVivo() && queimado.getVida() == 0);

        Jogador j = new Jogador("Teste");
        j.adicionarPocoes(1);
        final int[] criados = {0};
        final int[] pocoesNaSegunda = {-1};
        Supplier<Inimigo> fabrica = () -> {
            criados[0]++;
            if (criados[0] == 1) {
                return new Fantoche("Algoz", 1000, 1000, false);
            }
            pocoesNaSegunda[0] = j.getPocoes();
            return new Fantoche("Fraco", 1, 10, false);
        };
        PrintStream original = System.out;
        StringBuilder sb = new StringBuilder();
        System.setOut(PilotoAutomatico.capturar(sb, null));
        try {
            new Batalha(j, fabrica, new Scanner(new PilotoAutomatico(sb, "Teste", null, false, "8", "1", ">>"))).executar();
        } finally {
            System.setOut(original);
        }
        String s = sb.toString();
        verifica("executar: após a derrota a batalha recomeça (tentativa 2) até a vitória",
                s.contains("Você foi derrotado") && s.contains("TENTATIVA 2") && j.estaVivo() && contar(s, "caiu.") == 1);
        verifica("Itens são restaurados ao recomeçar (poções: " + pocoesNaSegunda[0] + ")", pocoesNaSegunda[0] == 2);
        verifica("Após a vitória os efeitos temporários são removidos", !j.temEfeito("Queimadura"));
    }

    private static Jogador comRaio(Jogador j) {
        j.desbloquear("raio");
        return j;
    }

    private static void testeEquilibrio() {
        System.out.println("\n--- Equilíbrio: taxa de vitória por estratégia (200 batalhas cada, piloto sem erros de comando) ---");
        Supplier<Jogador> b = TesteBatalhas::jogadorParaBoots;
        Supplier<Jogador> d = TesteBatalhas::jogadorParaDemonion;
        Supplier<Jogador> m = TesteBatalhas::jogadorParaMalignus;
        Supplier<Jogador> mRaio = () -> comRaio(jogadorParaMalignus());

        int boots = taxa(Boots::new, b, "Vento");
        verifica("Boots: Vento (fraqueza) vence em " + boots + "% (mínimo 90%)", boots >= 90);
        int bootsRes = taxa(Boots::new, b, "Terra");
        verifica("Boots: Terra (elemento resistido) vence em " + bootsRes + "% (máximo 5%)", bootsRes <= 5);

        int dem = taxa(Demonion::new, d, "Água");
        verifica("Demonion: Água (fraqueza) vence em " + dem + "% (mínimo 90%)", dem >= 90);
        int demNeutro = taxa(Demonion::new, d, "Vento");
        verifica("Demonion: Vento (neutro) vence em " + demNeutro + "% (máximo 70%, bem abaixo da fraqueza)", demNeutro <= 70);
        int demRes = taxa(Demonion::new, d, "Fogo");
        verifica("Demonion: Fogo (resistido) vence em " + demRes + "% (máximo 5%)", demRes <= 5);

        int mal = taxa(Malignus::new, m, "Terra");
        verifica("Malignus: Terra (fraqueza) vence em " + mal + "% (mínimo 90%)", mal >= 90);
        int malNeutro = taxa(Malignus::new, m, "Vento");
        verifica("Malignus: Vento (neutro) vence em " + malNeutro + "% (máximo 30%)", malNeutro <= 30);
        int malRes = taxa(Malignus::new, mRaio, "Raio");
        verifica("Malignus: Raio (resistido) vence em " + malRes + "% (máximo 5%)", malRes <= 5);
    }

    private static int taxa(Supplier<Inimigo> inimigo, Supplier<Jogador> jogador, String elemento) {
        int n = 200;
        int vitorias = 0;
        boolean[] v = new boolean[1];
        for (int i = 0; i < n; i++) {
            Jogador j = jogador.get();
            lutarComPiloto(j, inimigo, elemento, v);
            if (v[0]) vitorias++;
        }
        return vitorias * 100 / n;
    }
}
