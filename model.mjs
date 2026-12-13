export const PRODUCTS = [
  { id: 'coca-cola', name: 'Coca Cola', category: 'drinks', color: '#c94334', kind: 'bottle', label: 'Coca Cola', sub: 'Un clásico de la casa' },
  { id: 'monster', name: 'Monster', category: 'drinks', color: '#313e32', kind: 'can', label: 'M', sub: 'Energía para otra partida' },
  { id: 'chocorramo', name: 'Chocorramo', category: 'snacks', color: '#e48533', kind: 'cake', label: 'Chocorramo', sub: 'La pausa más dulce' },
  { id: 'gansito', name: 'Gansito', category: 'snacks', color: '#cb423c', kind: 'cake', label: 'Gansito', sub: 'Un pequeño antojo' },
  { id: 'agua', name: 'Agua', category: 'drinks', color: '#75a5ba', kind: 'water', label: 'AGUA', sub: 'Siempre viene bien' },
  { id: 'poker', name: 'Poker', category: 'drinks', color: '#c6a458', kind: 'beer', label: 'POKER', sub: 'Para brindar entre amigos' },
  { id: 'gatorade', name: 'Gatorade', category: 'drinks', color: '#dd7843', kind: 'sport', label: 'G', sub: 'Recarga el momento' },
  { id: 'hit', name: 'Hit', category: 'drinks', color: '#d6a243', kind: 'juice', label: 'hit', sub: 'Un toque de fruta' },
  { id: 'tostacos', name: 'Tostacos', category: 'snacks', color: '#dcaa3a', kind: 'bag', label: 'Tostacos', sub: 'Crujientes y a la mesa' },
  { id: 'doritos', name: 'Doritos', category: 'snacks', color: '#c75338', kind: 'bag', label: 'Doritos', sub: 'El compañero de la partida' },
  { id: 'choclitos', name: 'Choclitos', category: 'snacks', color: '#6b9852', kind: 'bag', label: 'Choclitos', sub: 'Uno y otro y otro más' },
  { id: 'detodito', name: 'Detodito', category: 'snacks', color: '#a85c48', kind: 'bag', label: 'DeTodito', sub: 'Un poco de todo' },
];
export const totalItems = account => Object.values(account.items).reduce((sum, n) => sum + n, 0);
export function nextName(accounts) {
  let n = 1;
  while (accounts.some(a => a.name.toLocaleLowerCase() === `mesa ${n}`)) n++;
  return `Mesa ${n}`;
}
export function changeQuantity(account, productId, delta) {
  if (!PRODUCTS.some(p => p.id === productId)) return;
  const value = Math.max(0, (account.items[productId] || 0) + delta);
  if (value > 0 && Number.isSafeInteger(value)) account.items[productId] = value;
  else if (value === 0) delete account.items[productId];
}
export function validState(value) {
  return value && value.version === 1 && Array.isArray(value.accounts) && value.accounts.every(a =>
    typeof a.id === 'string' && typeof a.name === 'string' && a.name.trim().length > 0 && a.name.length <= 48 &&
    a.items && typeof a.items === 'object' && !Array.isArray(a.items) && Object.entries(a.items).every(([id, n]) =>
      PRODUCTS.some(p => p.id === id) && Number.isSafeInteger(n) && n > 0)
  ) && new Set(value.accounts.map(a => a.id)).size === value.accounts.length;
}
