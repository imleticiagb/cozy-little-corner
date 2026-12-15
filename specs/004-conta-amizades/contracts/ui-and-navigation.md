# Contrato: telas e navegação

**Feature**: 004-conta-amizades · Requisitos em [../spec.md](../spec.md)

Tudo segue o sistema de design atual: `SketchScreen`, cores por tela (spec 003, revisão de
2026-12-09), alvos de 48 dp, estados em texto, fonte 200%. As telas novas de conta e a tela da
amiga usam o tom padrão (verde); a cor vem do bichinho e das capas.

## Rotas novas

| Rota | Tela | Requisitos |
|---|---|---|
| `Account` | Conta (entrar, apelido, código, sair, excluir) | FR-301–305 |
| `Friends` | Amizades: adicionar, pedidos, lista, bloqueadas | FR-310–316 |
| `Sharing` | O que minhas amizades veem | FR-320–325 |
| `CloudBackup` | Guardar meus dados na conta | FR-330–335 |
| `Friend(uid)` | Tela da amiga | FR-321–327 |

A barra de baixo continua com 5 abas (FR-317).

## Configurações (seção nova "Conta e amizades")

- **Sem conta**: texto curto ("Entre para fazer amizade e, se quiser, guardar seus dados.") e
  botão "Entrar com Google". Com `available = false`: "Indisponível nesta versão do app."
- **Com conta**: apelido, código (`XXXX-XXXX`, com "Copiar" e "Compartilhar"), e linhas que abrem
  `Friends` (com marquinha "N pedidos" quando houver), `Sharing`, `CloudBackup`; depois "Sair da
  conta" e "Excluir minha conta".
- "Seus dados" ganha o texto novo (FR-340).

## Primeiro login

1. Seletor de contas do Android (Credential Manager). Cancelar volta sem mensagem.
2. `SketchSheet` "Como sua amiga vai te chamar?" com campo já preenchido (primeiro nome) e
   "Continuar". Validação de `Nickname`.
3. Volta a Configurações com o código à mostra.

## Amizades (`Friends`)

- Campo "Código ou e-mail da amiga" + "Enviar pedido"; respostas em frase curta abaixo:
  "Pedido enviado.", "Vocês já são amigas.", "Esse é o seu código.", "Não achamos ninguém com esse
  código ou e-mail.", "Sem internet agora. Tente de novo mais tarde."
- **Pedidos recebidos**: "{apelido} quer ser sua amiga" com "Aceitar" e "Recusar".
- **Pedidos enviados**: "{apelido ou código} · aguardando" com "Desistir".
- **Amizades**: linha com apelido e, se ela liberou música, "ouvindo {música} · {artista}"; tocar
  abre `Friend(uid)`; menu "⋮" com "Desfazer amizade" e "Bloquear" (com confirmação).
- **Bloqueadas** (recolhido): apelido com "Desbloquear".

## O que minhas amizades veem (`Sharing`)

- Três `SketchCheckbox` (estado "ligado"/"desligado"): "Música — o que está tocando, músicas
  tocadas e mais ouvidas", "Séries e filmes — lista com status e luas, sem as observações",
  "Bichinho — nome, espécie, nível e humor". Todos desligados no começo.
- Texto fixo: "Diário, medicamentos, água e refeições nunca são compartilhados."

## Guardar meus dados na conta (`CloudBackup`)

- Desligada: lista "Vai para a sua conta: …" e "Nunca sai do aparelho: diário e medicamentos",
  com "Ligar" e "Agora não" (`ConsentCard`).
- Ligada: estado ("Tudo guardado" / "N mudanças esperando internet"), "Desligar" e "Apagar meus
  dados da nuvem" (confirmação com o que será apagado).

## Tela da amiga (`Friend(uid)`)

- Título = apelido. Partes na ordem: Bichinho (cartão como o do Início, sem o quarto em tempo real:
  o bichinho parado com nome, espécie, nível e humor em texto), Música (tocando agora; menu
  "Músicas tocadas / Mais ouvidas / Álbuns / Artistas" e período, como a aba Música, só leitura),
  Séries e filmes (lista de cartões só leitura, sem "Excluir" nem edição).
- Nenhuma parte liberada: "{apelido} ainda não compartilhou nada." com o desenho da lua.
- Offline: linha "Atualizado em {data, hora}" no topo.

## Início

- Com amizades: um cartão por amiga depois do cartão do bichinho, com apelido, o bichinho dela
  (se liberado) e "ouvindo …" (se liberado); marquinha "N pedidos" quando houver; tocar abre
  `Friend(uid)` (ou `Friends`, para os pedidos).
- Sem amizades: nada novo no Início.

## Mensagens de erro

Sempre frases curtas, sem código técnico (FR-346). As de rede reaproveitam `OnlineMessages`.
