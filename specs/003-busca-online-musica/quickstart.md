# Quickstart: validar a feature 003

Pré-requisitos e comandos de build iguais aos de `specs/001-diario-jaque-app/quickstart.md`.

## 1. Chaves de acesso (só para a autora, nunca no git)

1. Criar uma conta gratuita no TMDB e, em Configurações → API, copiar o **API Read Access Token**.
2. Acrescentar em `local.properties` (arquivo já ignorado pelo git):

   ```properties
   tmdb.token=...
   ```

   Ou exportar `TMDB_TOKEN` antes do Gradle. O MusicBrainz não usa chave.

Sem essa linha o app compila normalmente e a busca de obras aparece como "Indisponível nesta
versão do app" (FR-203, FR-204); a busca de álbuns e o histórico funcionam sem chave. As chaves ficam legíveis dentro do APK: por isso ele continua
de uso pessoal (Princípio XIV).

Conferir que nada vazou para o repositório:

```bash
git grep -nI -e "tmdb.token=" -- ':!specs' ':!docs' || echo "ok, nenhuma chave"
```

## 2. Testes automáticos

```bash
./gradlew :domain:test
```

Cobre `CategoryInference` com as 10 obras de SC-202, `AlbumFilter`, `OnlineText` (cortes de 120
e 2000 com reticências) e `DuplicateKey` ([contracts/domain-rules.md](contracts/domain-rules.md)).

```bash
./gradlew :app:testDebugUnitTest
```

Cobre: parsers com os JSON de `src/test/resources/online/`; o portão `OnlineServices` contando
pedidos (0 numa instalação nova, 0 depois de desligar — SC-204); erros 401/429 do TMDB e 503 do MusicBrainz; debounce e "só a última busca vale"; troca de resultado mantendo status e luas;
`Migration2To3Test` e `Migration3To4Test` (dados antigos intactos, tabelas novas vazias);
`ListenTracker` e `ListeningRecorder` (regra dos 30 s, pausas, pausa da contagem); DAO e
repositório de álbuns (desfazer, purga, repetidos); busca em 500 álbuns ≤ 500 ms (SC-205);
auditoria de acessibilidade e fonte 200% das telas novas (SC-206).

```bash
./gradlew :app:verifyRoborazziDebug lintDebug :lint-rules:test
```

Rodar a captura separada do restante, como na 002, para não pesar no teste de desempenho.

```bash
./gradlew :app:connectedDebugAndroidTest
```

Cobre `Migration2To3Test` no aparelho.

## 3. Validação manual no celular

Gerar e instalar o APK de teste:

```bash
./gradlew :app:assembleSmoke
```

| Cenário | Passos | Esperado |
|---|---|---|
| Nada liga sozinho (US4) | Instalar por cima da versão anterior; abrir Séries → Adicionar | Campo "Buscar no TMDB" pede permissão antes de buscar; Configurações mostra os 2 serviços online desligados e o histórico sem acesso |
| Buscar obra (US1, SC-200, SC-201) | Permitir; digitar "Mushishi"; tocar no resultado; Salvar | Resultados em até ~2 s; categoria Anime, sinopse e capa preenchidas; no máximo 4 toques além da digitação |
| Offline (SC-203) | Modo avião; abrir Séries e a obra salva | Obra com sinopse, capa do cache, filtros funcionando; a busca diz "Sem internet agora" e o cadastro manual continua |
| Álbum (US2) | Música → Adicionar álbum → permitir → "Blonde" → guardar como Ouvindo, 4 luas | Álbum na lista com capa (ou ilustração); modo avião: busca e filtros funcionam |
| Histórico (US3) | Música → Histórico → "Abrir as configurações do Android" → dar o acesso ao cozy little corner → voltar; tocar uma música por mais da metade | Ela aparece como "tocando agora" e depois em Últimas músicas e nos Artistas deste mês; funciona em modo avião |
| Pular música | Pular uma música antes de 30 s | Não entra no histórico |
| Pausar e apagar (FR-232) | Configurações → desmarcar "Contar as músicas que tocam"; depois "Apagar histórico de músicas" e confirmar | Nada mais é contado; o histórico fica vazio e os álbuns continuam |
| Seus dados (FR-202) | Ler Configurações → Seus dados | Texto novo sobre o que sai do aparelho |
