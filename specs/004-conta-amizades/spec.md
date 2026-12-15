# Feature Specification: Conta Google, sincronização e amizades

**Feature Branch**: `004-conta-amizades`

**Created**: 2026-12-09

**Status**: Draft

**Input**: User description: "Conta Google, sincronização e amizades (spec 004). (1) Login opcional
com a conta Google (Firebase Auth, só Google); o app continua funcionando inteiro sem login e
offline (constituição v1.7.0, Princípio III). (2) Com login e consentimento explícito, os dados
sincronizam com o Firestore do projeto cozy-little-corner (região southamerica-east1), na conta da
própria pessoa, com regras de acesso só da dona; diário e medicamentos NUNCA saem do aparelho;
mudanças feitas offline sincronizam depois; a pessoa pode desligar a sincronização, sair da conta e
apagar tudo da nuvem. Servem para restaurar os dados num celular novo. (3) Amizade: cada pessoa tem
um código de amizade; para achar alguém é preciso o código ou o e-mail exato (sem lista pública nem
busca por nome); pedido e aceite; qualquer uma pode desfazer a amizade ou bloquear, e quem bloqueia
some sem aviso. (4) O que a amiga vê: cada pessoa libera, item por item, com interruptores que
começam desligados: música (tocando agora, músicas tocadas e mais ouvidas), séries e filmes (lista
com status e luas), e o bichinho (nome, espécie, nível e humor); diário e medicamentos nunca. A tela
da amiga mostra só o que foi liberado, e funciona com o que foi baixado por último quando estiver
offline. (5) Restrições: sem analytics, Crashlytics ou anúncios; o google-services.json não vai para
o repositório; o app é de uso das duas (a autora e uma amiga) e é enviado em particular pelo
Firebase App Distribution, sem loja nem link público; a conta Firebase e as chaves são criadas pela
própria autora. (6) Atualizar art/README.md (desenhos gerados por IA; decisão sobre licenças não
comerciais e a ressalva da ToffeeCraft) e o FR-000f da spec 001, que hoje proíbe nuvem."

## Clarifications

### Session 2026-12-10

- Q: Como a amiga vê o seu nome? → A: Por um apelido escolhido no app (sugerido a partir do
  primeiro nome da conta Google, editável); o nome completo e o e-mail não vão para o perfil.
- Q: Água e refeições vão para a conta quando a sincronização está ligada? → A: Sim, só na conta
  da própria pessoa; nunca aparecem para amizades.
- Q: "Apagar meus dados da nuvem" também exclui a conta? → A: Não; são duas opções: "Apagar meus
  dados da nuvem" (mantém conta e amizades) e "Excluir minha conta" (apaga tudo, inclusive código,
  amizades e bloqueios, e desconecta).
- Q: Há notificação de pedido de amizade ou de aceite? → A: Não por enquanto; o pedido aparece ao
  abrir o app, com uma marquinha em Configurações e no cartão do Início.
- Q: Onde a amiga aparece no dia a dia? → A: Num cartão no Início (bichinho e o que está tocando,
  conforme o que ela liberou), que abre a tela dela; pedidos, código e compartilhamento ficam em
  Configurações. A barra de baixo continua com 5 abas.

## User Scenarios & Testing *(mandatory)*

O app é usado por duas pessoas: a autora e uma amiga que mora em outra cidade. A conta existe para
as duas ficarem mais próximas (ver o que a outra está ouvindo, assistindo e como está o bichinho) e,
de quebra, para não perder os dados ao trocar de celular. Quem não entra na conta usa o app inteiro
como hoje.

### User Story 1 - Entrar com a conta Google, sem perder nada de quem não entra (Priority: P1)

Em Configurações, a pessoa toca em "Entrar com Google", escolhe a conta no seletor do próprio
Android e volta ao app já conectada. O app sugere um apelido (o primeiro nome da conta), que ela
pode trocar, e mostra o código de amizade dela. Nada muda nas outras
telas. Quem nunca entra continua usando tudo, inclusive sem internet. Sair da conta é um toque, e os
dados do aparelho continuam lá.

**Why this priority**: É a base de tudo (sincronização e amizades dependem dela) e, sozinha, já
prova que o login não atrapalha quem não quer usar.

**Independent Test**: Instalar o app, usar sem login (registrar água, diário, obra), entrar com a
conta Google, confirmar que tudo continua igual e que aparecem o apelido e o código; sair e confirmar
que os dados do aparelho continuam.

**Acceptance Scenarios**:

1. **Given** o app sem conta, **When** a pessoa usa qualquer tela, **Then** nada pede login e tudo
   funciona, com ou sem internet.
2. **Given** Configurações, **When** a pessoa toca em "Entrar com Google" e escolhe uma conta,
   **Then** o app pede um apelido (já preenchido com o primeiro nome da conta) e depois mostra o
   apelido e um código de amizade de 8 caracteres.
3. **Given** a pessoa conectada, **When** toca em "Sair da conta" e confirma, **Then** volta ao
   estado sem conta e todos os registros do aparelho continuam lá.
4. **Given** sem internet, **When** a pessoa toca em "Entrar com Google", **Then** o app diz que
   precisa de internet para entrar, sem travar nem perder nada.

---

### User Story 2 - Pedido de amizade com a amiga (Priority: P1)

A autora manda o próprio código para a amiga (por mensagem, fora do app). A amiga, conectada, toca
em "Adicionar amiga", digita o código (ou o e-mail exato da autora) e envia o pedido. A autora vê o
pedido em "Amizades", com o apelido de quem pediu, e aceita. As duas passam a aparecer na lista de
amizades uma da outra. Qualquer uma pode desfazer a amizade ou bloquear a outra.

**Why this priority**: É o motivo do app ter conta. Junto com a US1, forma o MVP social.

**Independent Test**: Com duas contas em dois aparelhos, enviar um pedido pelo código, aceitar,
ver as duas na lista; desfazer; mandar de novo pelo e-mail; bloquear e confirmar que a bloqueada
não consegue mais achar nem pedir.

**Acceptance Scenarios**:

1. **Given** as duas conectadas, **When** a amiga digita o código certo e envia, **Then** a autora
   vê uma marquinha em Configurações e no Início e, em "Amizades", "Pedido de amizade de
   {apelido}" com "Aceitar" e "Recusar".
2. **Given** um pedido pendente, **When** a autora aceita, **Then** as duas aparecem na lista de
   amizades uma da outra.
3. **Given** um código ou e-mail que não existe, **When** a pessoa envia, **Then** o app diz
   "Não achamos ninguém com esse código ou e-mail.", sem revelar nada além disso.
4. **Given** duas amigas, **When** uma toca em "Desfazer amizade" e confirma, **Then** a amizade
   some para as duas e nada mais é compartilhado entre elas.
5. **Given** duas pessoas, **When** uma bloqueia a outra, **Then** a amizade some, a bloqueada não
   recebe aviso e, ao procurar pelo código ou e-mail de quem bloqueou, vê a mesma resposta de quem
   não existe.

---

### User Story 3 - Escolher o que a amiga vê e ver o que ela liberou (Priority: P2)

Em "O que minhas amizades veem", a pessoa liga, um por um, os interruptores de Música, Séries e
filmes e Bichinho. Todos começam desligados. Na lista de amizades, tocar na amiga abre a tela dela,
com só as partes que ela liberou: o que está tocando agora e as músicas tocadas e mais ouvidas; a
lista de séries e filmes com status e luas; o bichinho com nome, espécie, nível e humor. Diário e
medicamentos nunca aparecem, nem existe opção para isso. No Início, um cartão mostra a amiga (o
bichinho dela e o que está tocando, se ela liberou) e abre a tela dela. Sem internet, a tela da amiga mostra o que
foi baixado da última vez, com a data.

**Why this priority**: Dá sentido à amizade. Depende das US1 e US2.

**Independent Test**: Com duas amigas, ligar só "Bichinho" numa conta e conferir na outra que só o
bichinho aparece; ligar "Música", tocar uma música e ver "tocando agora" na outra; desligar e ver a
parte sumir; abrir a tela da amiga sem internet.

**Acceptance Scenarios**:

1. **Given** uma conta nova, **When** a pessoa abre "O que minhas amizades veem", **Then** os três
   interruptores estão desligados e a explicação diz que diário e medicamentos nunca são
   compartilhados.
2. **Given** a autora com só "Bichinho" ligado, **When** a amiga abre a tela da autora, **Then**
   vê o bichinho e, no lugar de música e séries, nada (sem dizer que existem).
3. **Given** "Música" ligada e uma música tocando no aparelho da autora, **When** a amiga abre a
   tela da autora, **Then** vê "tocando agora" com música e artista em até 1 minuto.
4. **Given** um interruptor ligado, **When** a dona desliga, **Then** aquela parte some da tela da
   amiga na próxima atualização, e o que estava guardado dela na nuvem é apagado.
5. **Given** a amiga sem internet, **When** abre a tela da autora, **Then** vê o último conteúdo
   baixado com "Atualizado em {data e hora}".
6. **Given** uma amizade aceita, **When** a pessoa abre o Início, **Then** vê o cartão da amiga
   com o apelido e, conforme o que a amiga liberou, o bichinho e o que está tocando; tocar abre a
   tela da amiga.

---

### User Story 4 - Guardar os dados na conta para trocar de celular (Priority: P3)

Conectada, a pessoa liga "Guardar meus dados na conta", depois de ler o que vai e o que não vai
(diário e medicamentos ficam só no aparelho). A partir daí, o que ela registra vai para a conta
quando houver internet. Num celular novo, ao entrar com a mesma conta e ligar a opção, os dados
voltam. A qualquer momento ela pode desligar a opção ou apagar tudo da nuvem.

**Why this priority**: Útil, mas o app já tem a transferência direta entre aparelhos (FR-000f da
spec 001); o centro desta spec é a amizade.

**Independent Test**: Ligar a opção, registrar água e uma obra, entrar com a mesma conta num
segundo aparelho, ligar a opção e ver os registros aparecerem (sem o diário e sem os medicamentos);
apagar tudo da nuvem e confirmar que o segundo aparelho não recebe mais nada.

**Acceptance Scenarios**:

1. **Given** a pessoa conectada, **When** liga "Guardar meus dados na conta", **Then** antes de
   enviar qualquer coisa o app mostra a lista do que vai (água, refeições, séries e filmes,
   músicas, bichinho e progresso, preferências) e do que nunca vai (diário e medicamentos), com
   "Ligar" e "Agora não".
2. **Given** a opção ligada e sem internet, **When** a pessoa registra água, **Then** o registro
   fica no aparelho e vai para a conta quando a internet voltar, sem aviso de erro.
3. **Given** um celular novo, sem dados, **When** a pessoa entra com a mesma conta e liga a opção,
   **Then** os dados da conta aparecem no aparelho.
4. **Given** a opção ligada, **When** a pessoa toca em "Apagar meus dados da nuvem" e confirma,
   **Then** os dados sincronizados e o que as amizades viam são apagados, a opção desliga, a conta
   e as amizades continuam, e os dados do aparelho continuam.
5. **Given** a pessoa conectada, **When** toca em "Excluir minha conta" e confirma, **Then** tudo
   dela na nuvem é apagado, inclusive código, amizades, pedidos e bloqueios, o app volta ao estado
   sem conta e os dados do aparelho continuam.

---

### Edge Cases

- **Aparelho e nuvem com dados ao ligar a sincronização**: o app junta os dois, e quando o mesmo
  registro existe nos dois lados fica a versão alterada por último; nada é apagado nessa junção.
- **Mesma conta em dois aparelhos ao mesmo tempo**: cada mudança vale pela hora em que foi feita
  (a mais recente ganha) e um registro apagado num aparelho some no outro.
- **Login cancelado** no seletor do Android: volta para Configurações sem mensagem de erro.
- **Conta Google removida do aparelho ou sessão expirada**: o app volta ao estado sem conta, mantém
  os dados do aparelho e pede para entrar de novo só quando a pessoa abrir as telas de conta.
- **Pedido para si mesma** (o próprio código): "Esse é o seu código."
- **Pedido repetido** ou para quem já é amiga: não cria outro; mostra o estado atual.
- **As duas pedem uma à outra ao mesmo tempo**: vira amizade direto, sem pedir para aceitar.
- **Pedido para quem bloqueou**: mesma resposta de quem não existe; quem bloqueou não vê nada.
- **Desbloquear**: em "Bloqueadas", a pessoa pode desbloquear; a amizade não volta sozinha, é
  preciso um pedido novo.
- **Interruptor ligado sem internet**: fica ligado no aparelho e o conteúdo vai quando a internet
  voltar.
- **Contagem de músicas pausada ou sem acesso a notificações**: com "Música" ligada, a amiga vê
  só o que já foi contado, sem "tocando agora".
- **Sair da conta com mudanças ainda não enviadas**: o app avisa quantas mudanças ainda não foram
  e pergunta se quer sair mesmo assim; os dados do aparelho nunca são apagados ao sair.
- **Apagar a nuvem sem internet**: o app diz que precisa de internet e não muda nada.
- **Muitas músicas**: a amiga vê no máximo as 50 últimas e o top 10 do período escolhido.

## Requirements *(mandatory)*

### Functional Requirements

#### Conta

- **FR-300**: O app MUST funcionar por inteiro sem conta e sem internet; nenhuma tela além das de
  conta e amizades MUST pedir login (constituição, Princípio III).
- **FR-301**: Em Configurações, a pessoa MUST poder entrar só com a conta Google, pelo seletor de
  contas do próprio Android, e sair a qualquer momento; sair MUST NOT apagar dados do aparelho.
- **FR-302**: Ao entrar pela primeira vez, a conta MUST ganhar um código de amizade único de 8
  caracteres, sem letras que se confundem (O/0, I/1), que a pessoa pode copiar ou compartilhar.
- **FR-303**: Com a pessoa conectada, Configurações MUST mostrar o apelido, o e-mail da conta (só
  para ela), o código de amizade e os botões "Amizades", "O que minhas amizades veem", "Guardar
  meus dados na conta", "Sair da conta" e "Excluir minha conta".
- **FR-304**: Ao entrar pela primeira vez, o app MUST pedir um apelido de 1 a 30 caracteres, já
  preenchido com o primeiro nome da conta Google, editável depois em Configurações. As amizades MUST
  ver só o apelido; o nome completo da conta Google MUST NOT ir para o perfil.
- **FR-305**: "Excluir minha conta" (com confirmação, precisa de internet) MUST apagar tudo da
  pessoa na nuvem (perfil, código, amizades, pedidos, bloqueios, dados sincronizados e o que as
  amizades viam) e voltar ao estado sem conta; os dados do aparelho continuam.

#### Amizades

- **FR-310**: A pessoa MUST poder enviar pedido de amizade digitando o código ou o e-mail exato de
  outra conta; MUST NOT existir lista pública de pessoas nem busca por nome ou parte do texto.
- **FR-311**: Código ou e-mail sem conta, ou de quem bloqueou quem procura, MUST receber a mesma
  resposta: "Não achamos ninguém com esse código ou e-mail."
- **FR-312**: Quem recebe um pedido MUST vê-lo em "Amizades" com o apelido de quem pediu e poder
  aceitar ou recusar; recusar MUST NOT avisar quem pediu. Pedidos pendentes MUST ser sinalizados
  por uma marquinha em Configurações e no cartão de amizades do Início, ao abrir o app; não há
  notificação do sistema para pedidos nem aceites.
- **FR-313**: A amizade MUST existir só depois do aceite; pedidos cruzados entre as mesmas duas
  pessoas MUST virar amizade direto.
- **FR-314**: Qualquer uma das duas MUST poder desfazer a amizade (com confirmação), e a partir daí
  nada MUST ser compartilhado entre elas.
- **FR-315**: Qualquer pessoa MUST poder bloquear outra (amiga, quem pediu ou por código/e-mail):
  a amizade e os pedidos entre as duas somem, a bloqueada não recebe aviso e não consegue mais
  achar nem pedir a quem bloqueou. Em "Bloqueadas" MUST dar para desbloquear.
- **FR-316**: A lista de amizades MUST mostrar o apelido de cada amiga e, se ela liberou música, o
  que está tocando agora.
- **FR-317**: Com ao menos uma amizade, o Início MUST mostrar um cartão por amiga com o apelido e,
  conforme o que ela liberou, o bichinho dela e o que está tocando; tocar abre a tela da amiga.
  Sem amizades, o cartão MUST NOT aparecer. A barra de baixo MUST continuar com 5 abas.

#### O que as amizades veem

- **FR-320**: A pessoa MUST ter três interruptores, todos desligados no começo: "Música", "Séries e
  filmes" e "Bichinho". Diário, medicamentos, água e refeições MUST NOT ter interruptor e MUST NOT
  ser mostrados a ninguém.
- **FR-321**: Com "Música" ligada, as amizades MUST ver o que está tocando agora (música e
  artista), as 50 últimas músicas contadas e o top 10 de músicas, álbuns e artistas, com o mesmo
  menu de período da aba Música (spec 003 FR-220, FR-234).
- **FR-322**: Com "Séries e filmes" ligado, as amizades MUST ver a lista de obras com capa, título,
  tipo, status, luas e favorito; observações MUST NOT ser mostradas.
- **FR-323**: Com "Bichinho" ligado, as amizades MUST ver o bichinho ativo com nome, espécie, nível
  e humor, desenhado no mesmo estilo do cartão do Início.
- **FR-324**: Desligar um interruptor MUST apagar da nuvem o conteúdo daquela parte e tirá-la da
  tela das amizades na próxima atualização.
- **FR-325**: A tela da amiga MUST mostrar só as partes liberadas, sem indicar as que estão
  desligadas; sem nenhuma liberada, MUST dizer "{apelido} ainda não compartilhou nada."
- **FR-326**: "Tocando agora" MUST chegar à tela da amiga em até 1 minuto depois da música
  começar, enquanto as duas estiverem com internet; quando a música para, MUST sumir em até 5
  minutos.
- **FR-327**: Sem internet, a tela da amiga MUST mostrar o último conteúdo baixado com
  "Atualizado em {data e hora}".

#### Guardar os dados na conta

- **FR-330**: "Guardar meus dados na conta" MUST começar desligada e só ligar depois que a pessoa
  vê o que vai (água, refeições, séries e filmes, histórico de músicas, álbuns guardados, bichinho e
  progresso, itens do quarto, preferências) e o que nunca vai (diário e medicamentos), e toca em
  "Ligar" (constituição, Princípio V).
- **FR-331**: Diário (notas, lembretes, listas e cadernos) e medicamentos (cadastros e doses) MUST
  NOT sair do aparelho em nenhuma situação, com ou sem conta, com ou sem sincronização.
- **FR-332**: Com a opção ligada, as mudanças MUST ir para a conta quando houver internet; feitas
  sem internet, MUST ficar no aparelho e ir depois, sem mensagem de erro.
- **FR-333**: Ao ligar a opção num aparelho que já tem dados e numa conta que também tem, o app
  MUST juntar os dois, ficando a versão alterada por último quando o mesmo registro existir nos
  dois lados; apagar num aparelho MUST apagar nos outros.
- **FR-334**: A pessoa MUST poder desligar a opção (os dados da nuvem ficam, nada mais é enviado) e
  "Apagar meus dados da nuvem" (com confirmação): apaga tudo o que é dela na nuvem, inclusive o que
  as amizades viam, e desliga a opção; os dados do aparelho continuam.
- **FR-335**: Capas escolhidas da galeria MUST NOT ir para a nuvem; obras com capa da galeria vão
  sem capa e ganham a ilustração substituta no outro aparelho; capas por link vão como link.
- **FR-336**: Os dados de cada pessoa na nuvem MUST ser acessíveis só por ela; as amizades MUST ler
  só o que foi liberado nos interruptores, e só enquanto a amizade existir.

#### Transparência, privacidade e entrega

- **FR-340**: O texto de "Seus dados" em Configurações MUST passar a dizer o que vai para a conta
  quando a pessoa entra e liga as opções, e repetir que diário e medicamentos nunca saem.
- **FR-341**: O app MUST NOT conter analytics, relatórios de falhas enviados a terceiros, anúncios
  ou qualquer rastreamento.
- **FR-342**: O app MUST continuar sendo enviado em particular, sem custo, só à autora e à amiga,
  por convite de e-mail (sem loja e sem link público), conforme a constituição (Princípio XIV).
- **FR-343**: Os arquivos de configuração e chaves do serviço de conta MUST NOT entrar no
  repositório; a conta do serviço e as chaves são criadas pela autora.
- **FR-344**: O FR-000f da spec 001 MUST ser revisado para permitir a sincronização desta spec
  (opcional, na conta da pessoa, sem diário e medicamentos), mantendo fora do backup automático do
  sistema.
- **FR-345**: O `art/README.md` MUST registrar que os quatro desenhos de referência foram gerados
  por IA (declaração da autora de 2026-12-09) e a decisão sobre as licenças não comerciais e a
  ressalva da ToffeeCraft para o envio particular à amiga.
- **FR-346**: As telas novas MUST seguir o sistema de design (cores por tela da spec 002/003,
  alvos de 48 dp, TalkBack, fonte grande) e as mensagens de erro de rede MUST ser frases curtas e
  gentis, sem códigos técnicos.

### Key Entities *(include if feature involves data)*

- **Conta**: a pessoa conectada; apelido, e-mail da conta Google (só para ela e para a busca
  exata), código de amizade, data de entrada, se a sincronização está ligada.
- **Pedido de amizade**: quem pediu, para quem, quando, estado (pendente, aceito, recusado).
- **Amizade**: par de contas que aceitaram; desde quando.
- **Bloqueio**: quem bloqueou quem e quando; visível só para quem bloqueou.
- **Compartilhamento**: os três interruptores de uma conta (música, séries e filmes, bichinho).
- **Retrato compartilhado**: o que a dona liberou, como as amizades veem (tocando agora, últimas
  músicas, rankings, lista de obras, bichinho), com a hora da última atualização.
- **Cópia na conta**: os registros sincronizados de uma pessoa (sem diário e medicamentos), com a
  hora da última mudança de cada um e marcas de apagado.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-300**: Sem conta, 100% das funções das specs 001 a 003 continuam funcionando, inclusive sem
  internet (mesmos testes de antes passando).
- **SC-301**: Entrar com a conta Google leva menos de 30 segundos e no máximo 3 toques a partir de
  Configurações.
- **SC-302**: A amiga consegue fazer amizade com a autora a partir do código em menos de 1 minuto,
  sem ajuda.
- **SC-303**: Em 100% dos testes, nenhum dado do diário ou dos medicamentos aparece na nuvem nem na
  tela de uma amiga.
- **SC-304**: Uma conta nova não mostra nada a ninguém até a dona ligar um interruptor (verificado
  em 100% dos casos).
- **SC-305**: "Tocando agora" aparece na tela da amiga em até 1 minuto em 9 de cada 10 músicas
  tocadas com as duas online.
- **SC-306**: Num celular novo, os dados sincronizados voltam por completo em menos de 2 minutos
  para até 5.000 registros.
- **SC-307**: Mudanças feitas offline chegam à conta em até 1 minuto depois da internet voltar.
- **SC-308**: Depois de "Apagar meus dados da nuvem", nenhum dado da pessoa fica legível na nuvem
  nem na tela das amizades.

## Assumptions

- O app é usado por duas pessoas (a autora e uma amiga); não há metas de escala além disso, mas
  nada no desenho impede uma terceira amiga se a constituição for emendada.
- O serviço de conta usado é o projeto Firebase `cozy-little-corner`, já criado pela autora em
  2026-12-09, com o banco na região `southamerica-east1` (constituição v1.7.0); o arquivo de
  configuração fica fora do repositório.
- A entrega à amiga é pelo Firebase App Distribution, por convite de e-mail; a amiga instala pelo
  app de testes dele. Se o Android ainda pedir os passos de "configurações restritas" para o acesso
  a notificações, isso fica documentado no guia de instalação; não é requisito desta spec.
- Água e refeições vão para a conta da própria pessoa quando a sincronização é ligada, mas nunca
  aparecem para amizades.
- O e-mail só é usado para a busca exata de amizade e nunca é mostrado a ninguém; as amigas veem
  o apelido uma da outra.
- Os álbuns guardados (sem interface desde a revisão de 2026-12-09 da spec 003) vão para a conta,
  mas não têm interruptor de compartilhamento.
- "Tocando agora" usa a mesma leitura do player da spec 003; nada novo é lido do aparelho.
- A data de corte para "mais ouvidas" na tela da amiga segue o relógio de quem compartilha.
- Notificações do sistema (pedido novo, aceite, amiga ouvindo algo) ficam fora desta spec; exigiriam
  outro serviço e uma emenda na constituição.
