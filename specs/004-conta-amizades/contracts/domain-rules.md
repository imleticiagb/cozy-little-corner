# Contrato: regras puras (`:domain`)

**Feature**: 004-conta-amizades · Testes em JUnit 5, sem Android nem rede

## `FriendCode`

- Alfabeto: `0123456789ABCDEFGHJKMNPQRSTVWXYZ` (Crockford, sem I, L, O, U).
- `generate(random)`: 8 símbolos.
- `normalize(text)`: maiúsculas, tira espaços e hífens, troca `O→0`, `I→1`, `L→1`; devolve nulo se
  não sobrarem 8 símbolos válidos.
- `display(code)`: `XXXX-XXXX`.
- Exemplos: `" abcd-ef12 "` → `ABCDEF12`; `"OIL0-1234"` → `01101234`; `"ABC"` → nulo.

## `Nickname`

- 1 a 30 caracteres depois de `trim`; sem quebra de linha; espaços internos repetidos viram um.
- `suggestFrom(displayName)`: primeira palavra do nome da conta, cortada em 30; vazio → `"Amiga"`.

## `ContactQuery`

- `parse(text)`: se tem `@`, é e-mail (minúsculas, sem espaços nas pontas) → `Email(hashHex)`, com
  SHA-256; senão `FriendCode.normalize` → `Code`; nada válido → `Invalid` ("Digite um código de 8
  letras ou um e-mail.").

## `PairId`

- `of(a, b)` = `min(a,b) + "_" + max(a,b)`; `of(a, b) == of(b, a)`.

## `MergeRule`

Entrada: local (`updatedAt`, `deleted`) ou ausente; remoto (`updatedAt`, `deleted`) ou ausente.

| Local | Remoto | Resultado |
|---|---|---|
| ausente | presente, não apagado | aplicar remoto |
| ausente | apagado | nada |
| presente | ausente | subir local |
| presente | presente | vence `updatedAt` maior; empate: mantém local e não sobe |
| apagado | mais novo e não apagado | aplicar remoto (volta) |
| mais novo e apagado | presente | subir apagado |

## `SharedMusic`, `SharedMedia`, `SharedPet`

- `SharedMusic.from(nowPlaying, recent, tops)`: no máximo 50 em `recent`, 10 por lista em cada um
  dos 4 períodos; artista sempre pelo primeiro nome (spec 003 FR-230a); `nowPlaying` nulo se parado
  há mais de 5 min.
- `SharedMedia.from(items)`: título, categoria, status, luas, favorito e `coverUrl` só se for link;
  nunca observações nem capa da galeria.
- `SharedPet.from(progress)`: bichinho ativo; humor como número 0–100 e a frase do Início.

## `FriendshipState`

- Calculado de `Relations` para um par: bloqueio meu > amizade > pedido recebido > pedido enviado >
  nenhum. Bloqueio dela nunca aparece (para mim, ela simplesmente não existe).
