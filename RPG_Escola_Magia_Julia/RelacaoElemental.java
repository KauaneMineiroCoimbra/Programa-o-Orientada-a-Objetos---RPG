public final class RelacaoElemental {

    private RelacaoElemental() {
    }

    public static Elemento vantagemContra(Elemento atacante) {
        switch (atacante) {
            case AGUA:  return Elemento.FOGO;
            case FOGO:  return Elemento.GELO;
            case GELO:  return Elemento.VENTO;
            case VENTO: return Elemento.TERRA;
            case TERRA: return Elemento.RAIO;
            case RAIO:  return Elemento.AGUA;
            default:    return null;
        }
    }

    public static Elemento fraquezaDe(Elemento alvo) {
        for (Elemento e : Elemento.values()) {
            if (vantagemContra(e) == alvo) {
                return e;
            }
        }
        return null;
    }

    public static ResultadoElemental avaliar(Elemento atacante, Elemento alvo) {
        if (atacante == null || alvo == null) {
            return ResultadoElemental.NORMAL;
        }
        if (atacante == alvo) {
            return ResultadoElemental.RESISTENCIA;
        }
        if (vantagemContra(atacante) == alvo) {
            return ResultadoElemental.VANTAGEM;
        }
        return ResultadoElemental.NORMAL;
    }

    public static int calcularDano(int danoBase, ResultadoElemental resultado) {
        if (danoBase <= 0) {
            return 0;
        }
        int danoFinal = (int) Math.round(danoBase * resultado.getMultiplicador());
        return Math.max(1, danoFinal);
    }

    public static String mensagem(ResultadoElemental resultado, Elemento atacante) {
        switch (resultado) {
            case VANTAGEM:
                return "Ataque superefetivo! O inimigo é vulnerável a " + atacante.getNome() + "!";
            case RESISTENCIA:
                return "O inimigo resistiu ao ataque de " + atacante.getNome() + "!";
            default:
                return "O ataque causou dano normal.";
        }
    }
}
