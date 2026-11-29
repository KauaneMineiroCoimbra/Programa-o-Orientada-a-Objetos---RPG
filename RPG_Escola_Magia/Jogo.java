import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class Jogo {
    private static Scanner sc = new Scanner(System.in);
    private static Jogador jogador;
    private static ProgressoCampanha progresso = new ProgressoCampanha();
    private static Comerciante comerciante = new Comerciante();
    private static Ferreiro ferreiro = new Ferreiro();
    private static MissaoSecundaria missaoFloresta;
    private static MissaoSecundaria missaoRuinas;

    public static void main(String[] args) {
        inicio();

        faseEscola();
        faseFloresta();
        faseRuinas();

        if (progresso.campanhaConcluida()) {
            finalDoJogo();
        }
    }

    static void prepararSessao(Jogador novoJogador, Scanner entrada) {
        jogador = novoJogador;
        sc = entrada;
        progresso = new ProgressoCampanha();
        missaoFloresta = null;
        missaoRuinas = null;
    }

    static ProgressoCampanha getProgresso() {
        return progresso;
    }

    static boolean faseEscola() {
        aulaAgua();
        aulaFogo();
        aulaTerra();
        aulaVento();

        praticaLivre();

        encontroNPCs();
        servicoMoradores();
        testeDosElementos();
        encontroBoots();
        return progresso.isBootsDerrotado();
    }

    static boolean faseFloresta() {
        if (!progresso.podeEntrarNaFloresta()) {
            System.out.println("\nA trilha para a Floresta Corrompida está bloqueada. Derrote Boots primeiro.");
            return false;
        }
        introducaoFloresta();
        feiraDeViagem("na entrada da floresta");
        entradaNaFloresta();
        missaoFloresta = novaMissaoFloresta();

        hubDeRegiao(
                Arrays.asList(
                        new EtapaCampanha("Plantas Corrompidas", Jogo::desafioPlantasCorrompidas,
                                progresso::isPlantasPurificadas, false),
                        new EtapaCampanha("Guardiões da Floresta", Jogo::desafioGuardioesDaFloresta,
                                progresso::isLobosDerrotados, false),
                        new EtapaCampanha("Ajudar a curandeira Alba", () -> missaoFloresta.iniciar(sc, jogador),
                                missaoFloresta::isConcluida, true)),
                new EtapaCampanha("Enfrentar Demonion no centro da floresta", Jogo::confrontoDemonion,
                        progresso::isDemonionDerrotado, false));
        return progresso.isDemonionDerrotado();
    }

    static boolean faseRuinas() {
        if (!progresso.podeEntrarNasRuinas()) {
            System.out.println("\nO caminho para as Ruínas Sombrias está bloqueado. Derrote Demonion primeiro.");
            return false;
        }
        introducaoRuinas();
        feiraDeViagem("no caminho das ruínas");
        entradaNasRuinas();
        missaoRuinas = novaMissaoRuinas();

        hubDeRegiao(
                Arrays.asList(
                        new EtapaCampanha("Corredor Elemental", Jogo::desafioCorredorElemental,
                                progresso::isCorredorConcluido, false),
                        new EtapaCampanha("Guardião das Ruínas", Jogo::desafioGuardiaoDasRuinas,
                                progresso::isSentinelaDerrotada, false),
                        new EtapaCampanha("Ajudar o arquivista Orin", () -> missaoRuinas.iniciar(sc, jogador),
                                missaoRuinas::isConcluida, true)),
                new EtapaCampanha("Enfrentar Malignus", Jogo::confrontoFinal,
                        progresso::isMalignusDerrotado, false));
        return progresso.isMalignusDerrotado();
    }

    private static void inicio() {
        titulo();

        System.out.println("Professor Walter: Bem vindo, pequeno(a) feiticeiro(a)!");
        System.out.println("Professor Walter: Esta é a Escola Arcana de Vale Lume.");
        System.out.println("Professor Walter: Aqui você vai aprender magia aos poucos.");
        System.out.println("Professor Walter: Primeiro precisamos saber quem você é.");
        System.out.print("\nDigite o nome do seu aprendiz: ");
        String nome = sc.nextLine();

        while (nome.trim().isEmpty()) {
            System.out.print("Digite um nome válido: ");
            nome = sc.nextLine();
        }

        jogador = new Jogador(nome);

        pausa();
        dialogoWalter();
        jogador.mostraStatus();
        pausa();
    }

    private static void titulo() {
        System.out.println("\n");
        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║          ESCOLA ARCANA DE VALE LUME              ║");
        System.out.println("║       O APRENDIZ E A SOMBRA DE MALIGNUS          ║");
        System.out.println("║             RPG criado por Julia                 ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
    }

    private static void dialogoWalter() {
        System.out.println("\nProfessor Walter: Antes de começar, escolha como responder.");
        System.out.println("1) 'Estou pronto para aprender!'");
        System.out.println("2) 'Espero não explodir a escola...'");
        System.out.println("3) 'Professor, posso começar agora?'");
        int escolha = lerOpcao(1, 3);

        if (escolha == 1) {
            System.out.println("Walter sorri: Essa vontade vai levar você longe.");
        } else if (escolha == 2) {
            System.out.println("Walter ri: Explosões acontecem. Só não perto da biblioteca.");
        } else {
            System.out.println("Walter: Gostei da coragem. Vamos começar!");
        }
    }

    private static void aulaAgua() {
        cabecalho("AULA 1 — A LANÇA DE ÁGUA");
        System.out.println("Professor Walter: A primeira magia será a Lança de Água.");
        System.out.println("Professor Walter: Observe o comando e repita quando chegar sua vez.");
        System.out.println("\nProfessor Walter ergue o cajado...");
        System.out.println("Walter: Para a água, o comando é >>");
        System.out.print("\nDigite o comando >> : ");
        String comando = sc.nextLine();

        if (comando.equals(">>")) {
            System.out.println("SPLASH! Uma pequena lança de água surge!");
            conquista("LANÇA DE ÁGUA DESBLOQUEADA");
            jogador.aumentarConhecimento(1);
        } else {
            System.out.println("A água caiu no chão. Walter: Tudo bem! Tente novamente.");
            repetirComando(">>");
            conquista("LANÇA DE ÁGUA DESBLOQUEADA");
            jogador.aumentarConhecimento(1);
        }

        praticaElemento("agua");
    }

    private static void aulaFogo() {
        cabecalho("AULA 2 — A LANÇA DE FOGO");
        System.out.println("Professor Walter: Agora vamos trabalhar com uma energia mais quente.");
        System.out.println("Walter: O comando da chama é ^^");
        System.out.println("1) Tentar o feitiço");
        System.out.println("2) Pedir uma explicação");
        System.out.println("3) Perguntar se é perigoso");
        int escolha = lerOpcao(1, 3);

        if (escolha == 2) {
            System.out.println("Walter: Concentre-se no alvo e use ^^. Simples assim.");
        } else if (escolha == 3) {
            System.out.println("Walter: É perigoso somente se você esquecer o que aprendeu.");
        }

        System.out.print("Digite ^^ : ");
        String comando = sc.nextLine();
        if (!comando.equals("^^")) {
            System.out.println("Walter: Respire. Vamos repetir.");
            repetirComando("^^");
        }

        jogador.desbloquear("fogo");
        System.out.println(" FWOOSH! A Lança de Fogo foi desbloqueada!");
        conquista("LANÇA DE FOGO DESBLOQUEADA");
        jogador.aumentarConhecimento(1);
        praticaElemento("fogo");
    }

    private static void aulaTerra() {
        cabecalho("AULA 3 — A LANÇA DE TERRA");
        System.out.println("Professor Walter: Terra é força e equilíbrio.");
        System.out.println("Walter: O comando será <<");
        System.out.println("1) 'Vou tentar.'");
        System.out.println("2) 'Preciso de mais calma.'");
        System.out.println("3) 'Pode confiar em mim.'");
        int escolha = lerOpcao(1, 3);

        if (escolha == 1) {
            System.out.println("Walter: Então mostre sua concentração.");
        } else if (escolha == 2) {
            System.out.println("Walter: Muito bem. Um bom feiticeiro não tem pressa.");
        } else {
            System.out.println("Walter: Eu acredito em você.");
        }

        repetirComando("<<");
        jogador.desbloquear("terra");
        System.out.println("🪨 CRACK! A Lança de Terra nasceu.");
        conquista("LANÇA DE TERRA DESBLOQUEADA");
        jogador.aumentarConhecimento(1);
        praticaElemento("terra");
    }

    private static void aulaVento() {
        cabecalho("AULA 4 — A LANÇA DE VENTO");
        System.out.println("Professor Walter: Falta apenas dominar o elemento mais rápido.");
        System.out.println("Walter: O vento responde ao comando >>");
        System.out.println("1) 'Vou correr junto com o vento!'");
        System.out.println("2) 'Quero aprender com cuidado.'");
        System.out.println("3) 'O vento parece divertido!'");
        int escolha = lerOpcao(1, 3);

        if (escolha == 1) {
            System.out.println("Walter: Só não corra para fora da sala!");
        } else if (escolha == 2) {
            System.out.println("Walter: Excelente postura.");
        } else {
            System.out.println("Walter: Divertido e poderoso.");
        }

        repetirComando(">>");
        jogador.desbloquear("vento");
        System.out.println(" WHOOSH! A Lança de Vento foi desbloqueada.");
        conquista("TODAS AS LANÇAS DESBLOQUEADAS");
        jogador.aumentarConhecimento(1);
        praticaElemento("vento");
    }

    private static void repetirComando(String esperado) {
        System.out.print("Digite " + esperado + " : ");
        String comando = sc.nextLine().trim();
        while (!comando.equals(esperado)) {
            System.out.println("Professor Walter: Quase! O comando é " + esperado);
            System.out.print("Tente novamente: ");
            comando = sc.nextLine().trim();
        }
        System.out.println(" Comando perfeito!");
    }

    private static void praticaElemento(String elemento) {
        System.out.println("\nProfessor Walter: Antes de sair, faça um pequeno treino.");
        System.out.println("Digite 1 para praticar " + elemento + " ou 2 para seguir.");
        int escolha = lerOpcao(1, 2);
        if (escolha == 1) {
            jogador.praticar(elemento);
            jogador.aumentarConhecimento(1);
            System.out.println("★ Você praticou e ficou um pouco mais forte!");
        }
    }

    private static void praticaLivre() {
        cabecalho("TREINO LIVRE — PÁTIO DOS ELEMENTOS");
        System.out.println("Professor Walter: Você já conhece quatro lanças.");
        System.out.println("Professor Walter: Praticar ajuda a aumentar seus poderes.");
        System.out.println("Você pode treinar até 3 vezes antes de sair.");

        for (int i = 1; i <= 3; i++) {
            System.out.println("\nTreino " + i + "/3");
            System.out.println("1) Água");
            System.out.println("2) Fogo");
            System.out.println("3) Terra");
            System.out.println("4) Vento");
            System.out.println("5) Gelo (se desbloqueado)");
            System.out.println("6) Raio (se desbloqueado)");
            System.out.println("7) Não treinar");
            int escolha = lerOpcao(1, 7);

            if (escolha == 7) {
                System.out.println("Você guarda energia para a missão.");
                break;
            }

            String[] magias = {"agua", "fogo", "terra", "vento", "gelo", "raio"};
            if (!jogador.magiaDesbloqueada(magias[escolha - 1])) {
                System.out.println("Essa magia ainda está bloqueada. Escolha outra.");
                i--;  // não gasta o treino
                continue;
            }

            if (escolha == 1) jogador.praticar("agua");
            if (escolha == 2) jogador.praticar("fogo");
            if (escolha == 3) jogador.praticar("terra");
            if (escolha == 4) jogador.praticar("vento");
            if (escolha == 5) jogador.praticar("gelo");
            if (escolha == 6) jogador.praticar("raio");

            jogador.aumentarConhecimento(1);
        }

        jogador.mostraStatus();
        pausa();
    }

    private static void servicoMoradores() {
        cabecalho("MISSÃO — O DIA DE CUIDAR DOS JARDINS");
        System.out.println("Professor Walter: Agora você vai conhecer os moradores.");
        System.out.println("Walter: Cada jardim tem uma praga diferente.");
        System.out.println("Walter: Use seu Livro para estudar antes de começar.");

        LivroMagia.apresentar();
        pausa();

        for (int i = 1; i <= 5; i++) {
            System.out.println("\n========== MORADOR " + i + " DE 5 ==========");
            System.out.println("Um morador precisa de ajuda no jardim.");

            System.out.println("1) 'Pode deixar, eu vou ajudar!'");
            System.out.println("2) 'Qual é o problema do jardim?'");
            System.out.println("3) 'Vou consultar meu livro primeiro.'");
            int fala = lerOpcao(1, 3);

            if (fala == 2) {
                System.out.println("Morador: As pragas tomaram conta das flores! Você pode usar magia para afastá-las.");
            } else if (fala == 3) {
                System.out.println("Você consulta o livro e identifica a praga.");
                System.out.println("A melhor escolha é usar uma magia com cuidado.");
                System.out.println("Morador: Boa ideia. Conhecer o problema ajuda a escolher a magia certa.");
            } else {
                System.out.println("Morador: Obrigado por aceitar! O que você gostaria de saber?");
                System.out.println("1) Como cuidar do jardim?  2) Há perigo por aqui?");
                int pergunta = lerOpcao(1, 2);
                if (pergunta == 1) System.out.println("Morador: Use só a força necessária e preserve as flores.");
                else System.out.println("Morador: As pragas parecem assustadoras, mas não querem machucar ninguém.");
            }

            resolverJardim(i);
            jogador.ajudouMorador();
            jogador.ganharMoedas(10);
            System.out.println(" Jardim limpo! Morador agradece.");
        }

        System.out.println("\nProfessor Walter: Você ajudou todos os cinco moradores!");
        conquista("GUARDIÃO DOS CINCO JARDINS");
        jogador.mostraStatus();
        pausa();
    }

    private static void encontroNPCs() {
        cabecalho("FEIRA E MISSÃO EXTRA — PÁTIO DA ESCOLA");
        System.out.println("Lia, Bento e Mira montaram suas bancas perto da fonte.");
        System.out.println("Téo, o jardineiro, procura ajuda com suas sementes mágicas.");
        Alquimista alquimista = new Alquimista();
        MissaoSecundaria missao = new MissaoSecundaria();

        boolean continuar = true;
        while (continuar) {
            System.out.println("\nMoedas: " + jogador.getMoedas() + " | Poções: " + jogador.getPocoes()
                    + " | Escudos: " + jogador.getEscudo());
            System.out.println("1) Conversar com Lia, comerciante");
            System.out.println("2) Conversar com Bento, ferreiro");
            System.out.println("3) Conversar com Mira, alquimista");
            System.out.println("4) Ajudar Téo (missão secundária)");
            System.out.println("5) Ver status e inventário");
            System.out.println("6) Sair para os jardins");
            int escolha = lerOpcao(1, 6);
            if (escolha == 1) comerciante.conversar(sc, jogador);
            else if (escolha == 2) ferreiro.conversar(sc, jogador);
            else if (escolha == 3) alquimista.conversar(sc, jogador);
            else if (escolha == 4) missao.iniciar(sc, jogador);
            else if (escolha == 5) jogador.mostraStatus();
            else continuar = false;
        }
    }

    private static void resolverJardim(int numero) {
        if (numero == 1) {
            System.out.println("Praga: Matinho Mordiscante.");
            System.out.println("Dica: a magia de Terra funciona muito bem.");
            System.out.println("1) Usar Terra");
            System.out.println("2) Usar Água");
            System.out.println("3) Usar Vento");
            int escolha = lerOpcao(1, 3);
            if (escolha == 1) {
                System.out.println("🪨 A terra cobre as raízes e o matinho para de crescer.");
            } else {
                System.out.println(" A magia funciona! Só levou um pouco mais de esforço.");
            }
        } else if (numero == 2) {
            System.out.println("Praga: Erva-Cócega.");
            System.out.println("Dica: vento pode afastar suas folhas.");
            escolhaMagiaSimples("Vento");
        } else if (numero == 3) {
            System.out.println("Praga: Trepadeira Sussurrante.");
            System.out.println("Dica: água acalma a planta.");
            escolhaMagiaSimples("Água");
        } else if (numero == 4) {
            System.out.println("Praga: Erva-Cócega gigante.");
            System.out.println("Dica: você já tem experiência suficiente para tentar qualquer elemento.");
            escolhaMagiaSimples("Fogo");
        } else {
            System.out.println("Praga final: uma mistura de todas as pragas!");
            System.out.println("Professor Walter: Agora confio na sua escolha.");
            escolhaMagiaSimples("qualquer magia");
        }
    }

    private static void escolhaMagiaSimples(String dica) {
        System.out.println("Escolha:");
        System.out.println("1) Seguir a dica (" + dica + ")");
        System.out.println("2) Tentar outra magia");
        int escolha = lerOpcao(1, 2);
        if (escolha == 1) {
            System.out.println(" A magia certa resolve o problema rapidamente!");
        } else {
            System.out.println(" A magia funciona graças ao seu treinamento!");
        }
    }

    private static void encontroBoots() {
        cabecalho("FINAL DO DIA — O MONSTRO BOOTS");
        System.out.println("O sol começa a se esconder atrás da escola.");
        System.out.println("Você escuta um barulho no jardim...");
        System.out.println("CLANK... CLANK... BZZZT...");
        System.out.println("Professor Walter: Afaste-se!");
        System.out.println("Um monstro feito de ferramentas, engrenagens e peças de jardim aparece.");
        System.out.println("Seu nome é BOOTS.");

        System.out.println("\nWalter: A batalha é simples.");
        System.out.println("Walter: Cada elemento tem vantagem sobre outro. Observe a afinidade do inimigo!");
        System.out.println("Walter: Você pode tentar quantas vezes precisar.");
        System.out.println("Walter: Se perder, retorna para o início da batalha com suas magias e seus itens.");
        System.out.println("Walter: Leve também este Cristal de Vitalidade e estas poções. Use as poções no seu turno, quando a vida estiver baixa.");
        jogador.ganharVidaMaxima(60);
        jogador.garantirPocoes(2);
        pausa();

        new Batalha(jogador, Boots::new, sc).executar();
        progresso.registrarBootsDerrotado();
        conquista("MESTRE DAS QUATRO LANÇAS");
    }

    private static void testeDosElementos() {
        cabecalho("TESTE DOS ELEMENTOS");
        System.out.println("Professor Walter: Antes de enfrentar qualquer criatura, você precisa dominar a teoria.");
        System.out.println("Walter: Cada elemento tem vantagem sobre outro. Escolha a magia mais adequada para cada situação.");
        System.out.println("Walter: Se errar, eu explico e você tenta de novo.");
        DesafioElemental.mostrarCiclo();

        new DesafioElemental(sc, jogador, 0).executar(DesafiosElementais.testeDosElementos());

        System.out.println("\nWalter: Excelente! Agora você sabe escolher a magia certa.");
        jogador.aumentarConhecimento(1);
        conquista("TESTE DOS ELEMENTOS CONCLUÍDO");
        pausa();
    }

    private static void descansar(String local) {
        jogador.restauraVida();
        System.out.println("Você descansa um instante " + local + " e recupera toda a sua vida.");
        jogador.mostraVida();
    }

    private static void introducaoFloresta() {
        cabecalho("CAPÍTULO 2 — FLORESTA CORROMPIDA");
        System.out.println("Professor Walter recolhe uma engrenagem que ainda brilha entre os restos de Boots.");
        System.out.println("Walter: Esta energia não pertence a ele. Alguma coisa o corrompeu.");
        System.out.println("\nNa manhã seguinte, um guarda florestal chega correndo ao pátio da escola.");
        System.out.println("Guarda: Professor! As árvores perto da escola estão secando, as plantas morrem e os animais sumiram!");
        System.out.println("Walter abre um mapa antigo, e uma marca vermelha pulsa sobre a floresta.");
        System.out.println("Walter: Conheço essa assinatura. É DEMONION, um demônio de fogo que se alimenta de vida.");
        System.out.println("Walter: Preciso que você investigue a corrupção que afeta a floresta e descubra a origem dela.");
        System.out.println("\n1) 'Estou pronto, professor!'");
        System.out.println("2) 'Ele é muito perigoso?'");
        System.out.println("3) 'O que eu preciso saber antes de ir?'");
        int escolha = lerOpcao(1, 3);
        if (escolha == 1) {
            System.out.println("Walter: Coragem é bom, mas prepare-se antes de partir.");
        } else if (escolha == 2) {
            System.out.println("Walter: Muito. Criaturas de fogo ficam ainda mais violentas quando feridas.");
        } else {
            System.out.println("Walter: Fogo teme água. Observe o inimigo e escolha cada magia com estratégia.");
        }

        System.out.println("\nWalter leva você ao pátio e conduz um treino rápido: a Maré Purificadora.");
        jogador.aumentarConhecimento(3);
        jogador.ganharVidaMaxima(30);
        jogador.evoluir("agua", 30, 10);
        jogador.ganharMoedas(40);
        jogador.garantirPocoes(5);
        conquista("MARÉ PURIFICADORA");
        descansar("antes de partir");
        pausa();
    }

    private static void entradaNaFloresta() {
        System.out.println("\nVocê atravessa o portão da escola e entra na floresta.");
        System.out.println("As folhas estão cinzentas e o ar cheira a cinza. Não há um único pássaro cantando.");
        System.out.println("Há sinais de corrupção por toda parte. Investigue antes de chegar ao centro da floresta.");
        pausa();
    }

    private static MissaoSecundaria novaMissaoFloresta() {
        return new MissaoSecundaria("Alba, curandeira da floresta", "Alba",
                "As raízes das árvores antigas secaram e precisam de ajuda para se recuperar.",
                "Água devolve a umidade às raízes, e Terra firma o solo ao redor delas.",
                "Usar Água para umedecer as raízes", "A água desce pelo solo e as raízes voltam a ficar úmidas.",
                "Usar Terra para firmar o solo", "A terra se acomoda em volta das raízes e as sustenta.",
                "As árvores respiram aliviadas. Leve isto como agradecimento.",
                jogador -> {
                    jogador.ganharMoedas(25);
                    jogador.adicionarPocao();
                    System.out.println("Você recebeu 1 Poção de Cura.");
                });
    }

    private static void hubDeRegiao(List<EtapaCampanha> etapas, EtapaCampanha chefe) {
        int opcaoStatus = etapas.size() + 1;
        int opcaoChefe = etapas.size() + 2;
        while (!chefe.isConcluida()) {
            System.out.println("\nO que você deseja fazer?");
            for (int i = 0; i < etapas.size(); i++) {
                System.out.println((i + 1) + ") " + etapas.get(i).rotulo());
            }
            System.out.println(opcaoStatus + ") Ver status e inventário");
            System.out.println(opcaoChefe + ") " + chefe.getTitulo());
            int escolha = lerOpcao(1, opcaoChefe);
            if (escolha == opcaoStatus) {
                jogador.mostraStatus();
            } else if (escolha == opcaoChefe) {
                chefe.executar();
            } else {
                etapas.get(escolha - 1).executar();
            }
        }
    }

    private static void desafioPlantasCorrompidas() {
        if (progresso.isPlantasPurificadas()) {
            System.out.println("As plantas desta área já foram purificadas.");
            return;
        }
        cabecalho("DESAFIO 1 — PLANTAS CORROMPIDAS");
        System.out.println("Você encontra plantas mágicas tomadas por uma energia desconhecida.");
        System.out.println("Escolher o elemento errado fortalece a corrupção e machuca você.");

        int erros = new DesafioElemental(sc, jogador, 12).executar(DesafiosElementais.plantasCorrompidas());

        progresso.registrarPlantasPurificadas();
        if (erros == 0) {
            System.out.println("\nA floresta inteira brilha. Você purificou tudo sem nenhum erro!");
            jogador.adicionarPocao();
            System.out.println("Um espírito da mata deixa uma Poção de Cura para você.");
        } else {
            System.out.println("\nA floresta respira outra vez, apesar dos " + erros + " erro(s) pelo caminho.");
        }
        jogador.ganharMoedas(20);
        jogador.aumentarConhecimento(1);
        descansar("à sombra de uma árvore purificada");
        conquista("PLANTAS PURIFICADAS");
        pausa();
    }

    private static void desafioGuardioesDaFloresta() {
        if (progresso.isLobosDerrotados()) {
            System.out.println("Os guardiões da floresta já foram libertados da corrupção.");
            return;
        }
        cabecalho("DESAFIO 2 — GUARDIÕES DA FLORESTA");
        System.out.println("Pegadas negras cruzam a trilha. Sombras se movem entre as árvores.");
        System.out.println("Os lobos guardiões da floresta estão corrompidos pela presença de Demonion!");
        pausa();

        System.out.println("Primeiro Lobo Corrompido:");
        new Batalha(jogador, LoboCorrompido::new, sc).executar();
        System.out.println("\nO lobo se dissolve, mas outro uivo responde ao longe...");
        pausa();

        System.out.println("Segundo Lobo Corrompido:");
        new Batalha(jogador, LoboCorrompido::new, sc).executar();

        progresso.registrarLobosDerrotados();
        System.out.println("\nO silêncio volta à trilha. Os guardiões estão livres.");
        jogador.ganharMoedas(25);
        jogador.aumentarConhecimento(1);
        descansar("na trilha");
        conquista("GUARDIÕES LIBERTADOS");
        pausa();
    }

    private static void confrontoDemonion() {
        if (!progresso.podeEnfrentarDemonion()) {
            System.out.println("\nUma barreira de chamas negras bloqueia o centro da floresta.");
            System.out.println("Walter: Você precisa purificar as plantas e libertar os guardiões antes de enfrentar Demonion.");
            return;
        }
        cabecalho("DESAFIO 3 — CONFRONTO COM DEMONION");
        System.out.println("No centro de uma clareira queimada, algo enorme se ergue em meio às chamas negras...");
        pausa();

        new Batalha(jogador, Demonion::new, sc).executar();
        progresso.registrarDemonionDerrotado();
        conquista("PURIFICADOR DA FLORESTA");
        System.out.println("Com Demonion derrotado, as chamas negras se apagam e uma brisa fresca percorre as árvores.");
        System.out.println("Um broto verde nasce das cinzas, e dele brota um frasco brilhante.");
        jogador.adicionarPocaoEspecial();
        System.out.println("RECOMPENSA: Poção da Floresta Renascida (+" + jogador.getCuraPocaoEspecial()
                + " de vida, durante batalhas).");
        pausa();
    }

    private static void introducaoRuinas() {
        cabecalho("CAPÍTULO 3 — RUÍNAS SOMBRIAS");
        System.out.println("Entre as cinzas, você encontra um fragmento de cristal que vibra com energia escura.");
        System.out.println("Professor Walter chega à clareira e examina o fragmento em silêncio.");
        System.out.println("Walter: Demonion não agia sozinho. Ele estava sendo controlado.");
        System.out.println("Walter: Existe uma criatura chamada MALIGNUS, que deseja absorver toda a energia mágica da Escola Arcana.");
        System.out.println("Walter: Ele estava aprisionado nas antigas ruínas, ao fim desta floresta. Alguém rompeu o selo que o mantinha preso.");
        System.out.println("Walter: Malignus é a origem de toda a corrupção.");
        System.out.println("\n1) 'Quem seria capaz de quebrar o selo?'");
        System.out.println("2) 'Eu vou até as ruínas.'");
        System.out.println("3) 'Podemos pedir ajuda aos outros professores?'");
        int escolha = lerOpcao(1, 3);
        if (escolha == 1) {
            System.out.println("Walter: Não sei. Mas quem fez isso queria que a escola caísse.");
        } else if (escolha == 2) {
            System.out.println("Walter: Eu sabia que você diria isso. Só você consegue enfrentá-lo agora.");
        } else {
            System.out.println("Walter: Não há tempo. O selo enfraquece a cada hora, e a energia da escola está em risco.");
        }
        System.out.println("Walter: Malignus domina o Raio. A Terra é o que o aterra. Leve tudo o que aprendeu.");

        System.out.println("\nWalter bate o cajado no chão e a terra responde: a Muralha de Pedra.");
        jogador.aumentarConhecimento(3);
        jogador.ganharVidaMaxima(30);
        jogador.evoluir("terra", 46, 14);
        jogador.ganharMoedas(60);
        jogador.garantirPocoes(6);
        conquista("MURALHA DE PEDRA");
        descansar("antes de partir");
        pausa();
    }

    private static void entradaNasRuinas() {
        System.out.println("\nVocê segue a trilha até as antigas ruínas.");
        System.out.println("Colunas rachadas cercam um círculo de pedra, e o selo quebrado ainda solta faíscas.");
        System.out.println("Um corredor de portas mágicas leva ao coração das ruínas.");
        pausa();
    }

    private static MissaoSecundaria novaMissaoRuinas() {
        return new MissaoSecundaria("Orin, o arquivista fantasma", "Orin",
                "As runas do selo estão apagadas. Preciso de ajuda para ler o que restou delas.",
                "Vento sopra a poeira das runas, e Água revela o que ficou escrito.",
                "Usar Vento para soprar a poeira", "A poeira se dissipa e as runas voltam a aparecer.",
                "Usar Água para revelar as inscrições", "A água escorre pelas pedras e destaca cada inscrição.",
                "Agora sei como o selo foi rompido por dentro. Leve este escudo.",
                jogador -> {
                    jogador.ganharMoedas(30);
                    jogador.adicionarEscudo();
                    System.out.println("Você recebeu 1 Escudo.");
                });
    }

    private static void desafioCorredorElemental() {
        if (progresso.isCorredorConcluido()) {
            System.out.println("O corredor já está aberto.");
            return;
        }
        cabecalho("DESAFIO 1 — CORREDOR ELEMENTAL");
        System.out.println("Três portas mágicas bloqueiam o caminho. Cada uma exige o elemento certo para abrir.");

        new DesafioElemental(sc, jogador, 0).executar(DesafiosElementais.corredorElemental());

        progresso.registrarCorredorConcluido();
        System.out.println("\nAs três portas se abrem e revelam uma grande câmara de pedra.");
        jogador.ganharMoedas(25);
        jogador.aumentarConhecimento(1);
        conquista("CORREDOR ELEMENTAL SUPERADO");
        pausa();
    }

    private static void desafioGuardiaoDasRuinas() {
        if (!progresso.podeEnfrentarSentinela()) {
            System.out.println("\nUma passagem selada impede o avanço. Atravesse o Corredor Elemental primeiro.");
            return;
        }
        if (progresso.isSentinelaDerrotada()) {
            System.out.println("A Sentinela Arcana já foi derrotada.");
            return;
        }
        cabecalho("DESAFIO 2 — GUARDIÃO DAS RUÍNAS");
        System.out.println("Na câmara, uma armadura de cristal e gelo desperta e bloqueia o caminho até Malignus.");
        pausa();

        new Batalha(jogador, SentinelaArcana::new, sc).executar();

        progresso.registrarSentinelaDerrotada();
        System.out.println("\nO caminho até o selo quebrado está livre.");
        jogador.ganharMoedas(30);
        jogador.aumentarConhecimento(1);
        descansar("na câmara silenciosa");
        conquista("GUARDIÃO DAS RUÍNAS DERROTADO");
        pausa();
    }

    private static void confrontoFinal() {
        if (!progresso.podeEnfrentarMalignus()) {
            System.out.println("\nAs sombras impedem você de chegar ao selo.");
            System.out.println("Walter: Supere o Corredor Elemental e derrote o Guardião das Ruínas antes de enfrentar Malignus.");
            return;
        }
        cabecalho("DESAFIO 3 — CONFRONTO FINAL");
        System.out.println("O céu escurece e um vulto gigante surge entre os raios.");
        pausa();

        new Batalha(jogador, Malignus::new, sc).executar();
        progresso.registrarMalignusDerrotado();
        conquista("FIM DE MALIGNUS");
        System.out.println("O selo das ruínas se refaz, e a magia da escola volta a pulsar tranquila.");
        pausa();
    }

    private static void feiraDeViagem(String local) {
        System.out.println("\nLia e Bento montaram uma pequena banca " + local + ".");
        boolean continuar = true;
        while (continuar) {
            System.out.println("\nMoedas: " + jogador.getMoedas() + " | Poções: " + jogador.getPocoes()
                    + " | Escudos: " + jogador.getEscudo());
            System.out.println("1) Conversar com Lia, comerciante");
            System.out.println("2) Conversar com Bento, ferreiro");
            System.out.println("3) Ver status e inventário");
            System.out.println("4) Seguir viagem");
            int escolha = lerOpcao(1, 4);
            if (escolha == 1) comerciante.conversar(sc, jogador);
            else if (escolha == 2) ferreiro.conversar(sc, jogador);
            else if (escolha == 3) jogador.mostraStatus();
            else continuar = false;
        }
    }

    private static void finalDoJogo() {
        cabecalho("FINAL — A FESTA DE VALE-LUME");

        System.out.println("Com Malignus derrotado, a corrupção desaparece pela terra e pelo ar.");
        System.out.println("Na floresta, as folhas voltam a ficar verdes, os rios correm limpos e os animais retornam às suas tocas.");
        System.out.println("Na Escola Arcana, as torres voltam a brilhar e a magia flui outra vez pelos corredores.");
        System.out.println("A Escola Arcana e a Floresta foram libertadas da corrupção.");
        pausa();

        System.out.println("Os cinco moradores chegam correndo.");
        System.out.println("Morador 1: Obrigado por salvar nossos jardins!");
        System.out.println("Morador 2: Você realmente aprendeu magia!");
        System.out.println("Morador 3: O jardim está lindo novamente!");
        System.out.println("Morador 4: Viva o aprendiz!");
        System.out.println("Morador 5: Temos um novo guardião!");

        System.out.println("\nProfessor Walter: Você chegou como pequeno aprendiz...");
        System.out.println("Professor Walter: ...e derrotou Boots, Demonion e Malignus para proteger esta escola.");
        System.out.println("Professor Walter: Mas lembre-se: alguém rompeu aquele selo, e essa pessoa ainda está lá fora.");

        conquista("GUARDIÃO DE VALE-LUME");
        jogador.mostraStatus();

        System.out.println("\n✨✨✨ PARABÉNS! ✨✨✨");
        System.out.println("Você salvou a Escola Arcana de Vale-Lume.");
        System.out.println("Ainda há muito para aprender...");
        System.out.println("\nObrigado por jogar!");
        System.out.println("RPG criado por JULIA 💜");
        System.out.println("Em breve: o mistério do selo rompido...");
    }

    private static void conquista(String texto) {
        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║          ★ CONQUISTA ★            ║");
        System.out.println("║ " + texto);
        System.out.println("╚════════════════════════════════════╝\n");
    }

    private static void cabecalho(String texto) {
        System.out.println("\n\n==================================================");
        System.out.println(texto);
        System.out.println("==================================================");
    }

    private static int lerOpcao(int minimo, int maximo) {
        while (true) {
            System.out.print("Escolha: ");
            String entrada = sc.nextLine();

            try {
                int opcao = Integer.parseInt(entrada.trim());
                if (opcao >= minimo && opcao <= maximo) {
                    return opcao;
                }
            } catch (NumberFormatException e) {
                // continua pedindo
            }

            System.out.println("Opção inválida. Escolha entre " + minimo + " e " + maximo + ".");
        }
    }

    private static void pausa() {
        System.out.println("\nPressione ENTER para continuar...");
        sc.nextLine();
    }
}
