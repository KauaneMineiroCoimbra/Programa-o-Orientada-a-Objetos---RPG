# RPG Escola Arcana de Vale-Lume

Projeto acadêmico em **Java** para praticar **Programação Orientada a Objetos**.
Você é um aprendiz de feiticeiro na Escola Arcana de Vale-Lume e precisa aprender magia, ajudar os moradores e proteger a escola de três grandes ameaças. O jogo roda inteiramente pelo **terminal**.

Criado por Julia.

# Grupo 4 - Barbara Silva de Oliveira, Camily Quintino Ramos, Davi Teixeira da Silva, Julia Beatriz Xavier Ferreira, Kauane Mineiro Coimbra.

## Como executar

1. Tenha o JDK instalado (o projeto está configurado para o IntelliJ IDEA).
2. Abra a pasta do projeto e execute a classe `Menu` (`RPG_Escola_Magia/Menu.java`).

Pelo terminal, dentro da pasta `RPG_Escola_Magia`:

```
javac -encoding UTF-8 *.java
java Menu
```

Para ir direto à aventura, sem o menu, execute `Jogo`.

## Menu principal

1. **Jogar a aventura**: escolha a dificuldade (Fácil, Normal ou Difícil) e jogue a campanha.
2. **Simulação automática**: um robô joga a campanha; é possível assistir a uma partida ou comparar os níveis de dificuldade (10 partidas cada).
3. **Ver ranking**: pontos, vitórias e derrotas, salvos em `ranking.txt`.
4. **Ver histórico das batalhas**: jogadas salvas em `historico.txt`.
5. **Sair**.

## A campanha

A história é dividida em três regiões. Cada uma só é liberada depois de cumprir a anterior.

### Fase 1: Escola Arcana de Vale-Lume
Chegada à escola, aulas de magia (Água, Fogo, Terra e Vento), treino livre, feira com Lia, Bento e Mira, missões com cinco moradores, **Teste dos Elementos** e a batalha contra **Boots**.

### Fase 2: Floresta Corrompida
Plantas Corrompidas (desafio elemental), missão opcional com a curandeira Alba, **Guardiões da Floresta** (Lobos Corrompidos) e o confronto com **Demonion**. A recompensa é a **Poção da Floresta Renascida**, que cura mais que a poção comum.

### Fase 3: Ruínas Sombrias
**Corredor Elemental** (portas mágicas), missão opcional com o arquivista Orin, **Guardião das Ruínas** (Sentinela Arcana) e a batalha final contra **Malignus**. Depois da vitória, a escola e a floresta são libertadas.

## Magias e comandos

| Elemento | Comando |
|---|---|
| Água | `>>` |
| Fogo | `^^` |
| Terra | `<<` |
| Vento | `>>` |
| Gelo | `vv` (desbloqueado na missão do Téo) |
| Raio | `**` (desbloqueado com o elixir da Mira) |

Errar o comando enfraquece o feitiço. Treinar aumenta o poder de cada magia.

## Sistema elemental

Cada elemento tem vantagem sobre outro:

**Água > Fogo > Gelo > Vento > Terra > Raio > Água**

| Situação | Multiplicador |
|---|---|
| Vantagem | 1,5x o dano |
| Mesmo elemento (resistência) | 0,5x o dano |
| Sem relação | 1x o dano |

O terminal informa o resultado: ataque superefetivo, resistência ou dano normal. A regra vale para as magias do jogador e para os ataques dos inimigos.

## Inimigos

| Inimigo | Elemento | Fraqueza | Vida | Ataques |
|---|---|---|---|---|
| Boots | Terra | Vento | 360 | Pancada Mecânica, Chuva de Ferramentas, Terremoto Artificial |
| Lobo Corrompido | Vento | Gelo | 180 | Mordida, Investida, Uivo Corrompido |
| Demonion | Fogo | Água | 500 | Garra Flamejante, Explosão Infernal, Maldição das Chamas |
| Sentinela Arcana | Gelo | Fogo | 350 | Lança de Gelo, Prisão Congelante, Avalanche |
| Malignus | Raio | Terra | 1000 | Descarga Elétrica, Tempestade Arcana, Drenagem Vital |

Os inimigos alternam ataques básicos e habilidades especiais, com efeitos como queimadura e redução do ataque do jogador.

**Mecânicas dos chefes:**
- **Demonion**: ao chegar a 50% da vida entra em **fúria**, causando mais dano, mas recebendo mais dano também.
- **Malignus**: tem **duas fases**. Com 50% da vida ou menos fica mais agressivo e passa a usar **Drenagem Vital**, que machuca o jogador e recupera a própria vida.

Se o jogador for derrotado, tenta a batalha de novo sem perder o progresso.

## Estrutura do código

Todos os arquivos ficam em `RPG_Escola_Magia/`.

| Classe | Responsabilidade |
|---|---|
| `Jogo` | História, progressão das fases e início das batalhas |
| `Batalha` | Turnos, escolhas, ataques e condições de vitória e derrota (reutilizada por todos os inimigos) |
| `Criatura` | Classe abstrata base de jogador e inimigos |
| `Jogador` | Atributos, magias, poções, inventário e efeitos |
| `Inimigo` | Classe abstrata com a lógica de escolha de ataques |
| `Boots`, `LoboCorrompido`, `Demonion`, `SentinelaArcana`, `Malignus` | Cada inimigo com seus ataques e mecânicas próprias (herança e polimorfismo) |
| `Elemento`, `RelacaoElemental`, `ResultadoElemental` | Vantagens, resistências e cálculo do dano elemental |
| `Efeito`, `Enfraquecimento`, `Queimadura` | Efeitos aplicados ao jogador em batalha |
| `ProgressoCampanha`, `EtapaCampanha` | Liberação das fases e etapas de cada região |
| `DesafioElemental`, `DesafiosElementais`, `SituacaoElemental` | Desafios de escolher o elemento certo |
| `MissaoSecundaria` | Missões opcionais (Téo, Alba e Orin) |
| `Comerciante`, `Ferreiro`, `Alquimista`, `LivroMagia` | NPCs da feira e livro de pragas |
| `Dificuldade`, `Ranking`, `Historico` | Níveis de dificuldade, pontuação e histórico |
| `Menu`, `Simulacao`, `PilotoAutomatico` | Menu principal e simulação com robô |

Conceitos usados: classes e objetos, herança, classes abstratas, encapsulamento, polimorfismo, enums, `if/else`, laços, `Scanner` e entrada do usuário.

## Testes

Compile todos os arquivos `.java` e execute qualquer um destes:

- `TesteSistemaElemental`: vantagens, resistências e mensagens.
- `TesteInimigos`: atributos, ataques, fúria e fases.
- `TesteBatalhas`: vitória, derrota e efeitos em batalha.
- `TesteCampanha`: progressão e desafios.
- `TesteJogoCompleto`: partida automática da campanha inteira.

## Duração

Uma sessão leva cerca de 30 a 40 minutos, dependendo da leitura, das escolhas e do treino do jogador.
