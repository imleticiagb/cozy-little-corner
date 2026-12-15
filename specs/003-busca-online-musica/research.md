# Research: Busca online de obras e aba de Música

**Feature**: 003-busca-online-musica | **Date**: 2026-12-09

Cada item segue o formato Decisão / Motivo / Alternativas. Os itens R1, R4 e R5 viram a ADR 0011;
R7 vira a ADR 0012.

## R1. Cliente HTTP

- **Decisão**: OkHttp (o mesmo que o Coil já traz por `coil-network-okhttp`, agora declarado
  explicitamente no catálogo de versões, alinhado à versão que o Coil usa) + `kotlinx.serialization`
  (já no projeto) para ler o JSON. Um `OkHttpClient` próprio para as APIs, separado do carregador
  de imagens, com tempo limite de 10 s para conexão e leitura e sem cache HTTP.
- **Motivo**: nenhuma biblioteca nova de verdade entra no APK; as três chamadas de cada serviço
  são GETs simples, que não justificam Retrofit. Um cliente separado deixa o portão de
  consentimento (R5) num único ponto.
- **Alternativas**: Retrofit (camada extra só para 5 endpoints); Ktor client (motor e plugins
  novos no APK); `HttpURLConnection` (mais código e sem interceptores para os testes).

## R2. TMDB: endpoint, autenticação e campos

- **Decisão**: `GET https://api.themoviedb.org/3/search/multi?query=…&language=pt-BR&include_adult=false&page=1`,
  autenticado pelo cabeçalho `Authorization: Bearer <token de leitura da API>` (o "API Read Access
  Token" da conta TMDB). Só resultados com `media_type` `movie` ou `tv` são mostrados, até 20 (a
  página 1 tem até 20 itens). Campos usados:
  - título: `title` (filme) ou `name` (série); o TMDB já devolve o original quando não há
    tradução em pt-BR (FR-210);
  - ano: os 4 primeiros dígitos de `release_date` ou `first_air_date`, quando houver;
  - capa: `https://image.tmdb.org/t/p/w342` + `poster_path` (miniatura na lista com `w154`);
  - sinopse: `overview` (vazia quando o TMDB não tiver texto em pt-BR; não há segunda busca em
    inglês nesta versão);
  - inferência: `media_type`, `genre_ids`, `original_language`, `origin_country`;
  - referência para avisar repetidos: `"<media_type>:<id>"`.
- **Motivo**: uma só chamada cobre filmes e séries; o token no cabeçalho não aparece em URLs nem
  em registros de erro.
- **Alternativas**: duas chamadas (`/search/movie` e `/search/tv`) e mescla (dobro de pedidos,
  ordem de relevância perdida); chave v3 na query `api_key` (vaza em URLs).

## R3. Inferência de categoria (FR-212, SC-202)

- **Decisão**: função pura `CategoryInference.infer(mediaType, genreIds, originalLanguage,
  originCountries)` em `:domain`:
  1. `movie` → Filme (inclusive animação japonesa: o spec manda filme → Filme);
  2. `tv` com gênero 16 (Animation) e idioma original `ja` → Anime;
  3. `tv` sem gênero 16 e com algum país de origem em {JP, KR, CN, TW} → Dorama;
  4. qualquer outra `tv` → Série.
- **Motivo**: regra do spec traduzida para os campos do TMDB; pura e testável com as 10 obras de
  SC-202 como casos fixos (dados reais do TMDB salvos como JSON de teste).
- **Alternativas**: usar palavras-chave do TMDB (pedido extra por resultado); usar só
  `original_language` (erra séries coreanas faladas em inglês e produções de Hong Kong).

## R4. MusicBrainz para álbuns (revisado em 2026-12-09, ADR 0013)

- **Decisão**: `GET https://musicbrainz.org/ws/2/release-group?query=…&limit=20&fmt=json`, sem
  chave, com `User-Agent: cozy-little-corner/1.0 ( personal Android app, not distributed )`.
  Consulta Lucene `releasegroup:(<texto escapado>) AND (primarytype:album OR primarytype:ep)`.
  Artista = `artist-credit[].name` (ou `artist.name`) + `joinphrase`. Capa =
  `https://coverartarchive.org/release-group/{id}/front-500` (sem arte, 404 → ilustração
  substituta). HTTP 503 (limite de ~1 pedido/s por IP) e 429 → `RateLimited`.
- **Motivo**: desde 1º/12/2026 o Last.fm só emite chaves novas para contas Pro; o MusicBrainz é
  aberto e mantido pela MetaBrainz Foundation.
- **Alternativas**: Last.fm (chave paga); Discogs (exige token e login); Spotify (OAuth).

## R5. Chaves de acesso no build (FR-204)

- **Decisão**: o Gradle lê `tmdb.token` de `local.properties` (já ignorado pelo git) ou da
  variável de ambiente `TMDB_TOKEN` e o põe em `BuildConfig.TMDB_TOKEN` (liga
  `buildFeatures.buildConfig`). O MusicBrainz não usa chave.
  Sem valor, o campo fica vazio e o serviço aparece como "busca online indisponível" (FR-203).
  Testes nunca usam chaves reais: os clientes recebem a chave pelo construtor.
- **Motivo**: nada no repositório; build reproduzível e documentado no quickstart (Princípio
  XIV). Quem extrair o APK consegue ler as chaves, o que é aceitável porque o APK é de uso
  pessoal e não distribuído; o README de build avisa isso.
- **Alternativas**: servidor intermediário guardando as chaves (contraria "sem servidor próprio");
  campo em Configurações para colar a chave (texto sensível digitado no app e guardado em
  DataStore; a autora prefere gerar o APK com elas).

## R6. Consentimento e portão único (FR-200 a FR-203, SC-204)

- **Decisão**:
  - DataStore ganha `online_tmdb` e `online_musicbrainz` (booleanos, ausentes = desligado,
    inclusive em quem atualiza) e `listening_on` (contagem de músicas, ausente = ligada).
  - Classe `OnlineServices` (em `core/online`) é o único lugar que monta pedidos: antes de cada
    chamada lê a preferência do serviço e a chave; se algum faltar, devolve
    `OnlineResult.Unavailable(motivo)` sem tocar a rede.
  - Primeiro toque num campo de busca com o serviço desligado abre o `ConsentCard` (o que sai,
    para onde, "Permitir" / "Só cadastro manual"); "Permitir" grava a mesma preferência do
    interruptor de Configurações.
- **Motivo**: um ponto de checagem torna SC-204 testável com um interceptor que conta pedidos.
- **Alternativas**: checar na UI (fácil de esquecer num caminho novo); um consentimento único
  para os três serviços (o spec pede por serviço).

## R7. Banco de dados 2 → 3 (FR-213, FR-222, FR-225)

- **Decisão**: `MIGRATION_2_3` escrita à mão:
  - `ALTER TABLE media_item ADD COLUMN synopsis TEXT` e `ADD COLUMN tmdb_ref TEXT` (nulos nas obras
    antigas);
  - `CREATE TABLE album (...)` com índices em `title_normalized` e `artist_normalized`
    (data-model.md §2).
  - Esquema `3.json` exportado; teste com `MigrationTestHelper` (Robolectric e instrumentado),
    como na 2.
- **Motivo**: Princípio IV (migração que preserva dados, nada destrutivo).
- **Alternativas**: `AutoMigration` (cobriria as colunas, mas o projeto mantém migrações à mão
  desde a 1 → 2 para controlar os padrões); guardar sinopse dentro de `notes` (o spec pede campo
  separado).

## R8. Busca enquanto digita (SC-201, borda "digitação rápida")

- **Decisão**: no ViewModel, `debounce(350 ms)` → filtra menos de 2 letras → `mapLatest` com a
  chamada (cancela a anterior, então só a última busca vale). Estado da busca:
  `Idle | Loading | Results(list) | Empty | Unavailable(motivo) | Offline | RateLimited | Error`.
  Sem internet é detectado pela exceção de E/S do OkHttp (sem permissão
  `ACCESS_NETWORK_STATE` nova).
- **Motivo**: menos pedidos e resposta em até 2 s após parar de digitar.
- **Alternativas**: botão "buscar" (um toque a mais, contra SC-200); consultar
  `ConnectivityManager` antes (precisa de permissão nova e ainda falha em redes cativas).

## R9. Interface

- **Decisão**:
  - Aba nova `Music` entre Séries e Diário (ordem do spec); ícone `ic_music` em vetor no mesmo
    traço dos outros ícones da barra; a barra já distribui os itens com `weight(1f)`, então 5
    itens em 320 dp ficam com 64 dp cada (≥ 48 dp).
  - Dentro de Música, dois `FilterTag` no topo ("Álbuns", "Histórico") alternam as seções, sem
    deslize lateral (Movimento: troca por crossfade).
  - Cabeçalho da aba Música: desenho Elfo (Galhadas = Diário, Coral = Séries; Lua é do estado
    vazio) (FR-242).
  - Componentes novos no design system antes do uso (Princípio VIII): `OnlineSearchField`
    (campo + estado em uma frase), `SearchResultRow` (capa com vinheta 56 dp, título, linha de
    apoio), `ConsentCard`, `ListenRow` (música, artista, horário ou "ouvindo agora").
  - Um único acento coral por tela continua sendo o favorito.
- **Alternativas**: abas com deslize (contra "sem deslizamento lateral"); Música dentro de
  Séries (o spec pede aba própria).

## R10. Créditos dos serviços

- **Decisão**: a tela de Créditos ganha a seção "Dados e capas" só com texto: "Este app usa a API
  do TMDB, mas não é endossado nem certificado pelo TMDB." e "Dados de álbuns do MusicBrainz (MetaBrainz Foundation); capas do Cover
  Art Archive". Logos dos serviços não entram (seriam arte externa com outra paleta).
- **Motivo**: termos dos dois serviços pedem atribuição; o app é pessoal e não distribuído.
- **Alternativas**: logo do TMDB empacotado (destoaria do Sistema de Design e exigiria registro
  em `art/README.md`); fica para quando houver distribuição.

## R11. Constituição

- **Decisão**: emenda MINOR (v1.5.0) antes da implementação, via `/speckit-constitution`:
  incluir "música (álbuns)" na lista de módulos de produto e explicitar, em "Restrições
  Técnicas", que serviços online opcionais (TMDB e MusicBrainz) são permitidos desligados por padrão,
  com consentimento por serviço; deixar claro que capas por link são conteúdo da pessoa, não
  "recurso visual da interface". O FR-000a da spec 001 ganha as exceções de FR-205.
- **Motivo**: hoje esses pontos são interpretação (Constitution Check abaixo); registrá-los evita
  divergência (Princípio XIII).

## R12. Estratégia de testes (Princípio IX)

- **Decisão**:
  - `:domain` (JUnit 5): `CategoryInference` (as 10 obras de SC-202 + bordas), `AlbumFilter`,
    `OnlineText` (corte de 120/2000 com reticências), `DuplicateKey`.
  - `:app` (Robolectric):
    - parsers com JSON reais salvos em `src/test/resources/online/` (TMDB multi, MusicBrainz
      album.search, recent tracks com "ouvindo agora", top artists, erros 6/17/29, imagem
      padrão);
    - clientes com um `Interceptor` falso que devolve esses JSON e conta pedidos (SC-204: zero
      pedidos com o serviço desligado; depois de desligar, zero de novo);
    - ViewModels com `kotlinx-coroutines-test` (debounce, só a última busca, troca de resultado
      preservando status/temporada/luas);
    - DAO e repositório de álbuns; `Migration2To3Test`;
    - telas (Compose UI Test) e capturas Roborazzi das telas novas em claro e escuro;
    - desempenho com 500 álbuns (SC-205, mesmo molde do SC-005);
    - auditoria de acessibilidade e fonte 200% incluindo as telas novas (SC-206).
  - Manual no aparelho: SC-201 (tempo real de rede) e SC-200 (contagem de toques), no quickstart.
- **Alternativas**: MockWebServer (dependência de teste nova sem ganho sobre o interceptor falso).

## R13. Histórico contado no aparelho (2026-12-09, ADR 0013)

- **Decisão**: `MusicListenerService` (`NotificationListenerService`) recebe as sessões de mídia
  pelo `MediaSessionManager` e entrega título, artista, álbum e duração ao `ListeningRecorder`,
  que usa a regra pura `ListenTracker` (`:domain`): conta quando a faixa tem mais de 30 s e toca
  30 s (sem duração, 30 s; antes metade ou 4 min, revisto em 2026-12-09), uma vez por execução; pausas somam. Vale o
  player que está tocando. As escutas vão para a tabela `listen` (banco v4); "tocando agora" fica
  só em memória. "Artistas deste mês" = mês do calendário. O conteúdo das notificações é
  ignorado (`onNotificationPosted` vazio).
- **Motivo**: sem chave nem conta externa, offline e privado; mesma regra dos scrobblers.
- **Alternativas**: ListenBrainz alimentado pelo Pano Scrobbler (conta externa, dados fora do
  aparelho); ler o texto das notificações (frágil e invasivo).
