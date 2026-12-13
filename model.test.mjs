import test from 'node:test';
import assert from 'node:assert/strict';
import { PRODUCTS, nextName, changeQuantity, totalItems, validState } from './model.mjs';

test('default table names use the first available number', () => {
  assert.equal(nextName([]), 'Mesa 1');
  assert.equal(nextName([{ name: 'Mesa 1' }, { name: 'mesa 2' }, { name: 'Laura' }]), 'Mesa 3');
  assert.equal(nextName([{ name: 'Mesa 2' }]), 'Mesa 1');
});
test('consumption belongs to each account, can be corrected, and never goes negative', () => {
  const first = { id: 'a', name: 'Mesa 1', items: {} };
  const second = { id: 'b', name: 'Mesa 2', items: {} };
  changeQuantity(first, 'coca-cola', 1);
  changeQuantity(first, 'coca-cola', 1);
  changeQuantity(first, 'doritos', 1);
  changeQuantity(second, 'agua', 1);
  assert.equal(totalItems(first), 3);
  assert.equal(totalItems(second), 1);
  changeQuantity(first, 'coca-cola', -1);
  assert.equal(first.items['coca-cola'], 1);
  changeQuantity(first, 'doritos', -1);
  changeQuantity(first, 'doritos', -1);
  assert.equal('doritos' in first.items, false);
  changeQuantity(first, 'inventado', 1);
  assert.equal(totalItems(first), 1);
});
test('all 12 requested products exist and a saved account survives a JSON round trip', () => {
  assert.equal(PRODUCTS.length, 12);
  assert.equal(new Set(PRODUCTS.map(p => p.id)).size, 12);
  const state = { version: 1, selectedId: 'a', accounts: [{ id: 'a', name: 'Andrés', items: { monster: 4, chocorramo: 2 } }] };
  const restored = JSON.parse(JSON.stringify(state));
  assert.ok(validState(restored));
  assert.equal(totalItems(restored.accounts[0]), 6);
  assert.equal(validState({ ...state, accounts: [{ id: 'a', name: 'Mesa 1', items: { agua: -1 } }] }), false);
  assert.equal(validState({ ...state, accounts: [...state.accounts, ...state.accounts] }), false);
});
