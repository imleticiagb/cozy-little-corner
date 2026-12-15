# ADR 0013 — Música sem Last.fm: busca no MusicBrainz e histórico contado no aparelho

- **Status**: aceita (2026-12-09); substitui a parte de Last.fm da ADR 0011.
- **Contexto**: desde 1º de dezembro de 2026 o Last.fm só emite chaves de API novas para contas
  Pro, e a autora não tinha chave antiga. A ideia de ler o histórico pelo ListenBrainz (para onde
  o Pano Scrobbler pode enviar) foi trocada por algo mais simples e mais privado.
- **Decisão**:
  - Busca de álbuns no **MusicBrainz** (`/ws/2/release-group`, `fmt=json`, consulta Lucene
    `releasegroup:(…) AND (primarytype:album OR primarytype:ep)`), sem chave, com `User-Agent`
    `cozy-little-corner/1.0` sem dados pessoais; 503 = limite de 1 pedido/s. Capa pelo Cover Art
    Archive (`/release-group/{id}/front-500`; sem arte → ilustração substituta). O id do grupo
    de lançamento fica na coluna `lastfm_ref` já existente (propriedade `musicBrainzRef`), para
    não precisar de outra migração.
  - **Histórico local**: um `NotificationListenerService` (`MusicListenerService`) recebe as
    sessões de mídia (`MediaSessionManager`) e passa título, artista, álbum e duração ao
    `ListeningRecorder`; o conteúdo das notificações é ignorado. A regra pura `ListenTracker`
    (`:domain`) conta uma escuta quando a faixa tem mais de 30 s e toca 30 s
    (sem duração: 30 s; revisto em 2026-12-09, antes metade ou 4 min). As escutas vão para a tabela `listen` (banco v4, `MIGRATION_3_4`).
    "Artistas deste mês" é o mês do calendário. Configurações permite pausar a contagem
    (`listening_on`) e apagar o histórico com confirmação.
- **Motivo**: nenhuma chave nem conta de terceiros; o histórico funciona offline e não sai do
  aparelho (Princípios III e V; constituição v1.6.0).
- **Consequências**: o Android avisa que o acesso "pode ler todas as notificações" — o app
  explica isso antes de abrir a tela do sistema. O histórico começa quando o acesso é dado.
  Players que não publicam sessão de mídia não são contados. Pode coexistir com o Pano
  Scrobbler.
- **Alternativas rejeitadas**: Last.fm (chave paga); ListenBrainz (exige conta e o Pano
  configurado, e os dados ficam num serviço externo); ler o texto das notificações (frágil e
  invasivo).
