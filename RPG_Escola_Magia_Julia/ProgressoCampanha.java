public class ProgressoCampanha {
    private boolean bootsDerrotado;
    private boolean plantasPurificadas;
    private boolean lobosDerrotados;
    private boolean demonionDerrotado;
    private boolean corredorConcluido;
    private boolean sentinelaDerrotada;
    private boolean malignusDerrotado;

    public boolean isBootsDerrotado() { return bootsDerrotado; }
    public boolean isPlantasPurificadas() { return plantasPurificadas; }
    public boolean isLobosDerrotados() { return lobosDerrotados; }
    public boolean isDemonionDerrotado() { return demonionDerrotado; }
    public boolean isCorredorConcluido() { return corredorConcluido; }
    public boolean isSentinelaDerrotada() { return sentinelaDerrotada; }
    public boolean isMalignusDerrotado() { return malignusDerrotado; }

    public void registrarBootsDerrotado() { bootsDerrotado = true; }

    public void registrarPlantasPurificadas() {
        if (podeEntrarNaFloresta()) plantasPurificadas = true;
    }

    public void registrarLobosDerrotados() {
        if (podeEntrarNaFloresta()) lobosDerrotados = true;
    }

    public void registrarDemonionDerrotado() {
        if (podeEnfrentarDemonion()) demonionDerrotado = true;
    }

    public void registrarCorredorConcluido() {
        if (podeEntrarNasRuinas()) corredorConcluido = true;
    }

    public void registrarSentinelaDerrotada() {
        if (podeEnfrentarSentinela()) sentinelaDerrotada = true;
    }

    public void registrarMalignusDerrotado() {
        if (podeEnfrentarMalignus()) malignusDerrotado = true;
    }

    public boolean podeEntrarNaFloresta() {
        return bootsDerrotado;
    }

    public boolean podeEnfrentarDemonion() {
        return podeEntrarNaFloresta() && plantasPurificadas && lobosDerrotados;
    }

    public boolean podeEntrarNasRuinas() {
        return demonionDerrotado;
    }

    public boolean podeEnfrentarSentinela() {
        return podeEntrarNasRuinas() && corredorConcluido;
    }

    public boolean podeEnfrentarMalignus() {
        return podeEnfrentarSentinela() && sentinelaDerrotada;
    }

    public boolean campanhaConcluida() {
        return malignusDerrotado;
    }
}
