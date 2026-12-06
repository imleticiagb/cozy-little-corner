# Diário Jaque Constitution

Diário Jaque é um aplicativo Android de organização pessoal, autocuidado, diário e gamificação
com bichinhos virtuais. Esta constituição define as regras não negociáveis que guiam todas as
etapas de especificação, planejamento, implementação e entrega.

## Core Principles

### I. Desenvolvimento Orientado a Requisitos

- Toda funcionalidade MUST estar vinculada a um requisito identificável (ex.: `FR-###`) registrado
  em uma especificação do Spec Kit.
- Todo requisito MUST possuir critérios de aceitação verificáveis (cenários Dado/Quando/Então ou
  métricas mensuráveis).
- Código sem requisito correspondente MUST NOT ser incorporado; se surgir uma necessidade nova,
  a especificação MUST ser atualizada antes da implementação.

**Justificativa**: rastreabilidade entre requisito, código e teste permite validar objetivamente
o que foi entregue.

### II. Arquitetura Modular e Qualidade de Código

- O código MUST separar, em camadas ou módulos distintos: interface (UI), lógica de negócio
  (domínio/casos de uso), persistência de dados e regras de gamificação.
- A camada de UI MUST NOT acessar o banco de dados diretamente nem conter cálculos de XP,
  desbloqueios ou regras de negócio.
- As regras de gamificação MUST ser implementadas como lógica pura e independente da UI,
  permitindo testes unitários isolados.
- Lógica duplicada MUST ser extraída para componentes ou funções compartilhadas.
- Componentes, telas e classes excessivamente grandes MUST ser divididos; qualquer exceção MUST
  ser justificada na seção "Complexity Tracking" do plano.

**Justificativa**: módulos coesos e desacoplados tornam o app testável e sustentável à medida que
novos módulos (diário, água, refeições, medicamentos, filmes, séries, bichinhos) forem adicionados.

### III. Experiência Android Offline-First

- O app MUST ser projetado primeiro para uso em smartphone Android, com navegação intuitiva e
  consistente entre módulos.
- Layouts MUST se adaptar a diferentes tamanhos de tela, densidades e orientação retrato sem
  cortes, sobreposições ou rolagem horizontal indevida.
- Todas as funcionalidades principais MUST funcionar sem conexão com a internet, usando
  persistência local.
- Qualquer recurso que dependa de rede MUST ser opcional e degradar de forma explícita e
  amigável quando offline, sem bloquear as funcionalidades principais.

**Justificativa**: o app é uma ferramenta pessoal de uso diário e precisa estar sempre disponível.

### IV. Persistência e Integridade dos Dados

- Registros de diário, medicamentos, água, refeições, filmes, séries, progresso (XP, níveis,
  conquistas) e bichinhos MUST permanecer salvos após fechar, reabrir, reiniciar o aparelho ou
  atualizar o app.
- Exclusões MUST exigir confirmação explícita ou oferecer desfazer; exclusões em massa MUST
  sempre exigir confirmação.
- Atualizações e operações compostas MUST ser atômicas (transações), sem deixar dados parciais
  ou inconsistentes.
- Mudanças de esquema de banco MUST incluir migrações que preservem os dados existentes;
  migrações destrutivas (ex.: recriar o banco) MUST NOT ser usadas em builds de produção.

**Justificativa**: registros pessoais e progresso acumulado têm valor afetivo e não podem ser
perdidos por erro de software.

### V. Privacidade Local por Padrão

- Dados pessoais MUST ser armazenados localmente no dispositivo por padrão.
- O app MUST NOT coletar, transmitir ou compartilhar dados pessoais sem necessidade funcional
  comprovada e consentimento explícito, informado e revogável da pessoa usuária.
- SDKs de analytics, publicidade ou rastreamento MUST NOT ser incluídos sem consentimento
  explícito e opt-in.
- Permissões Android MUST ser limitadas ao mínimo necessário e solicitadas no momento de uso,
  com explicação do motivo.
- Exportação ou backup de dados, se existir, MUST ser iniciado pela própria pessoa usuária.

**Justificativa**: diário, saúde e hábitos são informações sensíveis.

### VI. Acessibilidade

- Combinações de texto e fundo MUST atender ao contraste WCAG 2.x nível AA (4,5:1 para texto
  normal; 3:1 para texto grande e componentes gráficos essenciais).
- Áreas de toque MUST ter no mínimo 44 × 44 dp (recomendado 48 × 48 dp, padrão Android).
- Textos MUST ser legíveis e respeitar a escala de fonte do sistema sem quebrar o layout.
- Telas MUST apresentar hierarquia visual clara (títulos, seções, ações primárias distinguíveis).
- Elementos interativos e imagens informativas MUST ter descrições para leitores de tela
  (TalkBack).
- Animações MUST ser reduzidas ou desativadas quando a configuração de redução de movimento /
  remoção de animações do sistema estiver ativa.
- Em caso de conflito com a identidade visual (Princípio VII), a acessibilidade MUST prevalecer.

**Justificativa**: o autocuidado precisa ser acessível a todas as pessoas.

### VII. Identidade Visual "Caderno de Esboços"

- A interface MUST seguir rigorosamente o documento de requisitos estéticos do Diário Jaque
  (TODO(AESTHETIC_DOC): adicionar o documento ao repositório e referenciar o caminho aqui).
- A identidade MUST evocar um caderno de esboços em grafite e aquarela, com atmosfera onírica,
  delicada, artesanal e introspectiva.
- Estilos que contradigam essa identidade (ex.: visual corporativo, flat genérico, neon) MUST NOT
  ser introduzidos sem emenda ao documento estético.
- Desvios do documento estético MUST ser justificados no plano da funcionalidade; o único motivo
  aceito sem emenda é o cumprimento do Princípio VI.

**Justificativa**: a estética é parte central da proposta do produto, não um acabamento opcional.

### VIII. Consistência Visual por Tokens

- Cores, tipografia, espaçamentos, raios, elevações/sombras e durações de animação MUST ser
  definidos como tokens centralizados no design system do app.
- Telas MUST usar componentes reutilizáveis do design system; valores visuais codificados
  diretamente nas telas (hardcoded) MUST NOT ser usados.
- Todas as telas e módulos MUST compartilhar a mesma identidade visual; novos componentes MUST
  ser adicionados ao design system antes de serem usados em telas.

**Justificativa**: tokens e componentes únicos garantem coesão visual e facilitam ajustes globais.

### IX. Testes como Critério de Conclusão

- Lógica de negócio, cálculos de XP, níveis, desbloqueios e conquistas MUST ter testes unitários
  cobrindo casos normais e de borda.
- Persistência MUST ter testes que comprovem gravação, leitura, atualização, exclusão e
  sobrevivência a reabertura do app, incluindo migrações de esquema.
- Filtros, buscas e ordenações MUST ter testes de resultado esperado.
- Fluxos de navegação principais MUST ter testes de UI ou instrumentados.
- Uma funcionalidade MUST NOT ser considerada concluída apenas porque sua interface foi
  implementada: ela só está concluída quando seus critérios de aceitação passam em testes e a
  suíte completa está verde.

**Justificativa**: testes são a evidência objetiva de que os requisitos foram atendidos.

### X. Segurança Funcional em Medicamentos

- O módulo de medicamentos MUST servir exclusivamente ao acompanhamento pessoal de informações
  inseridas pela própria pessoa usuária.
- O app MUST NOT recomendar, sugerir ou calcular medicamentos, doses, horários de tratamento,
  interações ou alterações terapêuticas.
- Lembretes MUST usar apenas nomes, doses e horários cadastrados pela própria pessoa usuária.
- O módulo MUST exibir aviso de que o app não substitui orientação de profissional de saúde.
- Gamificação aplicada a medicamentos MUST NOT incentivar tomar doses adicionais ou fora do
  horário registrado.

**Justificativa**: evitar qualquer risco de o app ser interpretado como orientação médica.

### XI. Gamificação Responsável

- Recompensas (XP, níveis, desbloqueios, cuidados com bichinhos) MUST incentivar autocuidado de
  forma positiva.
- O app MUST NOT aplicar punições, perda de XP, perda de itens, regressão de nível ou
  consequências negativas por ausência de uso.
- Bichinhos MUST NOT morrer, adoecer, fugir ou ficar permanentemente tristes por inatividade.
- Mensagens e notificações MUST NOT usar linguagem de culpa, pressão ou urgência artificial;
  sequências (streaks), se existirem, MUST NOT gerar penalidade ao serem interrompidas.
- Progresso conquistado MUST ser permanente.

**Justificativa**: o objetivo do app é bem-estar; mecânicas punitivas contradizem esse propósito.

### XII. Entregas Incrementais com Dados Reais

- O desenvolvimento MUST ocorrer em módulos/fatias entregues e validadas uma de cada vez, cada
  uma funcional de ponta a ponta (UI, domínio, persistência e testes).
- Funcionalidades existentes MUST NOT ser substituídas por telas demonstrativas, mocks ou dados
  fictícios.
- Dados fictícios MUST ser restritos a testes automatizados e previews de desenvolvimento e
  MUST NOT aparecer em builds de produção.
- Cada entrega MUST preservar o funcionamento e os dados dos módulos já entregues.

**Justificativa**: entregas reais e cumulativas evitam regressões e "progresso aparente".

### XIII. Documentação Viva

- Decisões arquiteturais relevantes (escolha de stack, banco, estrutura de módulos, estratégia de
  migração, bibliotecas significativas) MUST ser registradas como ADRs em `docs/adr/`.
- Os artefatos do Spec Kit (spec, plan, tasks e esta constituição) MUST ser atualizados quando a
  implementação divergir do que estava documentado.
- Uma funcionalidade MUST NOT ser considerada concluída com documentação desatualizada.

**Justificativa**: documentação alinhada ao código preserva o contexto das decisões.

### XIV. Entrega via APK Instalável

- O resultado de cada entrega MUST ser um aplicativo Android funcional, compilável a partir do
  repositório com um comando documentado, e instalável por meio de APK.
- O build MUST ser reproduzível sem etapas manuais não documentadas.
- Uma entrega MUST NOT ser considerada válida se o APK não compilar, não instalar ou falhar ao
  abrir em um dispositivo ou emulador Android suportado.

**Justificativa**: o produto final é um app utilizável, não apenas código-fonte.

## Restrições Técnicas e de Produto

- **Plataforma**: Android nativo. A linguagem, o framework de UI, a biblioteca de persistência e
  as versões mínima/alvo de SDK MUST ser definidas no primeiro plano de implementação e
  registradas em ADR (Princípio XIII).
- **Armazenamento**: banco de dados local no dispositivo, com migrações versionadas
  (Princípio IV).
- **Rede**: nenhuma funcionalidade principal pode depender de internet (Princípio III).
- **Módulos de produto**: diário, medicamentos, água, refeições, filmes, séries, progresso/XP e
  bichinhos virtuais. Cada módulo MUST respeitar os princípios II, IV, IX e XI.
- **Hierarquia de precedência em conflitos**: Segurança funcional (X) e Privacidade (V) >
  Integridade de dados (IV) > Acessibilidade (VI) > Identidade e consistência visual (VII, VIII)
  > demais princípios.

## Fluxo de Desenvolvimento e Portões de Qualidade

1. **Especificar** (`/speckit-specify`): requisitos com IDs e critérios de aceitação (Princípio I).
2. **Clarificar** (`/speckit-clarify`) quando houver ambiguidade.
3. **Planejar** (`/speckit-plan`): o "Constitution Check" MUST verificar todos os princípios;
   violações MUST ser justificadas em "Complexity Tracking" ou o plano MUST ser revisto.
4. **Gerar tarefas** (`/speckit-tasks`): tarefas de teste MUST constar para os itens do
   Princípio IX.
5. **Implementar** (`/speckit-implement`) em fatias incrementais (Princípio XII).

Portões obrigatórios antes de considerar uma funcionalidade concluída:

- [ ] Requisitos e critérios de aceitação rastreáveis até os testes.
- [ ] Suíte de testes completa passando.
- [ ] Checagem de acessibilidade: contraste AA, alvos ≥ 44 × 44 dp, escala de fonte, TalkBack,
      redução de movimento.
- [ ] Uso exclusivo de tokens e componentes do design system; aderência ao documento estético.
- [ ] Nenhum dado fictício no build de produção; dados existentes preservados.
- [ ] APK compila, instala e abre sem falhas.
- [ ] Documentação do Spec Kit e ADRs atualizados.

## Governance

- Esta constituição prevalece sobre quaisquer outras práticas, preferências ou convenções do
  projeto.
- **Emendas**: MUST ser propostas por escrito com justificativa, impacto nos artefatos existentes
  e plano de migração quando aplicável; MUST ser aplicadas via `/speckit-constitution`.
- **Versionamento** (SemVer):
  - MAJOR: remoção ou redefinição incompatível de princípios ou governança.
  - MINOR: novo princípio/seção ou expansão material de orientação.
  - PATCH: esclarecimentos, redação e correções não semânticas.
- **Conformidade**: todo plano MUST passar pelo "Constitution Check"; toda revisão de código MUST
  verificar aderência aos princípios; `/speckit-analyze` SHOULD ser executado antes da
  implementação para detectar inconsistências entre spec, plan e tasks.
- Complexidade ou exceções MUST ser justificadas e registradas; exceções não registradas são
  consideradas violações.

**Version**: 1.0.0 | **Ratified**: 2026-12-05 | **Last Amended**: 2026-12-05
