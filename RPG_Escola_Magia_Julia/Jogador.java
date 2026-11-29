import java.util.Scanner;

public class Jogador extends Criatura {
    private static final int VIDA_POR_NIVEL = 8;
    private static final int CURA_MINIMA_POCAO = 45;
    private static final int PERCENTUAL_CURA_POCAO = 40;
    private static final int CURA_MINIMA_POCAO_ESPECIAL = 100;
    private static final int PERCENTUAL_CURA_POCAO_ESPECIAL = 75;

    private int nivelConhecimento = 1;
    private int poderAgua = 10;
    private int poderFogo = 0;
    private int poderTerra = 0;
    private int poderVento = 0;
    private int poderGelo = 0;
    private int poderRaio = 0;
    private int moradoresAjudados = 0;
    private int moedas = 60;
    private int pocoes = 1;
    private int pocoesEspeciais = 0;
    private int escudo = 0;
    private boolean amuleto = false;

    public Jogador(String nome) {
        super(nome, 120);
    }

    public int getNivelConhecimento() {
        return nivelConhecimento;
    }

    public int getMoradoresAjudados() {
        return moradoresAjudados;
    }

    public int getMoedas() { return moedas; }
    public int getPocoes() { return pocoes; }
    public int getPocoesEspeciais() { return pocoesEspeciais; }
    public int getEscudo() { return escudo; }
    public boolean temAmuleto() { return amuleto; }

    public boolean gastarMoedas(int valor) {
        if (valor < 0 || moedas < valor) return false;
        moedas -= valor;
        return true;
    }

    public void ganharMoedas(int valor) {
        moedas += Math.max(0, valor);
        System.out.println("Você recebeu " + valor + " moedas. Saldo: " + moedas + ".");
    }

    public void adicionarPocao() { pocoes++; }
    public void adicionarEscudo() { escudo++; }
    public void adicionarAmuleto() { amuleto = true; }
    public boolean consumirPocao() {
        if (pocoes <= 0) return false;
        pocoes--;
        return true;
    }
    public void removerEscudo() { if (escudo > 0) escudo--; }

    public void adicionarPocaoEspecial() { pocoesEspeciais++; }
    public boolean consumirPocaoEspecial() {
        if (pocoesEspeciais <= 0) return false;
        pocoesEspeciais--;
        return true;
    }

    public void adicionarPocoes(int quantidade) { pocoes += Math.max(0, quantidade); }

    public void ganharVidaMaxima(int quantidade) {
        aumentarVidaMaxima(quantidade);
        System.out.println("Sua vida máxima aumentou em " + quantidade + ": " + getVidaMaxima() + ".");
    }

    public void garantirPocoes(int minimo) {
        if (pocoes < minimo) {
            System.out.println("Você recebeu " + (minimo - pocoes) + " poção(ões) de cura. Total: " + minimo + ".");
            pocoes = minimo;
        }
    }

    public void restaurarItens(int pocoes, int escudo, boolean amuleto) {
        this.pocoes = pocoes;
        this.escudo = escudo;
        this.amuleto = amuleto;
    }

    public void restaurarItens(int pocoes, int pocoesEspeciais, int escudo, boolean amuleto) {
        restaurarItens(pocoes, escudo, amuleto);
        this.pocoesEspeciais = pocoesEspeciais;
    }

    public int getCuraPocao() {
        return Math.max(CURA_MINIMA_POCAO, getVidaMaxima() * PERCENTUAL_CURA_POCAO / 100);
    }

    public int getCuraPocaoEspecial() {
        return Math.max(CURA_MINIMA_POCAO_ESPECIAL, getVidaMaxima() * PERCENTUAL_CURA_POCAO_ESPECIAL / 100);
    }

    public void usarPocaoEspecial() {
        if (!consumirPocaoEspecial()) {
            System.out.println("Você não tem poções especiais.");
            return;
        }
        int antes = getVida();
        cura(getCuraPocaoEspecial());
        System.out.println("A Poção da Floresta Renascida restaurou " + (getVida() - antes) + " pontos de vida.");
        mostraVida();
    }

    public void usarPocao() {
        if (!consumirPocao()) {
            System.out.println("Você não tem poções.");
            return;
        }
        int antes = getVida();
        cura(getCuraPocao());
        System.out.println("A Poção de Cura restaurou " + (getVida() - antes) + " pontos de vida.");
        mostraVida();
    }

    @Override
    public void tomaDano(int dano) {
        if (amuleto) {
            dano = Math.max(0, dano - 30);
            amuleto = false;
            System.out.println("O Amuleto do Jardim brilhou e reduziu o dano!");
        }
        if (escudo > 0) {
            dano = Math.max(0, dano - 20);
            escudo--;
            System.out.println("Seu escudo absorveu parte do ataque!");
        }
        super.tomaDano(dano);
    }

    public void ajudouMorador() {
        moradoresAjudados++;
        aumentarConhecimento(1);
    }

    public void aumentarConhecimento(int quantidade) {
        nivelConhecimento += quantidade;
        aumentarVidaMaxima(VIDA_POR_NIVEL * quantidade);
        System.out.println("★ Seu conhecimento mágico aumentou para nível " + nivelConhecimento
                + "! Vida máxima: " + getVidaMaxima() + ".");
    }

    public void evoluir(String elementoFoco, int bonusFoco, int bonusGeral) {
        String[] chaves = {"agua", "fogo", "terra", "vento", "gelo", "raio"};
        for (String chave : chaves) {
            int bonus = chave.equals(elementoFoco) ? bonusFoco : bonusGeral;
            if (poder(chave) > 0) {
                definirPoder(chave, poder(chave) + bonus);
            }
        }
        System.out.println("Seus poderes evoluíram! Poder de " + Elemento.deChave(elementoFoco).getNome()
                + ": " + poder(elementoFoco) + " | demais elementos: +" + bonusGeral + ".");
    }

    private void definirPoder(String elemento, int valor) {
        if (elemento.equals("agua")) poderAgua = valor;
        else if (elemento.equals("fogo")) poderFogo = valor;
        else if (elemento.equals("terra")) poderTerra = valor;
        else if (elemento.equals("vento")) poderVento = valor;
        else if (elemento.equals("gelo")) poderGelo = valor;
        else if (elemento.equals("raio")) poderRaio = valor;
    }

    public boolean magiaDesbloqueada(String elemento) {
        return poder(elemento) > 0;
    }

    public void desbloquear(String elemento) {
        // Se já está desbloqueada, não volta para o poder inicial.
        if (magiaDesbloqueada(elemento)) {
            return;
        }
        if (elemento.equals("fogo")) {
            poderFogo = 18;
        } else if (elemento.equals("terra")) {
            poderTerra = 24;
        } else if (elemento.equals("vento")) {
            poderVento = 30;
        } else if (elemento.equals("gelo")) {
            poderGelo = 27;
        } else if (elemento.equals("raio")) {
            poderRaio = 34;
        }
    }

    public void praticar(String elemento) {
        if (elemento.equals("agua")) {
            poderAgua += 4;
            System.out.println("A água dança ao redor de suas mãos!");
            System.out.println("Poder da Água: " + poderAgua);
        } else if (elemento.equals("fogo") && poderFogo > 0) {
            poderFogo += 4;
            System.out.println("A chama fica mais firme!");
            System.out.println("Poder do Fogo: " + poderFogo);
        } else if (elemento.equals("terra") && poderTerra > 0) {
            poderTerra += 4;
            System.out.println("O chão responde ao seu chamado!");
            System.out.println("Poder da Terra: " + poderTerra);
        } else if (elemento.equals("vento") && poderVento > 0) {
            poderVento += 4;
            System.out.println("O vento gira em volta do cajado!");
            System.out.println("Poder do Vento: " + poderVento);
        } else if (elemento.equals("gelo") && poderGelo > 0) {
            poderGelo += 4;
            System.out.println("Cristais de gelo brilham no ar! Poder do Gelo: " + poderGelo);
        } else if (elemento.equals("raio") && poderRaio > 0) {
            poderRaio += 4;
            System.out.println("Faíscas dançam no cajado! Poder do Raio: " + poderRaio);
        }
    }

    public void mostraStatus() {
        System.out.println("\n========== LIVRO DO APRENDIZ ==========");
        mostraVida();
        System.out.println("Aprendiz: " + getNome());
        System.out.println("Nível de conhecimento: " + nivelConhecimento);
        System.out.println("Água: " + poderAgua);
        System.out.println("Fogo: " + (poderFogo == 0 ? "bloqueado" : poderFogo));
        System.out.println("Terra: " + (poderTerra == 0 ? "bloqueado" : poderTerra));
        System.out.println("Vento: " + (poderVento == 0 ? "bloqueado" : poderVento));
        System.out.println("Gelo: " + (poderGelo == 0 ? "bloqueado" : poderGelo));
        System.out.println("Raio: " + (poderRaio == 0 ? "bloqueado" : poderRaio));
        System.out.println("Moradores ajudados: " + moradoresAjudados + "/5");
        System.out.println("Moedas: " + moedas + " | Poções: " + pocoes + " | Escudos: " + escudo);
        if (pocoesEspeciais > 0) {
            System.out.println("Poções da Floresta Renascida: " + pocoesEspeciais);
        }
        System.out.println("Amuleto do Jardim: " + (amuleto ? "sim" : "não"));
        System.out.println("========================================");
    }

    private int poder(String elemento) {
        if (elemento.equals("agua")) return poderAgua;
        if (elemento.equals("fogo")) return poderFogo;
        if (elemento.equals("terra")) return poderTerra;
        if (elemento.equals("vento")) return poderVento;
        if (elemento.equals("gelo")) return poderGelo;
        if (elemento.equals("raio")) return poderRaio;
        return 0;
    }

    public boolean lancarMagia(String elemento, Inimigo inimigo, Scanner sc) {
        int dano = poder(elemento);
        if (dano <= 0) {
            System.out.println("Essa magia ainda está bloqueada.");
            return false;
        }

        System.out.println("\nEscolha o comando mágico para " + elemento.toUpperCase() + ":");
        System.out.println("Comandos conhecidos: >>   <<   ^^   vv   **");
        System.out.print("Comando: ");
        String comando = sc.nextLine().trim();

        boolean acertou = false;

        if (elemento.equals("agua") && comando.equals(">>")) acertou = true;
        if (elemento.equals("fogo") && comando.equals("^^")) acertou = true;
        if (elemento.equals("terra") && comando.equals("<<")) acertou = true;
        if (elemento.equals("vento") && comando.equals(">>")) acertou = true;
        if (elemento.equals("gelo") && comando.equals("vv")) acertou = true;
        if (elemento.equals("raio") && comando.equals("**")) acertou = true;

        Elemento elementoMagia = Elemento.deChave(elemento);

        if (acertou) {
            System.out.println("✨ FEITIÇO CONJURADO! ✨");
            inimigo.tomaDanoElemental(modificarDanoCausado(dano), elementoMagia);
        } else {
            System.out.println("O comando saiu torto! O feitiço perdeu força.");
            inimigo.tomaDanoElemental(modificarDanoCausado(Math.max(5, dano / 3)), elementoMagia);
        }
        return acertou;
    }

    @Override
    public void fazAtaque(Criatura criatura) {
        criatura.tomaDanoElemental(modificarDanoCausado(poderAgua), Elemento.AGUA);
    }

    @Override
    public void fraseApresentacao() {
        System.out.println("Eu ainda sou um pequeno aprendiz, mas vou aprender!");
    }

    @Override
    public void fraseMorte() {
        System.out.println("Meu livro de magia caiu no chão...");
    }
}
