import java.io.PrintStream;
import java.util.Scanner;

public class TesteCampanha {
    private static int total = 0;
    private static int falhas = 0;

    public static void main(String[] args) {
        testeProgressoCampanha();
        testeDesafioElemental();
        testeConsequenciaDosErros();
        testeMissaoSecundariaOriginal();
        testePocaoEspecial();
        testeBloqueioDasFases();
        testeFloresta();
        testeRuinas();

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

    private static Jogador jogadorComElementos() {
        Jogador j = new Jogador("Teste");
        j.desbloquear("fogo");
        j.desbloquear("terra");
        j.desbloquear("vento");
        j.desbloquear("gelo");
        executar(() -> {
            for (int i = 0; i < 9; i++) j.aumentarConhecimento(1);
            j.ganharVidaMaxima(60);
            j.garantirPocoes(2);
        });
        j.restauraVida();
        return j;
    }

    private static String executar(Runnable acao) {
        PrintStream original = System.out;
        StringBuilder sb = new StringBuilder();
        System.setOut(PilotoAutomatico.capturar(sb, null));
        try {
            acao.run();
        } finally {
            System.setOut(original);
        }
        return sb.toString();
    }

    private static String sessao(Jogador j, java.util.function.Supplier<Boolean> fase, boolean[] resultado, String... roteiro) {
        PrintStream original = System.out;
        StringBuilder sb = new StringBuilder();
        System.setOut(PilotoAutomatico.capturar(sb, null));
        try {
            Scanner entrada = new Scanner(new PilotoAutomatico(sb, j.getNome(), null, true, roteiro));
            Jogo.prepararSessao(j, entrada);
            resultado[0] = fase.get();
        } finally {
            System.setOut(original);
        }
        return sb.toString();
    }

    private static int contar(String texto, String trecho) {
        int c = 0, i = 0;
        while ((i = texto.indexOf(trecho, i)) >= 0) { c++; i += trecho.length(); }
        return c;
    }

    private static void testeProgressoCampanha() {
        System.out.println("\n--- Controle de progressão ---");
        ProgressoCampanha p = new ProgressoCampanha();
        p.registrarPlantasPurificadas();
        p.registrarLobosDerrotados();
        p.registrarDemonionDerrotado();
        p.registrarMalignusDerrotado();
        verifica("Nada é registrado fora de ordem", !p.isPlantasPurificadas() && !p.isLobosDerrotados()
                && !p.isDemonionDerrotado() && !p.isMalignusDerrotado());
        verifica("Floresta bloqueada sem Boots", !p.podeEntrarNaFloresta());
        p.registrarBootsDerrotado();
        verifica("Floresta liberada após Boots", p.podeEntrarNaFloresta());
        verifica("Demonion bloqueado sem os desafios", !p.podeEnfrentarDemonion());
        p.registrarPlantasPurificadas();
        verifica("Demonion continua bloqueado só com as plantas", !p.podeEnfrentarDemonion());
        p.registrarLobosDerrotados();
        verifica("Demonion liberado após plantas e lobos", p.podeEnfrentarDemonion());
        verifica("Ruínas bloqueadas sem Demonion", !p.podeEntrarNasRuinas());
        p.registrarDemonionDerrotado();
        verifica("Ruínas liberadas após Demonion", p.podeEntrarNasRuinas());
        verifica("Sentinela bloqueada sem o corredor", !p.podeEnfrentarSentinela());
        p.registrarCorredorConcluido();
        verifica("Sentinela liberada após o corredor", p.podeEnfrentarSentinela());
        verifica("Malignus bloqueado sem a Sentinela", !p.podeEnfrentarMalignus());
        p.registrarSentinelaDerrotada();
        verifica("Malignus liberado após corredor e Sentinela", p.podeEnfrentarMalignus());
        p.registrarMalignusDerrotado();
        verifica("Campanha concluída após Malignus", p.campanhaConcluida());
    }

    private static void testeDesafioElemental() {
        System.out.println("\n--- Desafios elementais ---");
        Jogador j = new Jogador("Teste");
        String saida = executar(() -> {
            int erros = new DesafioElemental(new Scanner("3\n1\n3\n4\n"), j, 0)
                    .executar(DesafiosElementais.testeDosElementos().subList(0, 2));
            System.out.println("ERROS=" + erros);
        });
        verifica("Resposta incorreta mostra explicação e permite nova tentativa",
                saida.contains("Resposta incorreta") && saida.contains("Água tem vantagem sobre Fogo")
                        && saida.contains("Tente novamente"));
        verifica("Mesmo elemento do alvo é explicado como resistência", saida.contains("reforça o alvo"));
        verifica("Respostas corretas avançam (2 erros registrados, 2 situações resolvidas)",
                saida.contains("ERROS=2") && contar(saida, "Correto!") == 2);

        boolean regras = true;
        for (SituacaoElemental s : DesafiosElementais.testeDosElementos()) regras &= s.getCorreto() == RelacaoElemental.fraquezaDe(s.getAlvo());
        verifica("Teste dos Elementos: fogo→Água, pedra→Vento, água→Raio",
                DesafiosElementais.testeDosElementos().get(0).getCorreto() == Elemento.AGUA
                        && DesafiosElementais.testeDosElementos().get(1).getCorreto() == Elemento.VENTO
                        && DesafiosElementais.testeDosElementos().get(2).getCorreto() == Elemento.RAIO && regras);
        verifica("Corredor Elemental: gelo→Fogo, eletricidade→Terra, rocha→Vento",
                DesafiosElementais.corredorElemental().get(0).getCorreto() == Elemento.FOGO
                        && DesafiosElementais.corredorElemental().get(1).getCorreto() == Elemento.TERRA
                        && DesafiosElementais.corredorElemental().get(2).getCorreto() == Elemento.VENTO);
        Elemento[] plantas = {Elemento.AGUA, Elemento.FOGO, Elemento.VENTO, Elemento.TERRA};
        boolean plantasOk = true;
        for (int i = 0; i < plantas.length; i++) {
            plantasOk &= DesafiosElementais.plantasCorrompidas().get(i).getCorreto() == plantas[i];
        }
        verifica("Plantas Corrompidas usam apenas elementos já dominados (Água, Fogo, Vento, Terra)", plantasOk);
    }

    private static void testeConsequenciaDosErros() {
        System.out.println("\n--- Consequências das escolhas ---");
        Jogador j = new Jogador("Teste");
        int vidaInicial = j.getVida();
        String s = executar(() -> new DesafioElemental(new Scanner("3\n3\n1\n"), j, 12)
                .executar(DesafiosElementais.plantasCorrompidas().subList(0, 1)));
        verifica("Cada erro nas plantas causa 12 de dano (vida " + vidaInicial + " → " + j.getVida() + ")",
                j.getVida() == vidaInicial - 24 && contar(s, "sofreu 12 de dano de corrupção") == 2);

        Jogador fraco = new Jogador("Teste");
        executar(() -> fraco.tomaDano(fraco.getVida() - 5));
        executar(() -> new DesafioElemental(new Scanner("3\n3\n3\n1\n"), fraco, 12)
                .executar(DesafiosElementais.plantasCorrompidas().subList(0, 1)));
        verifica("Erros nunca derrotam o jogador (vida mínima 1; obtido " + fraco.getVida() + ")",
                fraco.estaVivo() && fraco.getVida() == 1);
    }

    private static void testeMissaoSecundariaOriginal() {
        System.out.println("\n--- MissaoSecundaria (Téo preservada e reutilizada) ---");
        Jogador j = new Jogador("Teste");
        MissaoSecundaria teo = new MissaoSecundaria();
        executar(() -> teo.iniciar(new Scanner("1\n"), j));
        verifica("Missão de Téo concede Gelo, conhecimento e moedas",
                j.magiaDesbloqueada("gelo") && j.getNivelConhecimento() == 2 && j.getMoedas() == 90 && teo.isConcluida());
        String repetida = executar(() -> teo.iniciar(new Scanner("1\n"), j));
        verifica("Missão concluída não é repetida", repetida.contains("já me ajudou") && j.getMoedas() == 90);
        MissaoSecundaria extra = new MissaoSecundaria("Npc", "Npc", "Pedido", "Detalhe", "A", "ra", "B", "rb", "Obrigado",
                jogador -> jogador.adicionarEscudo());
        executar(() -> extra.iniciar(new Scanner("4\n"), j));
        verifica("Missão opcional pode ser adiada sem recompensa", !extra.isConcluida() && j.getEscudo() == 0);
        executar(() -> extra.iniciar(new Scanner("2\n"), j));
        verifica("Missão opcional genérica entrega a recompensa configurada", extra.isConcluida() && j.getEscudo() == 1);
    }

    private static void testePocaoEspecial() {
        System.out.println("\n--- Poção da Floresta Renascida ---");
        Jogador j = new Jogador("Teste");
        executar(() -> j.tomaDano(100));
        verifica("Poção especial cura mais que a poção comum",
                j.getCuraPocaoEspecial() > j.getCuraPocao());
        j.adicionarPocaoEspecial();
        int antes = j.getVida();
        executar(j::usarPocaoEspecial);
        verifica("Poção especial é consumida e recupera vida (" + antes + " → " + j.getVida() + ")",
                j.getPocoesEspeciais() == 0 && j.getVida() > antes);
        String sem = executar(j::usarPocaoEspecial);
        verifica("Sem poção especial, nada é consumido", sem.contains("não tem poções especiais"));

        Jogador b = jogadorComElementos();
        b.adicionarPocaoEspecial();
        executar(() -> b.tomaDano(60));
        StringBuilder sb = new StringBuilder();
        PrintStream original = System.out;
        System.setOut(PilotoAutomatico.capturar(sb, null));
        try {
            Scanner entrada = new Scanner(new PilotoAutomatico(sb, "Teste", "Vento", true, "9"));
            new Batalha(b, () -> new Boots() {
                @Override public void fazAtaque(Criatura alvo) { }
            }, entrada).executar();
        } finally {
            System.setOut(original);
        }
        verifica("Batalha oferece e permite usar a poção especial no turno",
                sb.toString().contains("Usar Poção da Floresta Renascida") && sb.toString().contains("restaurou"));
    }

    private static void testeBloqueioDasFases() {
        System.out.println("\n--- Bloqueios de acesso ---");
        boolean[] r = new boolean[1];
        String floresta = sessao(jogadorComElementos(), Jogo::faseFloresta, r);
        verifica("Floresta inacessível sem derrotar Boots", !r[0] && floresta.contains("bloqueada"));
        String ruinas = sessao(jogadorComElementos(), Jogo::faseRuinas, r);
        verifica("Ruínas inacessíveis sem derrotar Demonion", !r[0] && ruinas.contains("bloqueado"));
        String aindaRuinas = sessao(jogadorComElementos(), () -> {
            Jogo.getProgresso().registrarBootsDerrotado();
            return Jogo.faseRuinas();
        }, r);
        verifica("Derrotar apenas Boots não libera as Ruínas", !r[0] && aindaRuinas.contains("bloqueado"));
    }

    private static void testeFloresta() {
        System.out.println("\n--- Fase 2: Floresta Corrompida ---");
        Jogador j = jogadorComElementos();
        boolean[] r = new boolean[1];
        final boolean[] liberada = new boolean[1];
        String s = sessao(j, () -> {
            Jogo.getProgresso().registrarBootsDerrotado();
            liberada[0] = Jogo.getProgresso().podeEntrarNaFloresta();
            return Jogo.faseFloresta();
        }, r, "1", "", "4", "", "5", "3", "1");
        verifica("Floresta acessada após Boots", liberada[0] && s.contains("CAPÍTULO 2"));
        verifica("Demonion recusado antes dos desafios", s.contains("barreira de chamas negras"));
        verifica("Missão opcional da floresta concluída e recompensada", s.contains("Alba:") && s.contains("1 Poção de Cura"));
        verifica("Plantas Corrompidas funcionais (erros explicados e purificação)",
                s.contains("PLANTAS PURIFICADAS") && s.contains("DESAFIO 1") && s.contains("Resposta incorreta"));
        verifica("Dois Lobos Corrompidos enfrentados", s.contains("Primeiro Lobo Corrompido")
                && s.contains("Segundo Lobo Corrompido") && s.contains("GUARDIÕES LIBERTADOS"));
        verifica("Demonion enfrentado com fúria", s.contains("ESTADO DE FÚRIA") && s.contains("PURIFICADOR DA FLORESTA"));
        verifica("Recompensa: poção especial entregue (" + j.getPocoesEspeciais() + ")",
                r[0] && j.getPocoesEspeciais() == 1 && s.contains("RECOMPENSA"));
        verifica("Progressão registrada", Jogo.getProgresso().isDemonionDerrotado()
                && Jogo.getProgresso().isPlantasPurificadas() && Jogo.getProgresso().isLobosDerrotados());
        verifica("Vida máxima e poder de Água evoluíram para a fase (vida máxima " + j.getVidaMaxima() + ")",
                j.getVidaMaxima() > 120 && j.getVida() > 0);
    }

    private static void testeRuinas() {
        System.out.println("\n--- Fase 3: Ruínas Sombrias ---");
        Jogador j = jogadorComElementos();
        boolean[] r = new boolean[1];
        executar(() -> j.tomaDano(50));
        String s = sessao(j, () -> {
            ProgressoCampanha p = Jogo.getProgresso();
            p.registrarBootsDerrotado();
            p.registrarPlantasPurificadas();
            p.registrarLobosDerrotados();
            p.registrarDemonionDerrotado();
            return Jogo.faseRuinas();
        }, r, "2", "", "4", "", "5", "2", "3", "1");
        verifica("Ruínas acessadas após Demonion", s.contains("CAPÍTULO 3"));
        verifica("Vida restaurada ao entrar na região", s.contains("recupera toda a sua vida"));
        verifica("Malignus recusado antes dos desafios", s.contains("As sombras impedem você"));
        verifica("Sentinela recusada antes do corredor", s.contains("Atravesse o Corredor Elemental primeiro"));
        verifica("Missão opcional das ruínas concluída", s.contains("Orin:") && s.contains("1 Escudo"));
        verifica("Corredor Elemental funcional com três portas",
                s.contains("CORREDOR ELEMENTAL SUPERADO") && contar(s, "Correto!") == 3);
        verifica("Sentinela Arcana enfrentada", s.contains("GUARDIÃO DAS RUÍNAS DERROTADO"));
        verifica("Malignus enfrentado em duas fases", s.contains("SEGUNDA FASE") && s.contains("FIM DE MALIGNUS"));
        verifica("Campanha concluída", r[0] && Jogo.getProgresso().campanhaConcluida());
    }
}
