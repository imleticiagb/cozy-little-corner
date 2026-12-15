# Feature Specification: Busca online de obras e aba de Música

**Feature Branch**: `003-busca-online-musica`

**Created**: 2026-12-08

**Status**: Draft

**Input**: User description: "Busca online de obras e aba de Música (spec 003). (1) Séries: ao
adicionar uma obra, a pessoa pode buscar pelo nome no TMDB (The Movie Database); aparece uma
lista com capa, título e ano; ao tocar num resultado, o app preenche título, tipo (filme ou série;
anime e dorama quando der para inferir), link da capa e sinopse; depois de salva, a obra fica no
aparelho e funciona offline como as outras; sem internet ou sem resultado, continua dando para
cadastrar à mão. (2) Nova aba Música com duas partes: (a) catálogo de álbuns igual a Séries —
buscar álbuns no Last.fm, guardar com status (quero ouvir / ouvindo / ouvi), avaliação em luas,
favorito e notas, tudo salvo no aparelho e offline depois de salvo; (b) histórico do Last.fm — a
pessoa informa o próprio usuário do Last.fm (sem senha) e vê o que ouviu recentemente e os
artistas mais ouvidos, só leitura, precisa de internet. Restrições da constituição: recursos de
rede são opcionais e degradam de forma amigável offline (Princípio III); enviar o usuário do
Last.fm e buscas a serviços de terceiros exige consentimento explícito, informado e revogável
(Princípio V), e o texto de Configurações que diz que nada sai do aparelho precisa ser corrigido;
o app é de uso pessoal e não distribuído; as chaves de API do TMDB e do Last.fm são criadas pela
própria autora e não vão para o repositório; capas carregadas por link seguem FR-035a e FR-035b
(cache e vinheta)."

## Clarifications

### Session 2026-12-09

- Q: Como fica a aparência depois do teste no celular? → A: (1) Séries: filtros num menu suspenso;
  obra nova só pela busca (o campo diz só "Buscar"), sem cadastro à mão; título, tipo e sinopse
  aparecem como texto, não em campos. (2) Música: sai o catálogo de álbuns e "Guardar álbum"; a
  aba é só o histórico, com um menu "Músicas tocadas" (por dia), "Mais ouvidas", "Álbuns mais
  ouvidos" e "Artistas mais ouvidos", e um menu de período. (3) Só o primeiro artista conta
  ("Dua Lipa e DaBaby" → Dua Lipa), inclusive nas escutas já gravadas. Revisa FR-210, FR-212,
  FR-220 a FR-226, FR-233, FR-233a e FR-234; acrescenta FR-230a.
- Q: Quanto tempo uma música precisa tocar para contar? → A: 30 s (a playlist da autora tem músicas de menos de 2 min); antes era metade ou 4 min.

- Q: Desde 1º de dezembro de 2026 o Last.fm só dá chave de API nova para contas Pro, e a autora não
  tem chave antiga. Como ficam a busca de álbuns e o histórico? → A: A busca de álbuns usa o
  MusicBrainz (aberto, sem chave, capas do Cover Art Archive) e o histórico passa a ser contado
  pelo próprio app, lendo o que toca nos players do aparelho ("Acesso a notificações"), tudo
  guardado só no celular. O Last.fm sai da spec (constituição v1.6.0, ADR 0013).

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Buscar a obra no TMDB ao cadastrar (Priority: P1)

Ao adicionar um filme, série, dorama ou anime, a pessoa digita o nome e escolhe a obra numa lista
vinda do TMDB, em vez de preencher tudo à mão. O app preenche título, categoria, capa e sinopse;
a pessoa só ajusta o que quiser (status, temporada, episódio, notas) e salva.

**Why this priority**: é o pedido direto da autora e o maior ganho de tempo no uso diário; não
depende de nenhuma outra parte desta spec.

**Independent Test**: com internet, abrir "Adicionar obra", buscar "Mushishi", tocar no resultado
e salvar; desligar a internet e conferir que a obra aparece com título, categoria Anime, sinopse
e capa (do cache).

**Acceptance Scenarios**:

1. **Given** a busca online ligada e internet disponível, **When** a pessoa digita pelo menos 2
   letras no campo de busca do cadastro, **Then** aparece uma lista de até 20 resultados com
   capa, título e ano, em português quando o TMDB tiver tradução.
2. **Given** a lista de resultados, **When** a pessoa toca num resultado, **Then** o formulário
   fica com título, categoria, link da capa e sinopse preenchidos, e todos continuam editáveis.
3. **Given** um resultado de animação japonesa, **When** é escolhido, **Then** a categoria vem
   como Anime; série de TV não animada do Japão, Coreia do Sul, China ou Taiwan vem como Dorama;
   outra série vem como Série; filme vem como Filme.
4. **Given** uma obra salva a partir do TMDB, **When** o aparelho fica sem internet, **Then** a
   obra continua na lista, com busca, filtros, luas e favorito funcionando como antes, e a capa
   aparece do cache ou como ilustração substituta.
5. **Given** sem internet, busca online desligada ou nenhum resultado, **When** a pessoa usa o
   campo de busca, **Then** o app explica em uma frase por que não há resultados e o cadastro
   manual continua disponível no mesmo formulário.

---

### User Story 2 - Catálogo de álbuns na aba Música (Priority: P2)

Uma nova aba Música funciona como Séries, só que para álbuns: a pessoa busca o álbum no MusicBrainz,
guarda com status ("Quero ouvir", "Ouvindo", "Ouvi"), avaliação em luas, favorito e notas, e
depois filtra e busca na própria coleção, mesmo offline.

**Why this priority**: traz um módulo novo de uso diário, mas depende só do padrão já provado em
Séries.

**Independent Test**: com internet, abrir Música, buscar "Blonde", guardar o álbum como "Ouvindo"
com 4 luas; desligar a internet e conferir que o álbum aparece com capa (cache ou substituta),
status e luas, e que busca e filtros funcionam.

**Acceptance Scenarios**:

1. **Given** a aba Música aberta, **When** a pessoa busca um álbum com internet, **Then** aparecem
   até 20 álbuns com capa, nome do álbum e artista.
2. **Given** um resultado, **When** a pessoa o guarda, **Then** o álbum entra na coleção com
   status "Quero ouvir" (padrão), sem avaliação e não favorito, e pode ser editado.
3. **Given** álbuns guardados, **When** a pessoa busca por título ou artista ou filtra por status
   e favoritos, **Then** a lista se atualiza a cada letra, sem diferenciar maiúsculas nem acentos,
   e funciona sem internet.
4. **Given** sem internet, **When** a pessoa tenta buscar um álbum novo, **Then** o app avisa que
   a busca precisa de internet e oferece cadastrar o álbum à mão (nome, artista, capa por link ou
   da galeria).
5. **Given** um álbum guardado, **When** a pessoa o exclui, **Then** aparece "Desfazer" por alguns
   segundos, como nas outras listas do app.

---

### User Story 3 - Histórico de músicas contado no aparelho (Priority: P3)

Na aba Música, a pessoa permite que o app veja o que toca nos players do celular (Spotify, YouTube
Music etc.) e passa a ter um histórico próprio: o que está tocando agora, as últimas músicas e os
artistas mais ouvidos no mês. Tudo é contado e guardado só no aparelho e funciona sem internet.

**Why this priority**: é um complemento de consulta; o catálogo de álbuns funciona sem ele.

**Independent Test**: dar ao app o "Acesso a notificações", ouvir uma música por 30 s num
player, abrir Música → Histórico e conferir a música nas últimas e nas mais ouvidas, com o
celular em modo avião.

**Acceptance Scenarios**:

1. **Given** o app sem "Acesso a notificações", **When** a pessoa abre Música → Histórico,
   **Then** vê a explicação do que o Android avisa e do que o app realmente lê (só o player:
   título, artista, álbum e duração) e um botão que abre a tela do Android para dar o acesso.
2. **Given** o acesso dado, **When** uma música com mais de 30 s toca por 30 s (somando as
   pausas), **Then** ela entra no histórico uma vez; pular antes disso não
   conta, e pausas não zeram o tempo já tocado.
3. **Given** uma música tocando, **When** o histórico é exibido, **Then** ela aparece no topo como
   "tocando agora".
4. **Given** músicas contadas, **When** a seção é aberta, **Then** aparecem as últimas (capa,
   música, artista, álbum quando houver, horário; 10 e depois até 50), o total de scrobbles do
   período escolhido (7 dias, 30 dias, 12 meses ou Sempre) e o top 10 de músicas e de artistas
   desse período, com o número de scrobbles e uma barra proporcional.
5. **Given** um álbum no histórico, **When** a pessoa toca em "Guardar álbum", **Then** o álbum
   entra no catálogo da US2 com status "Ouvindo".
6. **Given** Configurações, **When** a pessoa desmarca "Contar as músicas que tocam" ou toca em
   "Apagar histórico de músicas" e confirma, **Then** nada mais é contado, ou todas as escutas são
   apagadas (os álbuns guardados ficam).

---

### User Story 4 - Consentimento e transparência sobre o que sai do aparelho (Priority: P1)

Antes de qualquer envio a serviços de fora, a pessoa sabe o que vai sair do aparelho, para onde
e por quê, e pode desligar cada serviço a qualquer momento em Configurações.

**Why this priority**: exigência da constituição (Princípio V) para qualquer recurso de rede; as
outras histórias só podem enviar dados depois disto.

**Independent Test**: instalação nova, sem ligar nada: conferir que nenhuma busca vai ao TMDB nem
ao MusicBrainz; ligar e desligar cada serviço em Configurações e conferir o texto e o efeito.

**Acceptance Scenarios**:

1. **Given** a primeira vez que a pessoa usa a busca online de obras ou de álbuns, **When** toca
   no campo de busca, **Then** vê, antes de qualquer envio, o que será enviado (o texto digitado),
   para qual serviço e um botão para permitir ou continuar só com o cadastro manual.
2. **Given** Configurações aberta, **When** a pessoa vê a seção "Serviços online", **Then** há um
   interruptor para a busca no TMDB e um para a busca no MusicBrainz,
   cada um com uma frase sobre o que é enviado.
3. **Given** Configurações, **When** a pessoa lê a seção "Seus dados", **Then** o texto diz que os
   registros ficam no aparelho, inclusive o histórico de músicas, e que só o texto das buscas,
   quando ligadas, sai para os serviços indicados.
4. **Given** um serviço desligado, **When** a pessoa usa o app, **Then** nenhum pedido é feito a
   esse serviço; as capas já salvas continuam vindo do cache.

---

### Edge Cases

- **Internet cai no meio da busca**: a lista mostra o que já chegou, ou a frase de sem internet; o
  formulário nunca é limpo.
- **Resultado sem capa, sem ano ou sem sinopse**: o resultado aparece com a ilustração substituta
  e sem o campo ausente; ao escolher, só os campos existentes são preenchidos.
- **Sinopse maior que o limite das observações**: a sinopse fica num campo próprio, até 2000
  caracteres; o excedente é cortado com reticências.
- **Título maior que 120 caracteres**: cortado em 120, como no cadastro manual (FR-034 da spec 001).
- **Escolher outro resultado depois de editar**: substitui título, categoria, capa e sinopse; status,
  temporada, episódio, luas, favorito e notas da pessoa são mantidos.
- **A mesma obra ou o mesmo álbum guardado duas vezes**: o app avisa que já está na coleção e
  oferece abrir o existente; a pessoa pode guardar mesmo assim.
- **Chave de API ausente ou recusada**: a busca daquele serviço mostra "busca online indisponível"
  e o cadastro manual continua; o resto do app não é afetado.
- **Limite de pedidos do serviço atingido**: aviso curto para tentar de novo em alguns minutos.
- **Digitação rápida**: só a última busca vale; respostas de buscas antigas são descartadas.
- **Player que não informa a música** (sem sessão de mídia): não é contado.
- **Dois players ao mesmo tempo**: vale o que está tocando.
- **Acesso tirado nas configurações do Android**: a contagem para na hora; o histórico já
  guardado continua visível até a pessoa apagar.

## Requirements *(mandatory)*

### Functional Requirements

#### Serviços online e consentimento

- **FR-200**: Os serviços online desta spec (busca de obras no TMDB e busca de álbuns no
  MusicBrainz) MUST vir desligados numa instalação nova e numa atualização, e cada um MUST ser
  ligado por uma ação explícita da pessoa, depois de ver o que será enviado e para onde.
- **FR-201**: Configurações MUST ter a seção "Serviços online" com um interruptor por serviço e uma
  frase sobre o que cada um envia, e a seção "Histórico de músicas" com o estado do acesso do
  Android, um atalho para dar ou tirar o acesso, "Contar as músicas que tocam" (pausa) e "Apagar
  histórico de músicas" com confirmação; desligar MUST valer na hora.
- **FR-202**: O texto de "Seus dados" em Configurações MUST dizer que os registros ficam só no
  aparelho, inclusive o histórico de músicas, e que, com os serviços online ligados, sai apenas o
  texto das buscas (TMDB, MusicBrainz); nenhum outro dado do app MUST ser enviado.
- **FR-203**: Com um serviço desligado, sem internet, sem chave de acesso ou com o serviço fora do
  ar, o app MUST mostrar uma frase curta com o motivo e manter o cadastro manual disponível no
  mesmo lugar; nenhuma outra função do app MUST ser bloqueada (Princípio III).
- **FR-204**: As chaves de acesso aos serviços MUST ser fornecidas pela autora na hora de gerar o
  APK e MUST NOT ser gravadas no repositório; sem chave, o serviço correspondente fica indisponível
  (FR-203).
- **FR-205**: A spec 001 FR-000a passa a ter três exceções à operação offline: capas por link
  (FR-035a) e as buscas online desta spec; o histórico de músicas é local e funciona offline.

#### Obras com o TMDB

- **FR-210**: O cadastro de obra MUST ter um campo de busca online que, com pelo menos 2 letras,
  mostra até 20 resultados do TMDB (filmes e séries) com capa, título e ano, pedindo os textos em
  português do Brasil e caindo para o título original quando não houver tradução.
- **FR-211**: Escolher um resultado MUST preencher título (até 120 caracteres), categoria, link da
  capa e sinopse; todos MUST continuar editáveis antes de salvar.
- **FR-212**: A categoria MUST ser inferida assim: filme → Filme; série animada com idioma original
  japonês → Anime; série não animada de Japão, Coreia do Sul, China ou Taiwan → Dorama; outra série
  → Série. A pessoa MUST poder trocar a categoria antes de salvar.
- **FR-213**: Obras passam a ter o campo opcional "Sinopse" (até 2000 caracteres), separado de
  "Observações", exibido na edição da obra; obras antigas ficam com a sinopse vazia.
- **FR-214**: A obra salva a partir do TMDB MUST ser igual a uma obra manual para todo o resto do
  app (busca, filtros, status, luas, favorito, temporada, episódio, exclusão com desfazer) e MUST
  funcionar sem internet; a capa segue FR-035a e FR-035b da spec 001.

#### Música — catálogo de álbuns

- **FR-220**: A barra inferior MUST ganhar a aba "Música". *Revisão de 2026-12-09:* a aba mostra só
  o histórico local, com um menu suspenso entre "Músicas tocadas" (separadas por dia: "Hoje",
  "Ontem" ou a data, com a hora de cada música), "Mais ouvidas", "Álbuns mais ouvidos" e
  "Artistas mais ouvidos"; as três últimas têm um segundo menu de período (7 dias, 30 dias, 12
  meses, Sempre). O catálogo de álbuns (FR-221 a FR-226) e "Guardar álbum" (FR-233, FR-233a)
  saem da interface; os álbuns já guardados continuam no banco e no backup.
- **FR-221**: A pessoa MUST poder buscar álbuns no MusicBrainz (pelo menos 2 letras, até 20 resultados
  com capa, nome e artista) e guardar um resultado na coleção.
- **FR-222**: A pessoa MUST poder cadastrar, editar e excluir álbuns à mão: nome (obrigatório, até
  120 caracteres), artista (obrigatório, até 120), capa (galeria ou link, como nas obras) e notas
  (até 2000 caracteres).
- **FR-223**: Cada álbum MUST ter status "Quero ouvir" (padrão), "Ouvindo" ou "Ouvi", avaliação de
  1 a 5 luas (removível) e favorito, com as mesmas regras visuais e de leitor de tela das obras
  (FR-036 a FR-038 da spec 001).
- **FR-224**: A coleção MUST ter busca por nome do álbum ou artista a cada letra (sem diferenciar
  maiúsculas e acentos), filtros por status e "Apenas favoritos" combináveis, "Limpar filtros" e
  exclusão com desfazer, tudo sem internet.
- **FR-225**: O app MUST avisar quando um álbum com o mesmo nome e artista já estiver na coleção,
  permitindo abrir o existente ou guardar mesmo assim.

#### Música — histórico local

- **FR-230**: Com o "Acesso a notificações" dado pela pessoa, o app MUST contar as músicas que os
  players do aparelho informam (título, artista, álbum, duração), uma vez por execução, quando a
  faixa tem mais de 30 s e toca 30 s (sem duração: 30 s; revisão de 2026-12-09), e MUST
  mostrar na seção Histórico o que está tocando agora e as 50 últimas músicas (10 de início, com
  "Ver as 50 últimas"). Cada música contada é um "scrobble".
- **FR-230a**: Só o primeiro artista do crédito MUST contar nos rankings: os nomes separados por
  vírgula, ";", "/", "e", "&", "x", "com", "with", "feat.", "ft." ou "part." ficam só com o
  primeiro ("DENNIS, Xamã e LUDMILLA" → DENNIS). As escutas gravadas antes da regra MUST ser
  reagrupadas ao abrir a aba. A linha da música continua mostrando o crédito inteiro.
- **FR-234**: A seção Histórico MUST mostrar o total de scrobbles e o top 10 de músicas e de
  artistas no período escolhido (7 dias, 30 dias, 12 meses ou Sempre; começa em 7 dias), com a
  posição, o número de scrobbles em texto e uma barra proporcional ao primeiro; a mesma música
  com outra caixa de letra ou acento no artista conta junto.
- **FR-235**: Com a contagem ligada, a capa que o player informa MUST virar uma miniatura guardada
  só no aparelho, uma por álbum (ou por música sem álbum), e aparecer nas últimas músicas, no
  "tocando agora", no top de músicas e em Álbuns (álbum guardado sem capa); "Guardar álbum" MUST
  copiar essa capa para o álbum antes de tentar o MusicBrainz (FR-233a). Sem capa, aparece a
  ilustração substituta. Apagar o histórico MUST apagar as miniaturas (as capas copiadas para
  Álbuns ficam). Pausar não troca o player acompanhado.
- **FR-231**: O acesso MUST ser pedido só a partir da seção Histórico ou de Configurações, com a
  explicação do aviso do Android e do que o app lê; o conteúdo das notificações MUST NOT ser lido
  nem guardado, e nada do histórico MUST sair do aparelho.
- **FR-232**: A contagem MUST poder ser pausada sem tirar o acesso, e o histórico MUST poder ser
  apagado de uma vez, depois de confirmar com a quantidade de músicas.
- **FR-233**: Cada música do histórico com álbum MUST oferecer "Guardar álbum", que o põe na
  coleção com status "Ouvindo" (respeitando FR-225).
- **FR-233a**: Com a busca no MusicBrainz ligada (FR-200, FR-201), "Guardar álbum" MUST procurar o mesmo
  disco (mesmo título e artista, sem diferença de acento ou caixa) e guardar a capa e a referência
  dele; sem internet, sem consentimento, sem resposta em 8 s ou sem resultado seguro, o álbum MUST
  ser guardado sem capa, sem mensagem de erro.

#### Aparência e acessibilidade

- **FR-240**: As novas telas MUST seguir o Sistema de Design da constituição (papel, grafite,
  Cormorant sem itálico, Nunito Sans, Caveat, luas em vez de estrelas, áreas de toque ≥ 48 dp,
  contraste AA) e MUST NOT usar pixel art.
- **FR-241**: Capas de resultados e de álbuns MUST seguir FR-035a e FR-035b da spec 001 (só
  HTTP/HTTPS, cache, vinheta, ilustração substituta).
- **FR-242**: A coleção de álbuns vazia MUST usar o estado vazio com o desenho da lua (FR-130 da
  spec 002), e o cabeçalho da aba Música MUST NOT repetir um desenho de referência já usado como
  cabeçalho em outra aba.

### Key Entities *(include if feature involves data)*

- **Obra** (existente): ganha o campo opcional **sinopse** (até 2000 caracteres); continua com
  título, categoria, capa, status, temporada, episódio, avaliação, favorito e observações.
- **Álbum** (novo): nome, artista, capa (arquivo copiado ou link), status de escuta, avaliação,
  favorito, notas e datas de criação, atualização e exclusão (para desfazer). Pode guardar uma
  referência ao grupo de lançamento no MusicBrainz, só para avisar repetidos.
- **Preferências de serviços online** (novo): busca no TMDB ligada ou não, busca no MusicBrainz
  ligada ou não e a contagem de músicas ligada ou pausada.
- **Escuta** (novo, no aparelho): música, artista, álbum, duração e quando foi contada.
- **Resultado de busca** (só em memória): título, ano, capa, sinopse e dados para inferir a
  categoria (obras) ou nome, artista e capa (álbuns); descartado ao sair do cadastro.
- **Tocando agora** (só em memória): a música que o player informa no momento.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-200**: Com internet, cadastrar uma obra pela busca online (abrir o cadastro, buscar,
  escolher e salvar) leva no máximo 4 toques além da digitação do nome.
- **SC-201**: Em 95% das buscas com internet estável, os resultados aparecem em até 2 segundos
  depois que a pessoa para de digitar.
- **SC-202**: Para 10 obras conhecidas (5 filmes, 2 séries, 2 animes, 1 dorama), a categoria
  inferida está certa em pelo menos 9.
- **SC-203**: Sem internet, 100% das obras e álbuns guardados continuam visíveis, buscáveis,
  filtráveis e editáveis.
- **SC-204**: Numa instalação nova, nenhum pedido sai para o TMDB ou o MusicBrainz antes de a pessoa
  ligar o serviço correspondente; depois de desligar, nenhum pedido sai em 100% dos testes.
- **SC-205**: A busca na coleção de álbuns com 500 álbuns atualiza a lista em até 500 ms a cada
  letra, como a das obras (SC-005 da spec 001).
- **SC-206**: Todas as telas novas passam na mesma auditoria de acessibilidade e de fonte em 200%
  das telas existentes.

## Assumptions

- O app é de uso pessoal e não será distribuído; a chave do TMDB é de uma conta gratuita criada
  pela própria autora e entra no APK só na hora de gerá-lo. O MusicBrainz não pede chave.
- O TMDB e o MusicBrainz (cerca de 1 pedido por segundo) bastam para uma pessoa; o app não precisa
  de servidor próprio.
- Os períodos dos rankings contam para trás a partir de agora (7, 30 e 365 dias), como nos apps
  de scrobble; "Sempre" conta tudo. O período escolhido volta a "7 dias" ao reabrir a tela.
- Acompanhar temporadas e episódios pelo TMDB fica fora desta spec; temporada e episódio
  continuam manuais.
- O histórico começa quando o acesso é dado; escutas anteriores não são importadas. Enviar as
  escutas a serviços (scrobble) fica fora do escopo; o Pano Scrobbler pode continuar fazendo isso
  em paralelo.
- O consentimento é por serviço e fica gravado no aparelho; a atualização sobre a versão anterior
  não liga nenhum serviço. O acesso às notificações é dado e tirado pela própria pessoa na tela do
  Android.
- A barra inferior passa de quatro para cinco abas; a ordem fica Início, Séries, Música, Diário,
  Casinha.
- Créditos das artes (spec 002, US5) ganham a menção de que capas e dados vêm do TMDB, do
  MusicBrainz e do Cover Art Archive, como pedem os termos desses serviços.
