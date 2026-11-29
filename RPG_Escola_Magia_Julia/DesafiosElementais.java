import java.util.Arrays;
import java.util.List;

public final class DesafiosElementais {

    private DesafiosElementais() {
    }

    public static List<SituacaoElemental> testeDosElementos() {
        return Arrays.asList(
            new SituacaoElemental(
                "Walter: Uma planta está pegando fogo no canteiro.",
                Elemento.FOGO,
                "A água apaga as chamas e a planta respira aliviada.",
                "As chamas só crescem com essa magia."),
            new SituacaoElemental(
                "Walter: Uma pedra enorme bloqueia o caminho do pátio.",
                Elemento.TERRA,
                "Uma rajada de vento desgasta a pedra até ela se desfazer em areia.",
                "A pedra nem se move."),
            new SituacaoElemental(
                "Walter: Uma criatura está cercada por uma bolha de água.",
                Elemento.AGUA,
                "Faíscas correm pela água e quebram a bolha sem ferir a criatura.",
                "A bolha continua firme ao redor da criatura."));
    }

    public static List<SituacaoElemental> plantasCorrompidas() {
        return Arrays.asList(
            new SituacaoElemental(
                "Uma videira cuja seiva queima como brasa negra se enrosca nas árvores. Ela é de Fogo.",
                Elemento.FOGO,
                "A Água lava a corrupção e a videira volta a ficar verde.",
                "A videira se agita e solta fagulhas negras que ferem você."),
            new SituacaoElemental(
                "Uma flor coberta de cristais de gelo escuros congela o chão ao redor. Ela é de Gelo.",
                Elemento.GELO,
                "O Fogo derrete o gelo negro e a flor se abre sob o calor suave.",
                "A flor lança estilhaços de gelo na sua direção."),
            new SituacaoElemental(
                "Um arbusto de espinhos de pedra bloqueia a trilha e rola pedregulhos. Ele é de Terra.",
                Elemento.TERRA,
                "O Vento esfarela as espinhas de pedra e a trilha se abre.",
                "Os pedregulhos rolam e atingem você."),
            new SituacaoElemental(
                "Uma orquídea cheia de faíscas negras estala entre as raízes. Ela é de Raio.",
                Elemento.RAIO,
                "A Terra aterra a energia e a orquídea se acalma.",
                "Uma descarga elétrica passa pelo seu corpo."));
    }

    public static List<SituacaoElemental> corredorElemental() {
        return Arrays.asList(
            new SituacaoElemental(
                "Primeira porta: uma porta congelada, coberta de gelo mágico.",
                Elemento.GELO,
                "O Fogo derrete o gelo e a porta se abre com um rangido.",
                "Nada acontece. A porta continua selada."),
            new SituacaoElemental(
                "Segunda porta: uma barreira elétrica crepita de lado a lado do corredor.",
                Elemento.RAIO,
                "A Terra aterra as descargas e a barreira se desfaz.",
                "A barreira estala, mas não cede."),
            new SituacaoElemental(
                "Terceira porta: uma formação rochosa tapa a passagem.",
                Elemento.TERRA,
                "O Vento desgasta a rocha até a passagem se abrir.",
                "A rocha permanece intacta."));
    }
}
