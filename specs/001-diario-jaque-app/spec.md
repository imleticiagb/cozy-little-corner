# Feature Specification: Diário Jaque — aplicativo completo (RF01 a RF30)

**Feature Branch**: `001-diario-jaque-app`

**Created**: 2026-12-05

**Status**: Draft

**Input**: User description: "Especifique o aplicativo móvel completo de autocuidado, diário,
catálogo cultural e bichinho virtual, cobrindo integralmente os requisitos RF01 a RF30 com
critérios de aceitação verificáveis e suporte offline total" (texto integral dos requisitos
RF01–RF30 reproduzido nos requisitos funcionais abaixo).

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Abrir o app e ver o dia (Priority: P1)

A pessoa abre o Diário Jaque e vê, numa tela calma, a data de hoje por extenso e um resumo
curto do dia: doses de medicamento tomadas e pendentes, quanto de água já bebeu, refeições
registradas e lembretes de hoje. Dali ela chega às quatro áreas do app pela barra inferior ou
por atalhos rápidos.

**Why this priority**: é a porta de entrada e a estrutura de navegação de todos os outros
módulos; sem ela nenhum módulo é alcançável.

**Independent Test**: instalar o app em um aparelho sem internet, abrir, conferir a data e o
resumo (vazio ou preenchido) e navegar pelas quatro áreas pela barra e pelos atalhos.

**Acceptance Scenarios**:

1. **Given** hoje é 5 de dezembro de 2026 (sábado), **When** a pessoa abre o app, **Then** a tela
   inicial mostra "sábado, 5 de dezembro de 2026".
2. **Given** existem 2 de 3 doses tomadas, 1200 de 2000 ml de água, 2 refeições e 1 lembrete para
   hoje, **When** a tela inicial é exibida, **Then** o resumo mostra "2 de 3 doses", "1200 ml de
   2000 ml (60%)", "2 refeições" e o título do lembrete, sem passar de 7 itens antes da rolagem.
3. **Given** a tela inicial aberta, **When** a pessoa toca em Séries, Diário ou Casinha na barra
   inferior, **Then** a área correspondente aparece com crossfade de 300 ms, sem deslize lateral.
4. **Given** a tela inicial aberta, **When** a pessoa toca no atalho "+200 ml de água", **Then** o
   registro de água de hoje aumenta 200 ml sem sair da tela inicial.
5. **Given** a redução de movimento do sistema está ativa, **When** a pessoa troca de área,
   **Then** a troca ocorre sem animação de deslocamento ou desfoque.

---

### User Story 2 - Acompanhar medicamentos (Priority: P1)

A pessoa cadastra seus medicamentos com nome e horários, marca cada dose como tomada e consulta
dias anteriores para lembrar o que já tomou. Um aviso acolhedor deixa claro que o app só
organiza, não orienta.

**Why this priority**: é a funcionalidade de autocuidado com maior impacto no dia a dia e
exige regras de segurança da constituição (Princípio X).

**Independent Test**: cadastrar um medicamento com dois horários, marcar uma dose, fechar e
reabrir o app, navegar para ontem e para hoje e conferir os estados.

**Acceptance Scenarios**:

1. **Given** nenhum medicamento cadastrado, **When** a pessoa cadastra "Vitamina D" às 08:00,
   **Then** a lista de hoje mostra "Vitamina D — 08:00 — pendente".
2. **Given** a dose das 08:00 pendente, **When** a pessoa marca como tomada, **Then** o estado
   muda para "tomada" com ícone e texto (não apenas cor) e permanece após reabrir o app.
3. **Given** doses registradas em dias anteriores, **When** a pessoa navega para 3 dias atrás,
   **Then** vê as doses daquele dia com seus estados de tomada ou pendente.
4. **Given** a tela de medicamentos aberta, **When** a pessoa rola a lista, **Then** o aviso de
   que o app é apenas um organizador pessoal continua legível e acessível na tela.
5. **Given** um medicamento com histórico, **When** a pessoa o exclui e confirma, **Then** ele
   some dos dias futuros e o histórico dos dias passados continua visível.

---

### User Story 3 - Registrar água (Priority: P1)

A pessoa define sua meta diária, registra água com toques rápidos e vê uma mancha de aquarela
se preencher conforme se aproxima da meta. Ela consulta dias anteriores.

**Why this priority**: é o registro mais frequente e o atalho principal da tela inicial.

**Independent Test**: registrar +400, +200 e −200 ml, conferir ml e percentual, alterar a meta,
consultar o histórico de ontem.

**Acceptance Scenarios**:

1. **Given** primeiro uso, **When** a pessoa abre a tela de água, **Then** a meta é 2000 ml e o
   consumo de hoje é 0 ml (0%).
2. **Given** 0 ml hoje, **When** a pessoa toca +400 e depois +200, **Then** o total é 600 ml (30%).
3. **Given** 100 ml hoje, **When** a pessoa toca −200, **Then** o total vai para 0 ml, nunca
   negativo.
4. **Given** meta de 2000 ml e 2400 ml registrados, **When** a tela é exibida, **Then** mostra
   "2400 ml de 2000 ml (120%)" e a aquarela aparece completa.
5. **Given** dias com registros, **When** a pessoa abre o histórico, **Then** vê cada dia com
   total em ml, meta daquele dia e percentual, do mais recente para o mais antigo.
6. **Given** um dia passado selecionado, **When** a pessoa toca +200, **Then** o total daquele
   dia (e não o de hoje) aumenta 200 ml.

---

### User Story 4 - Escrever no diário (Priority: P2)

A pessoa cria notas, lembretes e listas de tarefas, organiza em cadernos opcionais e datas,
filtra por tipo e encontra registros de um dia pelo calendário mensal.

**Why this priority**: é o núcleo "diário" do produto, mas não depende dos módulos de saúde.

**Independent Test**: criar uma nota no caderno "Sonhos" para ontem, uma lista com 3 itens e um
lembrete para hoje; usar filtros de tipo, o filtro "Concluídos" e o calendário.

**Acceptance Scenarios**:

1. **Given** o diário vazio, **When** a pessoa cria uma nota com título e texto, **Then** a nota
   aparece na lista do diário.
2. **Given** uma lista "Mercado" com 3 itens, **When** a pessoa marca os 3 itens, **Then** a lista
   passa a aparecer no filtro "Concluídos".
3. **Given** registros de vários tipos, **When** a pessoa toca no filtro "Lembretes", **Then** só
   lembretes são exibidos.
4. **Given** registros em 3 dias de dezembro, **When** a pessoa abre o calendário, **Then** esses
   3 dias têm um ponto suave e os demais não.
5. **Given** o calendário aberto, **When** a pessoa toca em um dia, **Then** o calendário fecha e
   a lista mostra apenas registros daquele dia, com indicação visível do filtro ativo e opção
   de limpá-lo.
6. **Given** uma nota criada com caderno "Sonhos" e data 01/12, **When** a pessoa edita e remove o
   caderno, **Then** a nota continua salva, sem caderno, na mesma data.
7. **Given** um lembrete "Ligar para a vó" para hoje às 18:00 e permissão concedida, **When**
   chegam 18:00 com o app fechado e o aparelho offline, **Then** aparece uma notificação com o
   título e, ao tocá-la, o lembrete abre no diário.
8. **Given** esse lembrete, **When** a pessoa o marca como concluído às 17:00, **Then** nenhuma
   notificação é exibida às 18:00.

---

### User Story 5 - Cuidar do bichinho e ganhar XP (Priority: P2)

A pessoa visita a Casinha, vê seu bichinho e os indicadores Nível, Humor, Fome, Carinho e
Descanso, e cuida dele com quatro ações. Cada hábito de autocuidado registrado no app rende XP
e, a cada 150 XP, um novo bichinho da coleção é desbloqueado.

**Why this priority**: é o motor de motivação do app; depende dos módulos de hábitos para
gerar XP, mas as ações de cuidado já são testáveis isoladamente.

**Independent Test**: realizar ações de cuidado e de autocuidado, conferir os ganhos de XP e os
limites diários, alcançar 150 XP e conferir o desbloqueio e a troca de bichinho ativo.

**Acceptance Scenarios**:

1. **Given** primeiro uso, **When** a pessoa abre a Casinha, **Then** vê o primeiro bichinho da
   coleção, nível 1, 0 XP e os cinco indicadores.
2. **Given** Fome em 60, **When** a pessoa toca "Alimentar", **Then** Fome sobe para 85 com um
   feedback visual suave e sem confete ou bounce.
3. **Given** 145 XP acumulados, **When** a pessoa marca uma dose como tomada (+5 XP), **Then** o
   total chega a 150 XP, o segundo bichinho é desbloqueado e uma mensagem gentil o apresenta.
4. **Given** dois bichinhos desbloqueados, **When** a pessoa escolhe o segundo como ativo,
   **Then** a tela inicial e a Casinha passam a mostrar o segundo bichinho.
5. **Given** o limite diário de XP de "registrar refeição" já atingido, **When** a pessoa registra
   outra refeição, **Then** a refeição é salva normalmente e nenhum XP adicional é concedido.
6. **Given** a pessoa não abre o app por 30 dias, **When** volta, **Then** XP, nível, bichinhos,
   roupas e decoração estão intactos e nenhum indicador está abaixo do piso "tranquilo".
7. **Given** a tela inicial, **When** é exibida, **Then** o cartão do bichinho ativo mostra
   ilustração, nome, nível e indicador de XP até o próximo nível.

---

### User Story 6 - Registrar refeições (Priority: P3)

A pessoa registra o que comeu, o tipo de refeição, o dia e o horário, e consulta o histórico.

**Why this priority**: complementa o autocuidado, com fluxo simples e baixo risco.

**Independent Test**: registrar café da manhã e almoço hoje e um jantar ontem; conferir a ordem
e o filtro por dia.

**Acceptance Scenarios**:

1. **Given** a tela de refeições, **When** a pessoa abre o seletor de tipo, **Then** vê exatamente
   café da manhã, almoço, lanche, jantar e ceia.
2. **Given** um novo registro, **When** a pessoa não altera data e horário, **Then** são usados o
   dia e a hora atuais.
3. **Given** refeições em vários dias, **When** o histórico é exibido, **Then** aparecem agrupadas
   por dia (mais recente primeiro) e, dentro do dia, em ordem de horário.
4. **Given** o histórico, **When** a pessoa filtra por um dia, **Then** só as refeições daquele
   dia aparecem.

---

### User Story 7 - Catálogo de filmes, séries, doramas e animes (Priority: P3)

A pessoa cadastra obras com capa, status, temporada e episódio, avalia, marca favoritas e
encontra tudo com busca e filtros.

**Why this priority**: é um catálogo independente dos hábitos de saúde.

**Independent Test**: cadastrar 4 obras (uma de cada categoria), com e sem capa, avaliar,
favoritar e combinar busca e filtros.

**Acceptance Scenarios**:

1. **Given** a área Séries, **When** a pessoa cadastra o anime "Mushishi", status "Assistindo",
   temporada 1, episódio 7, **Then** a obra aparece na lista com esses dados.
2. **Given** a pessoa escolhe uma imagem da galeria como capa, **When** a obra é exibida, **Then**
   a capa aparece com vinheta radial esfumada e continua visível mesmo se a imagem original for
   apagada do aparelho.
3. **Given** uma obra sem avaliação, **When** a pessoa toca na quarta lua, **Then** quatro luas
   ficam preenchidas e o leitor de tela anuncia "avaliação 4 de 5".
4. **Given** uma obra não favorita, **When** a pessoa toca em favoritar, **Then** a animação do
   traço circular em coral toca uma vez e o estado favorito também fica indicado pela forma do
   ícone.
5. **Given** 20 obras cadastradas, **When** a pessoa digita "mus" na busca, **Then** a lista se
   atualiza a cada caractere, ignorando maiúsculas e acentos.
6. **Given** filtros Categoria = Anime e Dorama, Status = Assistindo e "Apenas favoritos",
   **When** aplicados, **Then** só aparecem animes ou doramas que estão sendo assistidos e são
   favoritos.
7. **Given** nenhuma obra corresponde à busca, **When** a lista fica vazia, **Then** aparece o
   estado vazio noturno com uma frase curta.

---

### User Story 8 - Vestir o bichinho e decorar a Casinha (Priority: P3)

Conforme o nível sobe, a pessoa ganha roupinhas e acessórios para o bichinho; com marcos de XP,
ganha itens de decoração para posicionar na Casinha.

**Why this priority**: recompensas de longo prazo que dependem do sistema de XP (US5).

**Independent Test**: com XP suficiente, vestir uma roupa, trocar de bichinho, posicionar e
remover itens de decoração, reabrir o app e conferir.

**Acceptance Scenarios**:

1. **Given** nível 1, **When** a pessoa abre o guarda-roupa, **Then** vê os itens iniciais
   liberados e os demais bloqueados com o nível necessário indicado em texto.
2. **Given** um item liberado, **When** a pessoa o veste no bichinho, **Then** a ilustração na
   Casinha e no cartão da tela inicial mostra o item.
3. **Given** os itens iniciais de decoração, **When** a pessoa posiciona a luminária de lua num
   ponto do cenário, **Then** o item fica naquela posição após reabrir o app.
4. **Given** 400 XP acumulados, **When** a pessoa abre a decoração, **Then** os itens dos marcos
   de 200 e 400 XP estão liberados.

---

### Edge Cases

- **Virada do dia**: com o app aberto à meia-noite, a tela inicial passa a mostrar o novo dia e
  os resumos zerados do novo dia na próxima vez que a tela é exibida ou ao retornar ao app.
- **Água**: remover mais do que o total do dia resulta em 0 ml; meta fora da faixa permitida
  (250 a 10 000 ml) é recusada com mensagem; consumo acima de 10 000 ml num dia é recusado.
- **Água e meta**: alterar a meta vale para hoje e dias futuros; dias passados mantêm a meta
  vigente naquele dia.
- **Medicamentos**: medicamento criado hoje não aparece em dias anteriores à sua criação; doses
  de dias futuros são visíveis, mas não podem ser marcadas; nomes vazios são recusados.
- **XP e desmarcação**: desmarcar uma dose, remover água ou excluir um registro não retira XP
  já concedido; marcar de novo a mesma dose no mesmo dia não concede XP outra vez.
- **Exclusões**: toda exclusão pede confirmação ou oferece desfazer.
- **Capa por URL sem internet**: a obra é salva; a capa mostra uma ilustração substituta até que
  a imagem seja obtida em um momento com conexão.
- **Capa por URL inválida**: a obra é salva com a ilustração substituta e uma mensagem discreta.
- **Diário sem data associada**: o registro é considerado do dia em que foi criado para o
  filtro por dia e para o calendário.
- **Lista sem itens**: não é considerada concluída.
- **Lembrete sem hora**: só aparece no diário e no resumo do dia; não gera notificação.
- **Permissão de notificação negada ou revogada**: lembretes continuam salvos e visíveis; a
  tela do lembrete informa que não haverá aviso e oferece abrir as configurações.
- **Mudança de fuso ou de hora do aparelho**: a notificação segue a hora local escolhida.
- **Coleção completa**: após o décimo bichinho, o XP continua acumulando e subindo o nível, sem
  mensagens de desbloqueio de bichinho.
- **Texto grande**: com a fonte do sistema no máximo, nenhum texto é cortado e todas as ações
  continuam alcançáveis por rolagem.
- **Ausência prolongada**: indicadores do bichinho nunca ficam abaixo do piso "tranquilo" e
  nenhuma mensagem de culpa é exibida.

## Requirements *(mandatory)*

### Functional Requirements

#### Geral

- **FR-000a**: Todas as funcionalidades MUST funcionar sem conexão com a internet; a única
  exceção é obter a imagem de uma capa informada por URL (FR-034), que degrada para ilustração
  substituta.
- **FR-000b**: Todos os dados criados MUST permanecer salvos após fechar e reabrir o app,
  reiniciar o aparelho ou atualizar o app.
- **FR-000c**: Toda exclusão MUST pedir confirmação ou oferecer desfazer por pelo menos 5 s.
- **FR-000d**: Nenhum dado pessoal MUST ser enviado para fora do aparelho.
- **FR-000e**: Todos os textos da interface MUST estar em português do Brasil.

#### Módulo 1 — Tela inicial e navegação

- **FR-001** (RF01): A tela inicial MUST exibir a data atual por extenso em português, no
  formato "dia-da-semana, D de mês de AAAA".
- **FR-002** (RF01): A tela inicial MUST exibir um resumo do dia com: doses tomadas e pendentes
  de hoje, total de água de hoje em ml e percentual da meta, número de refeições registradas
  hoje e os lembretes com data de hoje.
- **FR-003** (RF01): A tela inicial MUST mostrar no máximo 7 itens antes da rolagem; quando um
  grupo tiver mais itens, MUST mostrar um resumo e um acesso para "ver todos".
- **FR-004** (RF02): A tela inicial MUST exibir um cartão do bichinho ativo com ilustração,
  nome personalizado, nível atual e indicador de XP (XP no nível e XP para o próximo nível).
- **FR-005** (RF03): O app MUST oferecer barra de navegação inferior com quatro destinos:
  Início, Séries, Diário e Casinha, com rótulo em texto e ícone.
- **FR-006** (RF03): A tela inicial MUST oferecer atalhos para: adicionar +200 ml de água, criar
  um registro no diário e abrir a Casinha.
- **FR-007** (RF03): A tela inicial MUST dar acesso às telas de Medicamentos, Água e
  Alimentação a partir dos respectivos itens do resumo.
- **FR-008** (RF03): A troca entre as quatro áreas MUST usar crossfade de 300 ms, sem deslize
  lateral; com redução de movimento ativa, a troca MUST ser instantânea ou crossfade curto.

#### Módulo 2 — Medicamentos

- **FR-010** (RF04): A pessoa MUST poder cadastrar, editar e excluir medicamentos com nome
  (obrigatório, até 60 caracteres) e um ou mais horários previstos no formato HH:MM.
- **FR-011** (RF04): Cada combinação de medicamento, horário e dia MUST ser uma dose com estado
  "pendente" ou "tomada", que a pessoa pode alternar em hoje e em dias passados.
- **FR-012** (RF04): Doses de dias futuros MUST ser exibidas como previstas e MUST NOT poder ser
  marcadas.
- **FR-013** (RF05): A tela MUST permitir navegar dia a dia para datas passadas e voltar a hoje
  com um toque, exibindo para cada dose seu horário e estado.
- **FR-014** (RF05): O estado da dose MUST ser indicado por texto ou forma além da cor.
- **FR-015** (RF05): Excluir ou editar um medicamento MUST preservar o histórico de doses de
  dias passados.
- **FR-016** (RF06): A tela de medicamentos MUST exibir sempre o aviso: "O Diário Jaque é apenas
  um organizador pessoal. Ele não recomenda medicamentos, doses ou horários e não substitui a
  orientação de profissionais de saúde." O aviso MUST ser legível pelo leitor de tela.
- **FR-017**: O app MUST NOT sugerir medicamentos, doses, horários, intervalos ou alterações de
  tratamento em nenhuma tela ou mensagem.

#### Módulo 3 — Água

- **FR-020** (RF07): A pessoa MUST poder definir a meta diária em ml, entre 250 e 10 000 ml, com
  valor inicial de 2000 ml.
- **FR-021** (RF07): Mudanças de meta MUST valer a partir do dia atual; dias passados MUST
  manter a meta vigente quando foram registrados.
- **FR-022** (RF08): A tela de água MUST oferecer três controles: +200 ml, +400 ml e −200 ml,
  aplicados ao dia selecionado (hoje por padrão).
- **FR-023** (RF08): O total diário MUST NOT ficar abaixo de 0 ml nem acima de 10 000 ml.
- **FR-024** (RF09): A tela MUST exibir o total em ml, a meta e o percentual inteiro
  (arredondado para baixo), com uma representação em aquarela que se preenche suavemente até
  100% e permanece cheia acima de 100%.
- **FR-025** (RF10): O app MUST exibir o histórico de água por dia, do mais recente ao mais
  antigo, com total, meta do dia e percentual.

#### Módulo 4 — Alimentação

- **FR-030** (RF11): A pessoa MUST poder registrar, editar e excluir refeições com descrição
  livre (obrigatória, até 280 caracteres), tipo, data e horário; data e horário iniciam com os
  valores atuais.
- **FR-031** (RF12): O seletor de tipo MUST oferecer exatamente: café da manhã, almoço, lanche,
  jantar e ceia.
- **FR-032** (RF13): O histórico MUST agrupar as refeições por dia (mais recente primeiro),
  ordená-las por horário dentro do dia e permitir filtrar por um dia específico.

#### Módulo 5 — Filmes, séries, doramas e animes

- **FR-033** (RF14): A pessoa MUST poder cadastrar, editar e excluir obras com categoria
  obrigatória: Filme, Série, Dorama ou Anime.
- **FR-034** (RF15): Cada obra MUST ter título (obrigatório, até 120 caracteres) e pode ter:
  capa (imagem da galeria ou URL), temporada atual e episódio atual (inteiros ≥ 1; não exibidos
  para Filme) e observações (até 2000 caracteres).
- **FR-035** (RF15): Capas da galeria MUST ser copiadas para o armazenamento do app; capas por
  URL MUST ser obtidas quando houver conexão e guardadas no aparelho; sem imagem disponível,
  MUST ser exibida uma ilustração substituta. Toda capa MUST ser exibida com vinheta radial.
- **FR-036** (RF16): Cada obra MUST ter um status: "Quero assistir" (padrão), "Assistindo" ou
  "Terminei".
- **FR-037** (RF17): A pessoa MUST poder atribuir avaliação de 1 a 5 e removê-la (tocar de novo
  no valor atual). A avaliação MUST ser representada por 1 a 5 luas crescentes desenhadas com
  traço artesanal de lápis (lua vazada = não atribuída; lua preenchida = atribuída), e não por
  estrelas, conforme o Princípio XV da constituição. O leitor de tela MUST anunciar "avaliação
  N de 5".
- **FR-038** (RF17): A pessoa MUST poder alternar o favorito; ao favoritar, a animação de traço
  de lápis circulando e preenchendo em coral MUST tocar uma vez (600 ms); com redução de
  movimento, o estado muda sem animação.
- **FR-039** (RF18): A busca por título MUST atualizar a lista a cada caractere digitado,
  ignorando maiúsculas, minúsculas e acentos.
- **FR-040** (RF18): Os filtros de categoria e de status MUST permitir múltipla seleção
  (combinadas por "ou" dentro do grupo) e combinar-se entre grupos, com "Apenas favoritos" e
  com a busca, por "e".
- **FR-041** (RF18): A pessoa MUST poder limpar todos os filtros com um toque.

#### Módulo 6 — Diário

- **FR-050** (RF19): A pessoa MUST poder criar, editar e excluir notas e lembretes com título
  (obrigatório, até 120 caracteres) e corpo de texto (opcional).
- **FR-051** (RF19): Lembretes MUST poder ser marcados e desmarcados como concluídos.
- **FR-051a** (RF19/RF21): Lembretes MUST aceitar, opcionalmente, uma hora (HH:MM) junto com a
  data. Um lembrete com data e hora, não concluído, MUST gerar uma notificação do sistema
  naquele momento, mesmo com o app fechado, sem internet ou após reiniciar o aparelho.
- **FR-051b**: Editar a data ou a hora MUST reagendar a notificação; concluir ou excluir o
  lembrete antes do horário MUST cancelá-la; datas e horas já passadas MUST NOT notificar.
- **FR-051c**: A permissão de notificação MUST ser pedida apenas quando a pessoa salvar o
  primeiro lembrete com hora, com explicação do motivo. Se negada, o lembrete MUST ser salvo
  normalmente e a tela MUST informar, sem insistir, que ele não gerará aviso.
- **FR-051d**: A notificação MUST mostrar o título do lembrete em linguagem neutra, sem pressão
  ou culpa, e tocá-la MUST abrir o lembrete no diário. Apenas lembretes geram notificações;
  medicamentos e demais módulos MUST NOT notificar nesta versão.
- **FR-052** (RF20): A pessoa MUST poder criar, editar e excluir listas com nome (obrigatório) e
  itens (cada um com texto e estado concluído), adicionando, editando, reordenando e removendo
  itens.
- **FR-053** (RF21): Notas, lembretes e listas MUST aceitar, opcionalmente, um nome de caderno
  (texto livre, com sugestão dos cadernos já usados) e uma data.
- **FR-054** (RF22): O diário MUST permitir filtrar registros por um dia; o dia de um registro é
  a data associada ou, sem ela, a data de criação.
- **FR-055** (RF23): O diário MUST oferecer filtros rápidos exclusivos: Todos, Notas,
  Lembretes, Listas e Concluídos; "Concluídos" exibe lembretes concluídos e listas com todos os
  itens concluídos (listas sem itens não contam).
- **FR-056** (RF23): Os filtros rápidos MUST combinar com o filtro por dia.
- **FR-057** (RF24): O cabeçalho do diário MUST ter um botão de calendário que abre um seletor
  mensal com navegação entre meses, destacando com um ponto suave em blush os dias com pelo
  menos um registro.
- **FR-058** (RF24): Tocar em um dia do calendário MUST fechar o seletor e aplicar o filtro por
  esse dia imediatamente, com indicação visível do dia filtrado e opção de limpar.

#### Módulo 7 — Bichinho virtual e gamificação

- **FR-060** (RF25): A Casinha MUST exibir a ilustração do bichinho ativo (com roupas vestidas e
  decoração do cenário) e os indicadores Nível, Humor, Fome, Carinho e Descanso, cada um com
  valor numérico ou textual além de representação visual.
- **FR-061** (RF25): Humor, Fome, Carinho e Descanso MUST variar de 0 a 100, em que valores
  maiores indicam a necessidade atendida; com o passar do tempo, MUST diminuir no máximo 5
  pontos a cada 3 horas e MUST NOT ficar abaixo de 50 ("tranquilo").
- **FR-062** (RF26): A Casinha MUST oferecer as ações Alimentar (+25 Fome), Fazer carinho
  (+20 Carinho, +5 Humor), Colocar para dormir (+30 Descanso) e Brincar (+20 Humor), com
  limite de 100 por indicador e feedback visual suave sem bounce ou confete.
- **FR-063** (RF27): O app MUST conceder XP conforme a tabela abaixo, respeitando os limites
  diários; ações acima do limite continuam funcionando sem conceder XP.

  | Ação | XP | Limite diário |
  |---|---|---|
  | Marcar dose de hoje como tomada (1ª vez por dose/dia) | 5 | 30 |
  | Água de hoje atingir 25%, 50%, 75% e 100% da meta (cada marco 1 vez/dia) | 5 | 20 |
  | Registrar refeição com data de hoje | 5 | 25 |
  | Criar registro no diário ou concluir lembrete/item de lista | 5 | 25 |
  | Ação de cuidado com o bichinho | 2 | 20 |

- **FR-064** (RF27): XP concedido MUST NOT ser retirado por desmarcar, remover ou excluir; a
  mesma dose, marco de água ou item MUST NOT conceder XP duas vezes no mesmo dia.
- **FR-065** (RF27): XP MUST NOT ser concedido por doses fora dos horários cadastrados nem por
  doses de dias passados, para não incentivar doses extras (constituição, Princípio X).
- **FR-066** (RF27/RF02): O XP é único para a pessoa (não por bichinho); o nível é
  1 + ⌊XP ÷ 100⌋ e é compartilhado pelo bichinho ativo.
- **FR-067** (RF28): O primeiro dos 10 bichinhos MUST estar disponível desde o início; o
  bichinho n (n = 2..10) MUST ser desbloqueado automaticamente ao atingir 150 × (n − 1) XP, com
  uma mensagem gentil única.
- **FR-068** (RF28): A pessoa MUST poder escolher qual bichinho desbloqueado é o ativo e
  renomear qualquer bichinho (até 24 caracteres).
- **FR-069** (RF29): O guarda-roupa MUST ter 12 itens (ex.: suéter de musgo, coroa de flores,
  cachecol): 2 liberados no nível 1 e um novo a cada nível do 2 ao 11; itens bloqueados MUST
  mostrar em texto o nível necessário.
- **FR-070** (RF29): A pessoa MUST poder vestir e retirar itens liberados em qualquer bichinho
  desbloqueado, com no máximo um item por posição (cabeça, pescoço, corpo).
- **FR-071** (RF30): A decoração MUST ter 12 itens (ex.: luminária de lua, pilha de cadernos,
  vaso de plantas, tapete tecido): 4 iniciais e um novo a cada 200 XP acumulados (200 a 1600).
- **FR-072** (RF30): A pessoa MUST poder posicionar, mover e remover itens de decoração no
  cenário da Casinha; as posições MUST persistir.
- **FR-073**: O app MUST NOT aplicar punições, perda de XP, de nível, de itens ou de bichinhos,
  nem exibir mensagens de culpa ou urgência por falta de uso.

### Rastreabilidade RF → FR → User Story

| RF | FR | US |
|---|---|---|
| RF01 | FR-001, FR-002, FR-003 | US1 |
| RF02 | FR-004, FR-066 | US1, US5 |
| RF03 | FR-005 a FR-008 | US1 |
| RF04 | FR-010 a FR-012 | US2 |
| RF05 | FR-013 a FR-015 | US2 |
| RF06 | FR-016, FR-017 | US2 |
| RF07 | FR-020, FR-021 | US3 |
| RF08 | FR-022, FR-023 | US3 |
| RF09 | FR-024 | US3 |
| RF10 | FR-025 | US3 |
| RF11 | FR-030 | US6 |
| RF12 | FR-031 | US6 |
| RF13 | FR-032 | US6 |
| RF14 | FR-033 | US7 |
| RF15 | FR-034, FR-035 | US7 |
| RF16 | FR-036 | US7 |
| RF17 | FR-037, FR-038 | US7 |
| RF18 | FR-039 a FR-041 | US7 |
| RF19 | FR-050, FR-051, FR-051a a FR-051d | US4 |
| RF20 | FR-052 | US4 |
| RF21 | FR-053 | US4 |
| RF22 | FR-054 | US4 |
| RF23 | FR-055, FR-056 | US4 |
| RF24 | FR-057, FR-058 | US4 |
| RF25 | FR-060, FR-061 | US5 |
| RF26 | FR-062 | US5 |
| RF27 | FR-063 a FR-066 | US5 |
| RF28 | FR-067, FR-068 | US5 |
| RF29 | FR-069, FR-070 | US8 |
| RF30 | FR-071, FR-072 | US8 |

### Key Entities *(include if feature involves data)*

- **Medicamento**: nome, lista de horários previstos, data de criação, data de exclusão (se
  houver).
- **Dose**: medicamento, data, horário, estado (pendente/tomada), momento em que foi marcada.
- **Registro de água do dia**: data, total em ml, meta vigente no dia.
- **Configuração de água**: meta diária atual.
- **Refeição**: descrição, tipo (uma das cinco categorias), data, horário.
- **Obra**: título, categoria, status, capa (local ou URL com cópia local), temporada,
  episódio, observações, avaliação (1–5 ou vazia), favorito.
- **Registro do diário**: tipo (nota, lembrete, lista), título, corpo, caderno (opcional),
  data associada (opcional), hora (opcional, só lembretes), data de criação, concluído (para
  lembretes).
- **Item de lista**: registro de lista, texto, ordem, concluído.
- **Progresso**: XP total, nível derivado, histórico de concessões de XP (ação, origem, dia,
  quantidade) usado para aplicar limites diários e evitar concessões repetidas.
- **Bichinho**: identificador na coleção (1–10), nome personalizado, desbloqueado, ativo,
  indicadores Humor/Fome/Carinho/Descanso, último momento de atualização dos indicadores,
  itens vestidos.
- **Item de guarda-roupa**: nome, posição (cabeça/pescoço/corpo), nível necessário.
- **Item de decoração**: nome, XP necessário, posicionado ou não, posição no cenário.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Com o aparelho em modo avião, 100% dos cenários de aceitação das US1 a US8 passam,
  exceto o carregamento de capa por URL, que exibe a ilustração substituta.
- **SC-002**: Em teste de fechar e reabrir o app, reiniciar o aparelho e instalar uma versão
  nova por cima, 100% dos registros de todos os módulos são preservados.
- **SC-003**: A partir da tela inicial, a pessoa registra 200 ml de água em 1 toque e marca uma
  dose pendente de hoje em no máximo 2 toques.
- **SC-004**: Uma pessoa que nunca usou o app cadastra seu primeiro medicamento em menos de 1
  minuto.
- **SC-005**: Com 500 obras cadastradas, a lista reflete cada caractere digitado na busca em
  menos de 0,5 s.
- **SC-006**: Com 2 anos de registros diários, abrir o calendário e filtrar por um dia leva
  menos de 1 s.
- **SC-007**: Em uso típico (todas as ações de XP até o limite), o máximo diário é de 120 XP, de
  modo que o segundo bichinho não pode ser obtido em menos de 2 dias e a coleção completa exige
  pelo menos 12 dias de uso.
- **SC-008**: 100% dos textos atendem contraste ≥ 4,5:1 e 100% dos alvos de toque têm pelo menos
  48 × 48 dp, verificados em todas as telas.
- **SC-009**: Nenhuma tela mostra mais de 7 itens de conteúdo antes da rolagem no tamanho de
  fonte padrão.
- **SC-010**: Após 30 dias sem uso, 0 itens de progresso foram perdidos e nenhum indicador do
  bichinho está abaixo de 50.

## Assumptions

- Há uma única pessoa usuária por aparelho; não há conta, login nem sincronização entre
  aparelhos.
- O app é usado em smartphones Android em orientação retrato; tablets não são foco desta
  versão, mas o layout não pode quebrar neles.
- A data e o fuso horário vêm do aparelho; o "dia" começa à meia-noite local.
- O XP é global; "nível do bichinho" nos RF02, RF25 e RF29 é o nível global exibido no
  bichinho ativo (FR-066).
- Valores de XP, limites diários, efeitos das ações, decaimento dos indicadores e quantidades
  de roupas e decoração (FR-061 a FR-071) são valores iniciais de balanceamento e podem ser
  ajustados em emendas desta especificação.
- O decaimento lento dos indicadores até o piso 50 dá sentido às ações de cuidado sem punir a
  ausência, de acordo com o Princípio XI da constituição.
- As 10 criaturas, os 12 itens de guarda-roupa e os 12 itens de decoração são ilustrações
  originais seguindo o Sistema de Design; nomes e desenhos definitivos são definidos no
  planejamento.
- Telas de Medicamentos, Água e Alimentação são acessadas pela tela inicial e não aparecem na
  barra inferior, que tem apenas as quatro áreas do RF03.
- Backup, exportação de dados, tema escuro manual e idiomas além do português estão fora do
  escopo desta versão.
- A avaliação usa luas crescentes em vez de estrelas para respeitar o Princípio XV da
  constituição (decisão de 2026-12-05).
- Notificações são locais (geradas no próprio aparelho) e não dependem de internet.
- Obter a capa por URL é a única operação de rede, iniciada pela própria pessoa; nenhum outro
  dado sai do aparelho.
