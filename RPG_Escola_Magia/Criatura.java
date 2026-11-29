import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public abstract class Criatura {
    private String nome;
    private int vida;
    private int vidaMaxima;
    private List<Efeito> efeitos = new ArrayList<>();

    public Criatura(String nome, int vida) {
        this.nome = nome;
        this.vida = vida;
        this.vidaMaxima = vida;
    }

    public String getNome() {
        return nome;
    }

    public int getVida() {
        return vida;
    }

    public int getVidaMaxima() {
        return vidaMaxima;
    }

    public Elemento getElemento() {
        return null;
    }

    public abstract void fazAtaque(Criatura criatura);
    public abstract void fraseApresentacao();
    public abstract void fraseMorte();

    public void tomaDano(int dano) {
        vida -= dano;
        if (vida < 0) {
            vida = 0;
        }
        System.out.println(nome + " recebeu " + dano + " de dano.");
    }

    public void tomaDanoElemental(int danoBase, Elemento elementoAtaque) {
        if (elementoAtaque == null || getElemento() == null) {
            tomaDano(danoBase);
            return;
        }
        ResultadoElemental resultado = RelacaoElemental.avaliar(elementoAtaque, getElemento());
        int danoFinal = RelacaoElemental.calcularDano(danoBase, resultado);
        System.out.println(RelacaoElemental.mensagem(resultado, elementoAtaque));
        tomaDano(danoFinal);
    }

    public void tomaDanoContinuo(int dano, String origem) {
        vida -= dano;
        if (vida < 0) {
            vida = 0;
        }
        System.out.println(nome + " sofreu " + dano + " de dano de " + origem + ".");
    }

    public void aplicarEfeito(Efeito novo) {
        Iterator<Efeito> it = efeitos.iterator();
        while (it.hasNext()) {
            if (it.next().getNome().equals(novo.getNome())) {
                it.remove();
            }
        }
        efeitos.add(novo);
        System.out.println("Efeito aplicado em " + nome + ": " + novo.getDescricao() + ".");
    }

    public boolean temEfeito(String nomeEfeito) {
        for (Efeito e : efeitos) {
            if (e.getNome().equals(nomeEfeito)) {
                return true;
            }
        }
        return false;
    }

    public int modificarDanoCausado(int dano) {
        for (Efeito e : efeitos) {
            dano = e.aoAtacar(dano);
        }
        removerEfeitosExpirados();
        return dano;
    }

    public void finalizarTurno() {
        for (Efeito e : new ArrayList<>(efeitos)) {
            e.aoFinalDoTurno(this);
        }
        removerEfeitosExpirados();
    }

    public void limparEfeitos() {
        efeitos.clear();
    }

    public void mostraEfeitos() {
        if (efeitos.isEmpty()) {
            return;
        }
        StringBuilder sb = new StringBuilder("Efeitos ativos em " + nome + ": ");
        for (int i = 0; i < efeitos.size(); i++) {
            if (i > 0) {
                sb.append("; ");
            }
            sb.append(efeitos.get(i).getDescricao());
        }
        System.out.println(sb);
    }

    private void removerEfeitosExpirados() {
        Iterator<Efeito> it = efeitos.iterator();
        while (it.hasNext()) {
            Efeito e = it.next();
            if (e.expirou()) {
                it.remove();
                System.out.println("O efeito " + e.getNome() + " em " + nome + " terminou.");
            }
        }
    }

    public void aumentarVidaMaxima(int quantidade) {
        vidaMaxima += quantidade;
        vida += quantidade;
    }

    public void cura(int quantidade) {
        vida += quantidade;
        if (vida > vidaMaxima) {
            vida = vidaMaxima;
        }
    }

    public boolean estaVivo() {
        return vida > 0;
    }

    public void mostraVida() {
        System.out.println(nome + " - Vida: " + vida + "/" + vidaMaxima);
    }

    public void restauraVida() {
        vida = vidaMaxima;
        efeitos.clear();
    }
}
