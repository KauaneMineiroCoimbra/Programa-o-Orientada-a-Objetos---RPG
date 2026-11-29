public class Queimadura extends Efeito {
    private final int danoPorTurno;

    public Queimadura(int danoPorTurno, int turnos) {
        super("Queimadura", turnos);
        this.danoPorTurno = danoPorTurno;
    }

    @Override
    public String getDescricao() {
        return getNome() + " (" + danoPorTurno + " de dano por turno, " + getDuracao()
                + (getDuracao() == 1 ? " turno restante)" : " turnos restantes)");
    }

    @Override
    public void aoFinalDoTurno(Criatura alvo) {
        alvo.tomaDanoContinuo(danoPorTurno, getNome());
        reduzirDuracao();
    }
}
