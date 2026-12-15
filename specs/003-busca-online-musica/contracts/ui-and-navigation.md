# Contrato: interface e navegação

## Barra inferior e rotas — FR-220

Ordem das abas: **Início, Séries, Música, Diário, Casinha**. Índices de seleção passam a ser
0..4; `navigateTopLevel` continua sem empilhar repetidos.

```kotlin
@Serializable data class Music(val section: String = "ALBUMS")   // "ALBUMS" | "HISTORY"
@Serializable data class AlbumEdit(val id: Long? = null)
```

- `BottomBarItem("Música", R.drawable.ic_music)`: ícone em vetor, traço 1,5 dp, terminais
  arredondados, como os outros da barra.
- Com 5 abas, cada item tem ≥ 64 dp de largura em 320 dp (alvo ≥ 48 dp garantido pelo teste de
  alvos de toque).

## Componentes novos do design system — FR-240, FR-241

| Componente | Conteúdo | Regras |
|---|---|---|
| `OnlineSearchField(value, onValueChange, state, onFocusWithoutConsent)` | campo de texto + uma linha de estado (`SearchState` → frase de online-services.md) | indicador de limite moss-2; rótulo "Buscar no TMDB" ou "Buscar no MusicBrainz"; carregamento anunciado em texto ("Buscando…") na linha de estado |
| `SearchResultRow(coverModel, title, supporting, onClick)` | capa 56 dp com vinheta ou ilustração substituta, título (corpo), linha de apoio (ano ou artista, moss-2) | linha inteira clicável ≥ 48 dp; `contentDescription` = "título, apoio" |
| `ConsentCard(service, onAllow, onManualOnly)` | o que é enviado, para qual serviço, por quê; botões "Permitir" e "Só cadastro manual" | sem coral; nenhum envio antes de "Permitir" |
| `ListenRow(track, artist, album, whenText, onSaveAlbum?)` | música, artista · álbum, "ouvindo agora" ou horário relativo; ação "Guardar álbum" quando há álbum | ação com rótulo e ≥ 48 dp; "ouvindo agora" em texto, não só por ícone |

Todos entram na `ComponentGallery` e nas capturas antes de serem usados em telas.

## Editar obra (`MediaEditScreen`) — US1, FR-210..FR-214

- Acima do título: `OnlineSearchField` "Buscar no TMDB". Com o serviço desligado, o primeiro
  foco abre o `ConsentCard`; "Só cadastro manual" fecha o cartão e o campo mostra a frase de
  desligado, sem perguntar de novo nesta abertura da tela.
- Resultados: até 20 `SearchResultRow` (capa `thumbUrl`, título, ano · categoria). Campo, cartão de consentimento e resultados ficam num único item da lista, para a tela não passar de 7 itens antes da rolagem. Tocar preenche título,
  categoria, link da capa e sinopse; status, temporada, episódio, luas, favorito e notas da pessoa
  são mantidos (borda "escolher outro resultado").
- Campo novo "Sinopse" (multilinha, até 2000) logo abaixo do título.
- Ao salvar com `tmdbRef` de obra já existente: cartão no topo da tela (o design system não tem diálogo) "Essa obra já está na coleção" com "Abrir
  a existente" e "Guardar mesmo assim".
- Os campos do cadastro manual continuam todos visíveis e editáveis o tempo todo.

## Música — US2, US3, FR-220..FR-242

`MusicScreen` = `SketchScreen(title = "Música", headerArt = Reference.Elfo)` com dois `FilterTag`
no topo ("Álbuns", "Histórico"); a troca de seção é instantânea dentro da mesma lista, sem
deslize lateral.

**Álbuns** (`AlbumsSection`):
- Busca na coleção (a cada letra), filtros por status e "Apenas favoritos", "Limpar filtros" —
  mesmo layout de Séries. A escolha de capa (galeria ou link) é o `CoverEditor` de
  `feature/common`, compartilhado com Editar obra.
- Ação "Adicionar álbum" → `AlbumEdit()`.
- Lista de álbuns: capa com vinheta, nome, artista, status, luas, favorito (mesmas regras de
  FR-036..038 da 001).
- Coleção vazia: `NightEmptyState` com a Lua e frase em Caveat.
- Exclusão com "Desfazer" por 10 s.

**Editar álbum** (`AlbumEditScreen`):
- `OnlineSearchField` "Buscar no MusicBrainz" no topo (consentimento como nas obras); tocar num
  resultado preenche nome, artista e link da capa.
- Campos manuais: nome*, artista*, capa (galeria ou link), status, luas, favorito, notas.
- Aviso de repetido (FR-225) ao salvar, com "Abrir o existente" / "Guardar mesmo assim".

**Histórico** (seção da `MusicScreen`, histórico local — ADR 0013):
- Sem "Acesso a notificações": `ConsentCard` "Contar as músicas que tocam?" com a explicação do
  aviso do Android e do que o app lê; "Abrir as configurações do Android" abre a tela do sistema
  (detalhe do serviço na API 30+); "Agora não" volta para Álbuns. O acesso é conferido de novo
  ao voltar para o app.
- Com acesso: "tocando agora" no topo (`ListenRow` com capa), "Últimas músicas" (10, depois "Ver as 50 últimas"), "Mais ouvidas" com `FilterTag` de período (7 dias, 30 dias, 12 meses, Sempre) e "N scrobbles nos últimos 7 dias", "Top músicas" e "Top artistas" (`RankRow`: posição, capa nas músicas, nome, artista, barra com "6 scrobbles" no primeiro e só o número nos outros; leitor de tela: "1º, Ivy, Frank Ocean, 2 scrobbles") (FR-234, FR-235).
  Contagem pausada: frase indicando onde
  retomar. Sem músicas: `NightEmptyState` com a Lua.
- "Guardar álbum" põe o disco em Álbuns como "Ouvindo"; repetido mostra "Guardar mesmo assim" /
  "Deixar como está". Com a busca no MusicBrainz ligada, já guarda a capa do mesmo disco (FR-233a).

## Configurações — FR-201, FR-202, FR-232

- Seção **"Serviços online"** antes de "Seus dados", com duas `SketchCheckbox` (marcar = ligado):
  - "Busca de séries e filmes (TMDB)" — "Envia ao TMDB só o nome que você digita na busca."
  - "Busca de álbuns (MusicBrainz)" — "Envia ao MusicBrainz só o nome do álbum que você digita ou guarda do histórico."
  - Serviço sem chave no build: caixa desativada com "Indisponível nesta versão do app."
- Seção **"Histórico de músicas"**: frase com o estado do acesso, caixa "Contar as músicas que
  tocam" (só ativa com o acesso), botão para dar ou tirar o acesso nas configurações do Android e
  "Apagar histórico de músicas", que pede confirmação com a quantidade ("Isso não pode ser
  desfeito. Os álbuns guardados continuam.").
- Título e conteúdo de cada seção nova ficam no mesmo item da lista (no máximo 7 itens antes da
  rolagem).
- Texto de **"Seus dados"**: "Tudo o que você registra fica guardado só neste aparelho, inclusive o
  histórico de músicas. Se você ligar os serviços online, sai apenas o texto das buscas (para o
  TMDB ou o MusicBrainz). Nenhum outro dado do app é enviado."

## Créditos — R10

Seção nova "Dados e capas", só texto:
- "Este app usa a API do TMDB, mas não é endossado nem certificado pelo TMDB."
- "Dados de álbuns do MusicBrainz (MetaBrainz Foundation); capas do Cover Art Archive."
