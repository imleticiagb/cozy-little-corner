# ADR 0014 — Conta Google e amizades sem servidor próprio

- **Status**: aceita (2026-12-10), spec 004.
- **Contexto**: a autora e uma amiga de outra cidade querem ver o que a outra ouve, assiste e
  como está o bichinho. A constituição v1.7.0 permite Firebase Auth (só Google) e Firestore, no
  projeto `cozy-little-corner`, região `southamerica-east1`, sem analytics.
- **Decisão**:
  - Login pelo **Credential Manager** ("Sign in with Google") → token de ID → `GoogleAuthProvider`
    do Firebase Auth. O ID do cliente vem do `google-services.json`.
  - O plugin do Google Services só é aplicado se `app/google-services.json` existir;
    `BuildConfig.HAS_ACCOUNT` diz se a conta está disponível. Sem o arquivo, o app compila e a
    conta aparece como "Indisponível nesta versão do app.".
  - **Sem Cloud Functions**: as regras do Firestore (`firebase/firestore.rules`) são a única
    barreira. Ids determinísticos (`requests/{de}_{para}`, `friendships/{a}_{b}`,
    `blocks/{quem}_{quemFoi}`, `lookup/code:{C}`, `lookup/email:{sha256}`) permitem checar
    com `exists()`. Pedido negado pelas regras aparece como "não achamos".
  - Todo acesso ao SDK fica em `core/cloud`, atrás de `AccountGateway` e `CloudStore`; os testes
    usam fakes em memória.
  - Assinatura: a chave de depuração deste PC continua, porque o celular da autora já tem dados
    numa instalação assinada com ela; a SHA-1 dela é cadastrada no Firebase.
  - Plano gratuito (Spark); para duas pessoas o uso fica muito abaixo das cotas.
- **Motivo**: nenhuma infraestrutura própria, nenhum custo, privacidade pelas regras; o app
  continua offline-first (Princípios III e V).
- **Consequências**: excluir a conta é feito pelo aparelho, apagando cada documento; o e-mail só
  existe na nuvem como hash para a busca; perder a chave de depuração impede atualizar por cima.
- **Alternativas rejeitadas**: Cloud Functions (plano pago e emenda); FirebaseUI (telas
  Material); servidor próprio (custo e manutenção); busca de e-mail em texto (expõe e-mails).
