import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PilotoAutomatico extends InputStream {
    public static class FimDoRoteiro extends RuntimeException {
        public FimDoRoteiro() {
            super("O roteiro de entradas terminou");
        }
    }

    private final StringBuilder saida;
    private final String nomeJogador;
    private final String elementoFixo;
    private final boolean reativo;
    private final Deque<String> roteiro = new ArrayDeque<>();
    private byte[] atual = new byte[0];
    private int pos = 0;
    public int chanceAcerto = 100;  // % de comandos certos

    public PilotoAutomatico(StringBuilder saida, String nomeJogador, String elementoFixo, boolean reativo, String... roteiro) {
        this.saida = saida;
        this.nomeJogador = nomeJogador;
        this.elementoFixo = elementoFixo;
        this.reativo = reativo;
        for (String linha : roteiro) {
            this.roteiro.add(linha);
        }
    }

    public static PrintStream capturar(StringBuilder destino, PrintStream espelho) {
        try {
            return new PrintStream(new ByteArrayOutputStream() {
                @Override
                public synchronized void write(int b) {
                    write(new byte[]{(byte) b}, 0, 1);
                }

                @Override
                public synchronized void write(byte[] b, int off, int len) {
                    String texto = new String(b, off, len, StandardCharsets.UTF_8);
                    destino.append(texto);
                    if (espelho != null) {
                        espelho.print(texto);
                    }
                }
            }, true, "UTF-8");
        } catch (java.io.UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int read() {
        byte[] um = new byte[1];
        int n = read(um, 0, 1);
        return n < 0 ? -1 : um[0] & 0xff;
    }

    @Override
    public int read(byte[] destino, int inicio, int tamanho) {
        if (pos >= atual.length) {
            String linha = !roteiro.isEmpty() ? roteiro.poll() : decidir();
            atual = (linha + "\n").getBytes(StandardCharsets.UTF_8);
            pos = 0;
        }
        int n = Math.min(tamanho, atual.length - pos);
        System.arraycopy(atual, pos, destino, inicio, n);
        pos += n;
        return n;
    }

    private static String ultimo(String regex, String texto, int grupo) {
        Matcher m = Pattern.compile(regex).matcher(texto);
        String resultado = null;
        while (m.find()) {
            resultado = m.group(grupo);
        }
        return resultado;
    }

    private String decidir() {
        if (!reativo) {
            throw new FimDoRoteiro();
        }
        String s = saida.toString();
        String cauda = s.substring(Math.max(0, s.length() - 1500));

        if (s.endsWith("Comando: ")) {
            if (Math.random() * 100 >= chanceAcerto) {
                return "x";  // erra o comando de propósito
            }
            switch (ultimo("comando mágico para (\\w+):", s, 1).toLowerCase()) {
                case "agua": case "vento": return ">>";
                case "fogo": return "^^";
                case "terra": return "<<";
                case "gelo": return "vv";
                default: return "**";
            }
        }
        if (s.endsWith("continuar...\n")) {
            return "";
        }
        if (s.endsWith("Escolha: ") && respondendoDesafioElemental(s)) {
            return String.valueOf(errosNaSituacaoAtual(s) + 1);
        }
        if (s.endsWith("Escolha: ") && respondendoHubDeRegiao(s)) {
            return proximaEtapaDoHub(s);
        }
        if (s.endsWith("Escolha: ")) {
            int menu = cauda.lastIndexOf("Escolha sua estratégia:");
            if (menu >= 0 && menu > cauda.lastIndexOf("Opção inválida") && menu > cauda.lastIndexOf("Você foi derrotado")) {
                return estrategia(s);
            }
            return cauda.contains("4) Seguir viagem") ? "4" : "1";
        }
        throw new IllegalStateException("Sem decisão para: " + cauda);
    }

    private static boolean respondendoDesafioElemental(String s) {
        int pergunta = s.lastIndexOf(DesafioElemental.PERGUNTA);
        return pergunta >= 0 && s.indexOf("Escolha: ", pergunta) == s.length() - "Escolha: ".length();
    }

    private static boolean respondendoHubDeRegiao(String s) {
        int hub = s.lastIndexOf("O que você deseja fazer?");
        return hub >= 0 && s.indexOf("Escolha: ", hub) == s.length() - "Escolha: ".length();
    }

    private static String proximaEtapaDoHub(String s) {
        String menu = s.substring(s.lastIndexOf("O que você deseja fazer?"));
        Matcher m = Pattern.compile("(?m)^(\\d+)\\) (.*)$").matcher(menu);
        while (m.find()) {
            String texto = m.group(2);
            if (!texto.contains("[concluído]") && !texto.contains("(opcional)") && !texto.startsWith("Ver status")) {
                return m.group(1);
            }
        }
        throw new IllegalStateException("Menu de região sem etapa pendente: " + menu);
    }

    private static int errosNaSituacaoAtual(String s) {
        String desdeSituacao = s.substring(s.lastIndexOf("--- " + DesafioElemental.MARCA_SITUACAO));
        int erros = 0;
        int i = 0;
        while ((i = desdeSituacao.indexOf(DesafioElemental.MARCA_ERRO, i)) >= 0) {
            erros++;
            i += DesafioElemental.MARCA_ERRO.length();
        }
        return erros;
    }

    private String estrategia(String s) {
        String pocoes = ultimo("— (\\d+) disponível", s, 1);
        String vida = ultimo(Pattern.quote(nomeJogador) + " - Vida: (\\d+)/(\\d+)", s, 1);
        String maxima = ultimo(Pattern.quote(nomeJogador) + " - Vida: (\\d+)/(\\d+)", s, 2);
        if (pocoes != null && Integer.parseInt(pocoes) > 0
                && Integer.parseInt(vida) < Integer.parseInt(maxima) * 0.45) {
            return "8";
        }
        String elemento = elementoFixo != null ? elementoFixo : ultimo("Fraqueza: (\\S+)", s, 1);
        switch (elemento) {
            case "Água": return "1";
            case "Fogo": return "2";
            case "Terra": return "3";
            case "Vento": return "4";
            case "Gelo": return "5";
            default: return "6";
        }
    }
}
