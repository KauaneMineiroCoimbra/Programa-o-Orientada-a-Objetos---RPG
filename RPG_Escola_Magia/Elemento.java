public enum Elemento {
    AGUA("Água", "agua"),
    FOGO("Fogo", "fogo"),
    TERRA("Terra", "terra"),
    VENTO("Vento", "vento"),
    GELO("Gelo", "gelo"),
    RAIO("Raio", "raio");

    private final String nome;
    private final String chave;

    Elemento(String nome, String chave) {
        this.nome = nome;
        this.chave = chave;
    }

    public String getNome() {
        return nome;
    }

    public String getChave() {
        return chave;
    }

    public static Elemento deChave(String chave) {
        for (Elemento e : values()) {
            if (e.chave.equals(chave)) {
                return e;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return nome;
    }
}
