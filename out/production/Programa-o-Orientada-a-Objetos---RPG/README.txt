RPG ESCOLA ARCANA DE VALE-LUME
Criado por Julia

COMO EXECUTAR
1. Coloque todos os arquivos .java na mesma pasta.
2. Abra a pasta no IntelliJ, VS Code ou NetBeans.
3. Execute a classe Jogo.java.

IDEIA DO PROJETO
O jogador é um aprendiz de feiticeiro que chega à Escola Arcana de Vale-Lume.
O Professor Walter ensina quatro elementos, usando comandos simples:
>>  <<  ^^

O jogo possui:
- nome personalizado do jogador;
- nível de conhecimento mágico;
- vida;
- quatro magias;
- treino para aumentar os poderes;
- diálogos com 3 escolhas;
- livro sobre as pragas do jardim;
- cinco moradores para ajudar;
- conquistas com estrelas;
- campanha em três regiões com progressão sequencial: Escola Arcana de Vale-Lume, Floresta Corrompida e Ruínas Sombrias;
- Teste dos Elementos, Plantas Corrompidas e Corredor Elemental (desafios de vantagens e fraquezas);
- batalhas: Boots, Lobos Corrompidos, Demonion (Fogo, fúria aos 50%), Sentinela Arcana e Malignus (Raio, duas fases);
- missões opcionais (Téo, Alba e Orin) e Poção da Floresta Renascida como recompensa de Demonion;
- sistema elemental com vantagens e resistências;
- possibilidade de tentar a batalha novamente sem perder o progresso;
- final com comemoração e mensagem de Julia.

O jogo foi mantido com conceitos de Java de nível iniciante:
classes, herança, atributos, métodos, if/else, while, for, Scanner,
objetos, polimorfismo simples e entrada do usuário.

ESTRUTURA DAS BATALHAS
- Batalha: turnos, magias, poções, efeitos, vitória e derrota (reutilizada pelos três chefes).
- Inimigo e subclasses: cada inimigo controla seus ataques e mecânicas (fúria, fases, drenagem).
- Jogo: controla a campanha por regiões (faseEscola, faseFloresta, faseRuinas).
- ProgressoCampanha: libera cada fase e cada chefe somente após os requisitos.
- DesafioElemental, SituacaoElemental e DesafiosElementais: desafios interativos baseados em RelacaoElemental.
- EtapaCampanha: item de menu de cada região (desafios, missão opcional e chefe).

TESTES (compilar todos os .java e executar):
TesteSistemaElemental, TesteInimigos, TesteBatalhas, TesteCampanha e TesteJogoCompleto.

DURAÇÃO
A duração é planejada para uma sessão de aproximadamente 30-40 minutos
dependendo da velocidade de leitura, escolhas e prática do jogador.
