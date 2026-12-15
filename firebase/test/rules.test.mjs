// Testes das regras do Firestore (spec 004 T036; contracts/cloud.md §2). Rodam só no emulador
// local, com o projeto de demonstração "demo-cozy": nada toca o projeto real.
import { test, before, after, beforeEach } from 'node:test';
import { readFileSync } from 'node:fs';
import { initializeTestEnvironment, assertSucceeds, assertFails } from '@firebase/rules-unit-testing';
import { doc, getDoc, setDoc, deleteDoc, writeBatch, collection, query, where, getDocs } from 'firebase/firestore';

let env;
const pair = (a, b) => (a < b ? `${a}_${b}` : `${b}_${a}`);

before(async () => {
  env = await initializeTestEnvironment({
    projectId: 'demo-cozy',
    firestore: { rules: readFileSync(new URL('../firestore.rules', import.meta.url), 'utf8') },
  });
});
after(async () => env.cleanup());
beforeEach(async () => {
  await env.clearFirestore();
  // Duas pessoas com perfil e código, como depois do primeiro login.
  await env.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await setDoc(doc(db, 'profiles/leti'), { nickname: 'Leti', code: 'ABCDEF12' });
    await setDoc(doc(db, 'profiles/bia'), { nickname: 'Bia', code: 'QRST2345' });
    await setDoc(doc(db, 'lookup/code:ABCDEF12'), { uid: 'leti' });
    await setDoc(doc(db, 'lookup/code:QRST2345'), { uid: 'bia' });
    await setDoc(doc(db, 'users/leti'), { email: 'leti@example.com', syncOn: false });
  });
});

const as = (uid) => env.authenticatedContext(uid).firestore();
const anon = () => env.unauthenticatedContext().firestore();
const request = (from, to, nick = 'X') => ({ from, to, fromNickname: nick });

test('sem login nada é lido nem escrito', async () => {
  await assertFails(getDoc(doc(anon(), 'lookup/code:ABCDEF12')));
  await assertFails(getDoc(doc(anon(), 'profiles/leti')));
});

test('users só da dona', async () => {
  await assertSucceeds(getDoc(doc(as('leti'), 'users/leti')));
  await assertFails(getDoc(doc(as('bia'), 'users/leti')));
});

test('lookup: get sim, listar não, criar só com o próprio uid', async () => {
  await assertSucceeds(getDoc(doc(as('bia'), 'lookup/code:ABCDEF12')));
  await assertFails(getDocs(collection(as('bia'), 'lookup')));
  await assertFails(setDoc(doc(as('bia'), 'lookup/code:AAAAAAAA'), { uid: 'leti' }));
  await assertSucceeds(setDoc(doc(as('bia'), 'lookup/code:AAAAAAAA'), { uid: 'bia' }));
  await assertFails(setDoc(doc(as('bia'), 'lookup/code:ABCDEF12'), { uid: 'bia' })); // já existe: update negado
});

test('perfil: estranha não lê; com pedido ou amizade, lê', async () => {
  await assertFails(getDoc(doc(as('bia'), 'profiles/leti')));
  await assertSucceeds(setDoc(doc(as('bia'), 'requests/bia_leti'), request('bia', 'leti', 'Bia')));
  await assertSucceeds(getDoc(doc(as('bia'), 'profiles/leti')));
  await assertSucceeds(getDoc(doc(as('leti'), 'profiles/bia')));
});

test('apelido de 1 a 30 e código que não muda', async () => {
  await assertSucceeds(setDoc(doc(as('leti'), 'profiles/leti'), { nickname: 'Letícia', code: 'ABCDEF12' }));
  await assertFails(setDoc(doc(as('leti'), 'profiles/leti'), { nickname: 'x'.repeat(31), code: 'ABCDEF12' }));
  await assertFails(setDoc(doc(as('leti'), 'profiles/leti'), { nickname: 'Leti', code: 'ZZZZZZZZ' }));
  await assertFails(setDoc(doc(as('bia'), 'profiles/leti'), { nickname: 'Hack', code: 'ABCDEF12' }));
});

test('pedido: só em meu nome e com o id certo', async () => {
  await assertFails(setDoc(doc(as('bia'), 'requests/leti_bia'), request('leti', 'bia')));
  await assertFails(setDoc(doc(as('bia'), 'requests/bia_x'), request('bia', 'leti')));
  await assertFails(setDoc(doc(as('bia'), 'requests/bia_bia'), request('bia', 'bia')));
  await assertSucceeds(setDoc(doc(as('bia'), 'requests/bia_leti'), request('bia', 'leti', 'Bia')));
});

test('amizade só com o pedido da outra pessoa', async () => {
  await assertFails(setDoc(doc(as('leti'), `friendships/${pair('leti', 'bia')}`), { members: ['leti', 'bia'] }));
  await setDoc(doc(as('bia'), 'requests/bia_leti'), request('bia', 'leti', 'Bia'));
  // Quem pediu não pode aceitar o próprio pedido.
  await assertFails(setDoc(doc(as('bia'), `friendships/${pair('leti', 'bia')}`), { members: ['bia', 'leti'] }));
  await assertSucceeds(setDoc(doc(as('leti'), `friendships/${pair('leti', 'bia')}`), { members: ['leti', 'bia'] }));
  // Apagar os dois pedidos num lote, mesmo que só exista um.
  const db = as('leti');
  const batch = writeBatch(db);
  batch.delete(doc(db, 'requests/bia_leti'));
  batch.delete(doc(db, 'requests/leti_bia'));
  await assertSucceeds(batch.commit());
});

test('estranha não lê nem apaga a amizade dos outros', async () => {
  await env.withSecurityRulesDisabled(async (ctx) => {
    await setDoc(doc(ctx.firestore(), `friendships/${pair('leti', 'bia')}`), { members: ['leti', 'bia'] });
  });
  await assertFails(getDoc(doc(as('carol'), `friendships/${pair('leti', 'bia')}`)));
  await assertFails(deleteDoc(doc(as('carol'), `friendships/${pair('leti', 'bia')}`)));
  await assertSucceeds(deleteDoc(doc(as('bia'), `friendships/${pair('leti', 'bia')}`)));
});

test('lista de amizades e pedidos só com o filtro certo', async () => {
  await assertSucceeds(getDocs(query(collection(as('leti'), 'friendships'), where('members', 'array-contains', 'leti'))));
  await assertFails(getDocs(collection(as('leti'), 'friendships')));
  await assertSucceeds(getDocs(query(collection(as('leti'), 'requests'), where('to', '==', 'leti'))));
  await assertFails(getDocs(query(collection(as('leti'), 'requests'), where('to', '==', 'bia'))));
});

test('bloqueada não cria pedido e não descobre o bloqueio', async () => {
  await assertSucceeds(setDoc(doc(as('leti'), 'blocks/leti_bia'), { by: 'leti', blocked: 'bia', nickname: 'Bia' }));
  await assertFails(setDoc(doc(as('bia'), 'requests/bia_leti'), request('bia', 'leti', 'Bia')));
  await assertFails(getDoc(doc(as('bia'), 'blocks/leti_bia')));
  await assertFails(getDoc(doc(as('bia'), 'blocks/leti_carol'))); // nem um bloqueio que não existe
  await assertFails(deleteDoc(doc(as('bia'), 'blocks/leti_bia')));
  await assertFails(getDocs(query(collection(as('bia'), 'blocks'), where('by', '==', 'leti'))));
  await assertSucceeds(getDocs(query(collection(as('leti'), 'blocks'), where('by', '==', 'leti'))));
  // E quem bloqueou também não pede para a bloqueada.
  await assertFails(setDoc(doc(as('leti'), 'requests/leti_bia'), request('leti', 'bia', 'Leti')));
});

test('bloqueio só em meu nome', async () => {
  await assertFails(setDoc(doc(as('bia'), 'blocks/leti_bia'), { by: 'leti', blocked: 'bia', nickname: 'Bia' }));
  await assertFails(setDoc(doc(as('bia'), 'blocks/bia_leti'), { by: 'bia', blocked: 'bia', nickname: 'Bia' }));
});

test('nada fora do que está liberado', async () => {
  await assertFails(setDoc(doc(as('leti'), 'qualquer/coisa'), { a: 1 }));
  await assertFails(setDoc(doc(as('leti'), 'diary/1'), { title: 'segredo' }));
});
