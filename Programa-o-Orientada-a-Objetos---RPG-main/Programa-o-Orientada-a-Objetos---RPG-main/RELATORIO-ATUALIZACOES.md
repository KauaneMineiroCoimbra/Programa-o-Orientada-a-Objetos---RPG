# Relatório das atualizações — RPG Escola Arcana de Vale-Lume

## Objetivo

Ampliar o RPG com novos personagens, uma missão opcional, comércio e itens, mantendo a execução pelo terminal e conceitos adequados a um projeto de Programação Orientada a Objetos de nível iniciante. O material de leitura original explica o tema e como executar o jogo; as mudanças abaixo atendem aos requisitos solicitados.

## O que foi feito, onde e para quê

| Onde | O que foi acrescentado | Para quê |
| --- | --- | --- |
| `RPG_Escola_Magia_Julia/Comerciante.java` | NPC Lia, venda de poções e troca de poção por moedas. | Criar um ponto de compra e troca com opções e preços. |
| `RPG_Escola_Magia_Julia/Ferreiro.java` | NPC Bento, compra e venda de escudos e orientação sobre equipamentos. | Permitir equipar proteção e negociar itens. |
| `RPG_Escola_Magia_Julia/Alquimista.java` | NPC Mira, elixir que aumenta conhecimento e desbloqueia Raio; troca de poção pelo Amuleto do Jardim. | Acrescentar uma personagem com serviço próprio e um item especial. |
| `RPG_Escola_Magia_Julia/MissaoSecundaria.java` | Missão opcional para ajudar Téo a recuperar sementes, com escolhas, recompensa em moedas e conhecimento e desbloqueio de Gelo. | Dar ao jogador uma atividade extra e uma escolha com recompensa. |
| `RPG_Escola_Magia_Julia/Jogador.java` | Carteira, quantidade de poções e escudos, amuleto, consumo de poção, proteção contra dano e magias de Gelo e Raio. | Guardar o estado do inventário e aplicar seus efeitos no jogo. |
| `RPG_Escola_Magia_Julia/Jogo.java` | Nova parada na feira, conversa com NPCs, acesso à missão, recompensa por ajudar moradores, treino e opções de combate com Gelo, Raio e poção. | Conectar as funcionalidades à aventura e permitir que sejam usadas. |
| `RELATORIO-ATUALIZACOES.md` | Este relatório. | Registrar as mudanças para consulta e apresentação. |

## Como as novidades funcionam

- O aprendiz começa com 60 moedas e uma poção. A feira aparece depois do treino e antes da missão principal dos jardins.
- Poções custam 20 moedas, recuperam até 45 pontos de vida e podem ser usadas durante a batalha. Uma poção também pode ser trocada por 12 moedas ou pelo Amuleto do Jardim.
- O escudo custa 30 moedas e reduz em até 20 pontos o próximo dano recebido. Um escudo pode ser vendido ao ferreiro por 15 moedas.
- O Amuleto do Jardim reduz em 30 pontos o primeiro dano recebido após equipá-lo.
- A missão de Téo é opcional e pode ser concluída uma vez. A recompensa é de 30 moedas, conhecimento e a Lança de Gelo.
- O elixir do alquimista custa 25 moedas, aumenta o conhecimento em dois níveis e desbloqueia a Lança de Raio.
- Cada morador ajudado na missão principal recompensa o aprendiz com 10 moedas.
- Os comandos das novas magias são `vv` para Gelo e `**` para Raio. As magias também podem ser praticadas depois de desbloqueadas.
- As conversas agora incluem perguntas, explicações e conselhos; o menu permite revisitar cada NPC antes de seguir para os jardins.

## Conceitos de programação usados

As funcionalidades mantêm classes separadas para cada personagem e missão, métodos para cada ação, atributos privados no jogador, condicionais para validar saldo e inventário, laços para menus e herança já existente para as criaturas. Isso facilita explicar como os objetos colaboram sem exigir bibliotecas ou estruturas avançadas.

## Verificação

Todos os arquivos Java do projeto foram compilados com `javac -encoding UTF-8` sem erros. A verificação foi de compilação; não foi feita uma sessão interativa completa do jogo.

## Como executar

Abra `RPG_Escola_Magia_Julia` na IDE e execute `Jogo.java`, conforme as instruções do README do projeto.
