# Research: Conta Google, sincronização e amizades

**Feature**: 004-conta-amizades · **Date**: 2026-12-10 · **Spec**: [spec.md](spec.md)

Cada item: decisão, por quê, alternativas descartadas. Versões exatas das bibliotecas são fixadas
na tarefa de setup, a partir das estáveis mais recentes nesse dia (como nas specs anteriores).

## R1. Entrar com Google

- **Decisão**: Credential Manager do Android (`androidx.credentials` + biblioteca `googleid`),
  opção "Sign in with Google", que devolve um token de ID do Google; esse token vira credencial do
  Firebase Auth (`GoogleAuthProvider`). O ID do cliente web vem do `google-services.json`
  (recurso `default_web_client_id` gerado pelo plugin).
- **Por quê**: é o caminho atual recomendado pelo Google para login no Android (o antigo
  `GoogleSignInClient` foi descontinuado); mostra o seletor de contas do próprio sistema (FR-301).
- **Alternativas**: FirebaseUI Auth (traz telas Material, fora do sistema de design, Princípio
  VII/XV); login por e-mail e senha (a constituição permite só Google).

## R2. Build sem `google-services.json`

- **Decisão**: o plugin `com.google.gms.google-services` só é aplicado se `app/google-services.json`
  existir; um campo `BuildConfig.HAS_ACCOUNT` diz se a conta está disponível. Sem o arquivo, o APK
  compila e a seção de conta mostra "Indisponível nesta versão do app." (mesmo padrão do TMDB sem
  chave, spec 003). O arquivo continua no `.gitignore` (FR-343).
- **Por quê**: o build de testes e o de quem clonar o repositório não podem depender de um
  arquivo privado; Princípio XIV.
- **Alternativas**: arquivo falso commitado (poderia confundir com o real e vazar o formato);
  configurar o Firebase só em código (perde o recurso do ID do cliente gerado).

## R3. Fonte da verdade e sincronização

- **Decisão**: o Room continua sendo a fonte da verdade de todas as telas. Uma camada nova
  (`core/cloud/SyncEngine`) observa mudanças locais e escreve na nuvem; ouve a coleção da pessoa
  na nuvem e aplica no Room. Escritas feitas sem internet ficam na fila do próprio Firestore (cache
  persistente do SDK), que sobrevive a reinícios. Conflito: vence a mudança com `updatedAt` maior
  (FR-333); apagar vira marca de apagado (tombstone) que se propaga.
- **Por quê**: as telas não mudam (FR-300), offline continua igual (Princípio III); a fila do SDK
  evita escrever um outbox próprio.
- **Alternativas**: Firestore como fonte da verdade (reescreveria todos os repositórios e quebraria
  o offline sem login); outbox próprio no Room (mais código, mesmo resultado).

## R4. Identidade dos registros entre aparelhos

- **Decisão**: tabela nova `sync_ref` (banco 4 → 5) mapeia cada registro sincronizável
  (`kind`, `local_id`) para um `sync_id` (UUID), com `updated_at` e `deleted`. Ela é mantida sempre,
  com ou sem login, por triggers do SQLite a cada escrita (decidido na implementação: pegam também o decaimento e a
  limpeza). Pets e itens do quarto usam a chave natural (`pet_id`, `item_id`); XP usa
  `source + key`.
- **Por quê**: ids autoincrementais colidem entre aparelhos; guardar as exclusões desde já evita
  "ressuscitar" registros ao ligar a sincronização depois (FR-333).
- **Alternativas**: coluna `sync_id` em cada tabela (migração tocando 8 tabelas e todos os DAOs).

## R5. O que sincroniza

- **Decisão**: água, refeições, obras, álbuns, histórico de músicas, XP, bichinhos, itens do
  quarto e as preferências de aparência (tema, meta de água). Nunca: diário, cadernos, medicamentos,
  doses (FR-331), consentimentos dos serviços online e o acesso a notificações (são do aparelho).
  Capas da galeria não sobem (FR-335).
- **Por quê**: segue a clarificação de 2026-12-10 e a constituição v1.7.0 (Princípio V).

## R6. Layout no Firestore e regras

- **Decisão** (detalhe em [contracts/cloud.md](contracts/cloud.md)):
  - `users/{uid}` (só a dona): e-mail, data de entrada, sincronização ligada.
  - `users/{uid}/records/{syncId}` (só a dona): um documento por registro, com `kind`, `data`,
    `updatedAt`, `deleted`.
  - `profiles/{uid}`: apelido e código; lê quem é amiga ou tem pedido com a dona.
  - `lookup/{chave}`: `code:{CÓDIGO}` e `email:{sha256(e-mail em minúsculas)}` → `uid`; só `get`
    (nunca `list`), por qualquer conta conectada.
  - `requests/{de}_{para}`, `friendships/{a}_{b}` (ids em ordem), `blocks/{quem}_{quem-foi}`.
  - `shares/{uid}/parts/{music|media|pet}`: escreve a dona; lê quem tem amizade com ela.
- Regras em `firebase/firestore.rules` (no repositório; não são segredo): criar pedido só se não
  houver bloqueio do destinatário; criar amizade só com pedido da outra pessoa; ler `shares` só com
  amizade. Uma recusa de criação de pedido aparece para a pessoa como "Não achamos ninguém com esse
  código ou e-mail." (FR-311).
- **Por quê**: sem Cloud Functions (fora do plano gratuito e da constituição), as regras são a
  única barreira; ids determinísticos permitem checar com `exists()`. O e-mail fica só como hash
  na busca, nunca legível por outra pessoa.
- **Alternativas**: Cloud Functions para pedidos e exclusão (exige plano pago e emenda); busca por
  e-mail em texto (expõe e-mails).

## R7. Código de amizade

- **Decisão**: 8 caracteres do alfabeto Crockford sem O, I, L, U (32 símbolos), gerado no aparelho
  e reservado com uma transação que cria `lookup/code:{CÓDIGO}` só se não existir (FR-302).
  Exibido como `XXXX-XXXX`; a digitação ignora hífen, espaço e caixa.
- **Por quê**: 32⁸ ≈ 10¹² combinações tornam adivinhar inviável; sem letras que se confundem.

## R8. O que a amiga vê e "tocando agora"

- **Decisão**: cada parte ligada vira um documento em `shares/{uid}/parts/`, montado no aparelho
  da dona a partir do Room: `music` (tocando agora, 50 últimas, top 10 de músicas, álbuns e
  artistas nos 4 períodos), `media` (obras sem observações), `pet` (bichinho ativo). "Tocando
  agora" é escrito quando a faixa muda e limpo depois de 5 min parada (FR-326); o resto da música
  é reescrito no máximo a cada 2 min. A tela da amiga ouve o documento enquanto está aberta e usa o
  cache do SDK quando offline, mostrando `updatedAt` (FR-327). Desligar a parte apaga o documento
  (FR-324).
- **Por quê**: um documento por parte = uma leitura por abertura de tela, cabe folgado no plano
  gratuito para duas pessoas; a dona decide o que sai, nada é calculado na nuvem.
- **Alternativas**: a amiga ler os registros crus (exporia tudo e exigiria regras por campo).

## R9. Excluir conta sem servidor

- **Decisão**: o aparelho apaga, em lotes, `records`, `shares`, `profiles`, `lookup` dela,
  pedidos e amizades em que ela aparece e os bloqueios que ela criou; por fim exclui o usuário do
  Firebase Auth. Se o Auth pedir login recente, o app pede para escolher a conta de novo e tenta
  outra vez (FR-305).
- **Por quê**: sem Cloud Functions; as regras permitem que cada uma apague o que é dela e as
  relações em que aparece.

## R10. Testes

- **Decisão**: regras puras em `:domain` (código, apelido, ids de par, junção por última
  alteração, montagem e limites das partes compartilhadas) com JUnit 5. Em `:app`, o Firebase fica
  atrás de interfaces (`AccountGateway`, `CloudStore`); os testes usam fakes em memória com
  Robolectric e Roborazzi, sem rede. As regras do Firestore têm testes próprios em
  `firebase/test/` com o emulador (Node), rodados à mão conforme o [quickstart](quickstart.md).
- **Por quê**: o SDK do Firebase não roda no Robolectric de forma confiável; Princípio IX.

## R11. Entrega e assinatura

- **Decisão**: APKs de teste enviados pelo Firebase App Distribution, com upload manual no
  console e convite por e-mail só para as duas (FR-342). A assinatura continua sendo a chave de
  depuração deste PC (`~/.android/debug.keystore`), cuja impressão SHA-1 a autora cadastra no
  Firebase para o login Google funcionar. A autora deve guardar uma cópia dessa chave: sem ela, as
  próximas versões não instalam por cima.
- **Por quê**: o celular da autora já tem dados numa instalação assinada com essa chave; trocar de
  chave obrigaria a desinstalar e perder os dados.
- **Alternativas**: chave de release nova (melhor para o futuro, mas exige reinstalar agora; pode
  virar uma spec própria); plugin Gradle do App Distribution (precisa de credencial de serviço no
  PC, mais um segredo para cuidar).

## R12. Custos e limites

- **Decisão**: plano gratuito (Spark). Estimativa para duas pessoas: ~150 escritas/dia (músicas,
  água, partes compartilhadas) e algumas centenas de leituras, muito abaixo das cotas diárias; a
  restauração de 5.000 registros cabe numa sessão (SC-306).
