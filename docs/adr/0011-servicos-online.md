# ADR 0011 — Serviços online opcionais (TMDB e Last.fm)

- **Status**: aceita (2026-12-09); a parte de Last.fm foi substituída pela ADR 0013.
- **Decisão**: as buscas de obras (TMDB `search/multi`) e de álbuns (Last.fm `album.search`) e o
  histórico do Last.fm (`user.getrecenttracks`, `user.gettopartists`) usam OkHttp — o mesmo que o
  Coil já trazia, agora declarado — e `kotlinx.serialization`. Um único `OnlineServices` confere,
  antes de montar qualquer pedido, se o serviço foi permitido pela pessoa (DataStore, ausente =
  desligado) e se há chave; sem isso devolve `Unavailable` sem tocar a rede. O token do TMDB vai
  no cabeçalho `Authorization: Bearer`; a chave do Last.fm vai na query (exigência da API), por
  isso nenhuma URL é registrada em log. As chaves vêm de `local.properties` (`tmdb.token`,
  `lastfm.apiKey`) ou das variáveis `TMDB_TOKEN`/`LASTFM_API_KEY` para `BuildConfig`; sem elas o
  build funciona e os serviços aparecem como indisponíveis.
- **Motivo**: Princípios III e V e constituição v1.5.0 ("Rede"); spec 003 FR-200..FR-205.
- **Consequência**: as chaves ficam legíveis dentro do APK, aceitável porque ele é de uso pessoal
  e não distribuído (Princípio XIV).
- **Alternativas rejeitadas**: Retrofit ou Ktor (camadas a mais para 5 GETs); servidor
  intermediário (contraria "sem servidor próprio"); colar a chave em Configurações.
