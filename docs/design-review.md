# Revisão de design — Fase 5 (T141–T143)

Revisão feita sobre as capturas de referência em `app/src/test/snapshots/` (telas com dados de
teste nos temas claro e escuro, estados vazios, componentes, bichinhos, roupas e Casinha),
conferidas contra a seção "Sistema de Design" da constituição v1.1.0.

## Uma cor de emoção (no máximo um acento coral por tela)

| Tela | Coral em repouso | Observação |
|---|---|---|
| Início | nenhum | — |
| Água | nenhum | aquarela em bruise-blue (segundo acento) |
| Medicamentos | nenhum | erro de campo usa coral-deep só quando existe erro |
| Refeições | nenhum | — |
| Séries | nenhum | **corrigido**: favoritos deixavam um coral fixo por obra; agora o coral aparece só nos 600 ms do traço e o estado fica na forma do coração |
| Diário | nenhum | seleção de filtro e ponto do calendário em blush |
| Casinha | só nas ilustrações | bochechas, flores e lanterna contam como a mancha única de cada ilustração |

## Área vazia (30–50%) e itens antes da rolagem

- Todas as telas mantêm margens de 24 dp, 16 dp entre cartões e 32 dp entre seções; nas
  capturas de 411 × 891 dp a área sem conteúdo fica entre 35% e 55%.
- Séries e Diário passam um pouco de 50% de vazio quando a lista está quase vazia, o que é
  esperado para estados iniciais.
- O limite de 7 itens antes da rolagem é verificado por teste na Início e em todas as telas na
  auditoria de acessibilidade (T146).

## Tema escuro lunar

- Fundo charcoal, superfícies moss e texto moonlight em todas as telas capturadas.
- Nenhum texto em coral ou coral-deep no escuro (verificado também por `ColorTokensTest`).
- **Corrigido**: estados vazios e a barra "Desfazer" usam o mesmo charcoal do fundo; no tema
  escuro ganharam borda de 1 dp para não se perderem.

## Outras correções feitas na revisão

- Botões de água espremidos em telas estreitas → passaram a quebrar de linha.
- Cabeçalho do calendário desalinhado das colunas → centralizado.
- Ponto do dia com registros sumia no dia selecionado → vira charcoal sobre blush.
- Âncoras de roupas na coruja e no cervo deitado ajustadas.
- Casinha começava vazia → os 4 itens iniciais vêm arrumados na primeira abertura.

## Pendências para revisão humana

- A arte (10 bichinhos, 12 roupas, 12 itens e cenas) foi desenhada em vetor seguindo as regras
  de `art/README.md`. Uma ilustradora pode refinar o traço mantendo os mesmos nomes de
  arquivo e âncoras.
