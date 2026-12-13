import { PRODUCTS, totalItems, nextName, changeQuantity, validState } from './model.mjs';

const STORAGE_KEY = 'valinor-cuentas-v1';
let state = { version: 1, accounts: [], selectedId: null };
let storageAvailable = true;
let damagedStorage = false;
try {
  const saved = localStorage.getItem(STORAGE_KEY);
  if (saved) {
    const parsed = JSON.parse(saved);
    if (!validState(parsed)) throw new Error('Formato inválido');
    state = parsed;
    if (!state.accounts.some(a => a.id === state.selectedId)) state.selectedId = state.accounts[0]?.id ?? null;
  }
} catch { storageAvailable = false; damagedStorage = true; }

let category = 'all';
let query = '';
let editingId = null;
let deletingId = null;
let toastTimer;
const $ = selector => document.querySelector(selector);
const escape = text => String(text).replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const currentAccount = () => state.accounts.find(a => a.id === state.selectedId);
const wash = product => ({ 'coca-cola': '#f4eae4', monster: '#e9ede2', chocorramo: '#f7eddc', gansito: '#f5e8e2', agua: '#e7eff0', poker: '#f2eddc', gatorade: '#f5e9df', hit: '#f4eedc', tostacos: '#f6efd9', doritos: '#f3e6dc', choclitos: '#ebefdf', detodito: '#f2e8df' }[product.id]);

function illustration(p) {
  const c = p.color;
  let body;
  if (['bottle', 'water', 'beer', 'sport'].includes(p.kind)) {
    const isBeer = p.kind === 'beer';
    const fill = p.kind === 'water' ? '#c1d9dc' : isBeer ? '#a78238' : p.kind === 'bottle' ? '#553a30' : '#e99b56';
    body = `<path d="M40 15h20v16c0 9 9 14 9 24v55c0 5-4 8-8 8H39c-4 0-8-3-8-8V55c0-10 9-15 9-24z" fill="${fill}" stroke="#222a2115"/><path d="M40 18h5v15c0 9-9 16-9 24v47" fill="none" stroke="#ffffff55" stroke-width="3"/><rect x="39" y="10" width="22" height="10" rx="3" fill="${p.kind === 'water' ? '#648eae' : p.kind === 'sport' ? '#e08438' : isBeer ? '#bfa14d' : '#ba4034'}"/><rect x="31" y="60" width="38" height="32" rx="2" fill="${p.kind === 'water' ? '#f4fbfc' : c}"/><path d="M31 61h38M31 92h38" stroke="#ffffff55"/><text x="50" y="79" text-anchor="middle" fill="${p.kind === 'water' ? '#6b9aaf' : '#fff7df'}" font-family="Georgia,serif" font-size="${p.kind === 'sport' ? 24 : p.kind === 'bottle' ? 8 : 9}" font-style="${p.kind === 'bottle' ? 'italic' : 'normal'}" font-weight="bold">${p.label}</text>`;
  } else if (p.kind === 'can') {
    body = `<rect x="27" y="16" width="46" height="100" rx="8" fill="#2d342e"/><path d="M32 23v84" stroke="#ffffff20" stroke-width="3"/><ellipse cx="50" cy="17" rx="22" ry="4" fill="#a3aca0"/><ellipse cx="50" cy="17" rx="13" ry="2" fill="#667464"/><path d="M36 39l5 37 7-35 4 34 10-38-1 49M41 42l4 43M52 44l4 41" fill="none" stroke="#a7cf58" stroke-width="3"/><text x="50" y="102" fill="#e6eadb" text-anchor="middle" font-family="sans-serif" font-size="6" letter-spacing="1">MONSTER</text><path d="M31 114h38" stroke="#a5b09d" stroke-width="2"/>`;
  } else if (p.kind === 'cake') {
    body = `<path d="M9 39l4-5 4 3 4-3 4 3 4-3 4 3h51l5-3 3 4-3 4 3 4-3 4 3 4-3 4 3 4-3 4 3 4-4 4-4-3H25l-4 3-4-3-4 3-4-4 3-4-3-4 3-4-3-4 3-4-3-4z" fill="${c}"/><path d="M20 39v30M84 39v30" stroke="#ffffff35"/><path d="M28 53q22-21 48 1l-3 16H30z" fill="#623e2b"/><path d="M29 56q22-13 45 0v6H29z" fill="#a46d40"/><text x="52" y="52" fill="#fff8db" font-size="${p.id === 'gansito' ? 14 : 10}" font-weight="bold" font-style="italic" font-family="Georgia,serif" text-anchor="middle">${p.label}</text><path d="M29 42q24-13 47 0" fill="none" stroke="#f7ce6c" stroke-width="2"/>`;
  } else if (p.kind === 'juice') {
    body = `<path d="M29 24h42v88H29z" fill="${c}"/><path d="M29 24l9-9h25l8 9z" fill="#edd483"/><path d="M63 15v9h8" fill="none" stroke="#b39144"/><path d="M29 24h8v88h-8" fill="#ffffff25"/><path d="M60 12v29" stroke="#fff7db" stroke-width="3"/><path d="M29 52q22-12 42 0v36H29z" fill="#e8b94f"/><text x="50" y="72" fill="#fff" stroke="#3c824b" stroke-width=".6" text-anchor="middle" font-family="sans-serif" font-size="27" font-style="italic" font-weight="bold">hit</text><circle cx="49" cy="96" r="9" fill="#e68c34"/><path d="M49 86q6-9 12-5-3 7-12 5" fill="#628d40"/>`;
  } else {
    body = `<path d="M23 20l54 2-4 8 4 74 3 9-58 1 3-10 2-75z" fill="${c}"/><path d="M24 25l51 2M24 109h53" stroke="#ffffff45" stroke-width="2"/><path d="M28 32l-1 66M72 33l2 67" stroke="#ffffff25"/><path d="M26 48q23-13 48 1l1 32q-24-11-50 0z" fill="#302e2922"/><path d="M38 84l20-8 6 20zM48 86l-13 17 23-4z" fill="#efd17e" stroke="#ffe8a3" stroke-width="1"/><text x="50" y="65" text-anchor="middle" fill="#fff9d7" font-size="${p.id === 'choclitos' ? 10 : 12}" font-family="Georgia,serif" font-weight="bold" font-style="italic">${p.label}</text>`;
  }
  return `<svg viewBox="0 0 100 128" aria-hidden="true">${body}</svg>`;
}

function toast(message) {
  clearTimeout(toastTimer);
  $('#toast').textContent = message;
  $('#toast').classList.add('visible');
  toastTimer = setTimeout(() => $('#toast').classList.remove('visible'), 3200);
}

function save() {
  try {
    if (damagedStorage) throw new Error('No sobrescribir datos ilegibles');
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    storageAvailable = true;
  } catch {
    storageAvailable = false;
    toast('No se pudo guardar. Mantén esta pestaña abierta para conservar las cuentas.');
  }
  renderStorageStatus();
}
function renderStorageStatus() {
  const status = $('.local-status');
  status.classList.toggle('storage-warning', !storageAvailable);
  status.innerHTML = `<span class="status-dot"></span> ${storageAvailable ? 'Guardado en este dispositivo' : 'Sin guardar · solo en esta pestaña'}`;
}

function renderProducts() {
  const account = currentAccount();
  const products = PRODUCTS.filter(p => (category === 'all' || p.category === category) && p.name.toLocaleLowerCase().includes(query));
  $('#products').innerHTML = products.map(p => `<article class="product-card"><div class="product-art" style="--wash:${wash(p)}">${illustration(p)}</div>${account?.items[p.id] ? `<span class="product-badge">${account.items[p.id]} en cuenta</span>` : ''}<div class="product-body"><h3>${p.name}</h3><p>${p.sub}</p><div class="product-bottom"><span class="category">${p.category === 'drinks' ? 'Bebida' : 'Snack'}</span><button class="add-button" data-add="${p.id}" aria-label="Agregar ${p.name}${account ? ` a ${escape(account.name)}` : ' a una nueva cuenta'}" title="${account ? 'Agregar a ' + escape(account.name) : 'Crea una cuenta para agregar productos'}">＋</button></div></div></article>`).join('') || '<p class="no-results">No encontramos ese antojo. Prueba con otro nombre.</p>';
}

function renderAccounts() {
  $('#account-count').textContent = state.accounts.length;
  $('#panel-count').textContent = state.accounts.length;
  $('#item-count').textContent = state.accounts.reduce((n, a) => n + totalItems(a), 0);
  $('#account-tabs').innerHTML = state.accounts.map(a => `<button class="account-tab ${a.id === state.selectedId ? 'selected' : ''}" data-select="${escape(a.id)}" aria-pressed="${a.id === state.selectedId}"><span aria-hidden="true">▦</span><span class="tab-name">${escape(a.name)}</span></button>`).join('');
  const account = currentAccount();
  if (!account) {
    $('#account-detail').innerHTML = '<div class="empty-account"><div class="empty-icon">♧</div><h3>La casa está lista.</h3><p>Abre la primera cuenta y empieza a anotar los buenos momentos.</p><button class="button primary" data-action="new">＋ Abrir una cuenta</button></div>';
    return;
  }
  const items = PRODUCTS.filter(p => account.items[p.id]);
  $('#account-detail').innerHTML = `<div class="account-title"><div><h3>${escape(account.name)}</h3><p>Su próximo antojo va por aquí.</p></div><button class="rename-button" data-action="rename" aria-label="Cambiar nombre de ${escape(account.name)}" title="Cambiar nombre">✎</button></div>${items.length ? `<div class="consumption-list">${items.map(p => `<div class="consumption-row"><div class="mini-art" style="--wash:${wash(p)}">${illustration(p)}</div><span class="consumption-name">${p.name}</span><div class="quantity"><button data-decrease="${p.id}" aria-label="Quitar un ${p.name}">−</button><output aria-label="Cantidad de ${p.name}">${account.items[p.id]}</output><button data-add="${p.id}" aria-label="Sumar un ${p.name}">＋</button></div></div>`).join('')}</div>` : '<div class="empty-account"><div class="empty-icon">✧</div><h3>Todo por disfrutar.</h3><p>Agrega productos con el botón + del menú. Aquí aparecerá lo que consuman.</p></div>'}<div class="account-summary"><span>Consumo de esta cuenta</span><strong>${totalItems(account)} ${totalItems(account) === 1 ? 'unidad' : 'unidades'}</strong></div><button class="delete-account" data-action="delete"><span aria-hidden="true">♧</span> Eliminar cuenta</button>`;
}

function render() { renderProducts(); renderAccounts(); renderStorageStatus(); }

function openAccountDialog(edit = false) {
  editingId = edit ? currentAccount()?.id : null;
  const name = editingId ? currentAccount().name : nextName(state.accounts);
  $('#dialog-eyebrow').textContent = edit ? 'CADA CUENTA TIENE SU NOMBRE' : 'UN NUEVO ENCUENTRO';
  $('#dialog-title').textContent = edit ? 'Cambiar el nombre' : 'Abrir una cuenta';
  $('#dialog-description').textContent = 'Una mesa, un nombre o ese amigo de siempre.';
  $('#dialog-submit').textContent = edit ? 'Guardar nombre' : 'Crear cuenta';
  $('#account-name').value = name;
  $('#account-name').placeholder = nextName(state.accounts);
  $('#dialog-error').textContent = '';
  $('#account-dialog').showModal();
  $('#account-name').focus();
  $('#account-name').select();
}

document.addEventListener('click', event => {
  const button = event.target.closest('button');
  if (!button) return;
  const { action, select, filter, add, decrease } = button.dataset;
  if (action === 'new') openAccountDialog();
  if (action === 'cancel') button.closest('dialog')?.close();
  if (action === 'rename' && currentAccount()) openAccountDialog(true);
  if (action === 'delete' && currentAccount()) {
    deletingId = currentAccount().id;
    $('#delete-description').textContent = `Se eliminará “${currentAccount().name}” y sus ${totalItems(currentAccount())} unidades anotadas. Esta acción no se puede deshacer.`;
    $('#delete-dialog').showModal();
  }
  if (select !== undefined) { state.selectedId = select; save(); render(); }
  if (filter !== undefined) {
    category = filter;
    document.querySelectorAll('[data-filter]').forEach(b => { b.classList.toggle('active', b.dataset.filter === filter); b.setAttribute('aria-pressed', String(b.dataset.filter === filter)); });
    renderProducts();
  }
  if (add || decrease) {
    const account = currentAccount();
    if (!account) { openAccountDialog(); toast('Primero abre una cuenta y luego agrega sus productos.'); return; }
    const productId = add || decrease;
    changeQuantity(account, productId, add ? 1 : -1);
    save();
    render();
    // Preserve keyboard focus when the quantity controls are redrawn.
    const attribute = add ? 'data-add' : 'data-decrease';
    const isRow = button.closest('.consumption-row');
    const target = document.querySelector(`${isRow ? '.consumption-list ' : '.product-grid '}[${attribute}="${productId}"]`);
    target?.focus({ preventScroll: true });
  }
});

$('#search').addEventListener('input', event => { query = event.target.value.trim().toLocaleLowerCase(); renderProducts(); });
$('#account-form').addEventListener('submit', event => {
  event.preventDefault();
  const name = $('#account-name').value.trim() || nextName(state.accounts);
  const duplicate = state.accounts.some(a => a.id !== editingId && a.name.toLocaleLowerCase() === name.toLocaleLowerCase());
  if (duplicate) { $('#dialog-error').textContent = 'Ya hay una cuenta con ese nombre. Usa otro para distinguirla.'; $('#account-name').focus(); return; }
  if (editingId) {
    const account = state.accounts.find(a => a.id === editingId);
    if (!account) { $('#account-dialog').close(); return; }
    account.name = name;
  } else {
    const account = { id: crypto.randomUUID(), name, items: {} };
    state.accounts.push(account);
    state.selectedId = account.id;
  }
  save(); render(); $('#account-dialog').close();
  if (storageAvailable) toast(editingId ? 'Nombre actualizado.' : `${name}: que empiece el buen momento.`);
});

$('#delete-form').addEventListener('submit', event => {
  event.preventDefault();
  const index = state.accounts.findIndex(a => a.id === deletingId);
  if (index !== -1) {
    const [removed] = state.accounts.splice(index, 1);
    if (state.selectedId === removed.id) state.selectedId = state.accounts[Math.min(index, state.accounts.length - 1)]?.id ?? null;
    save(); render();
    if (storageAvailable) toast(`La cuenta ${removed.name} se eliminó.`);
  }
  $('#delete-dialog').close();
});

window.addEventListener('storage', event => {
  if (event.key !== STORAGE_KEY) return;
  try {
    const incoming = event.newValue ? JSON.parse(event.newValue) : { version: 1, accounts: [], selectedId: null };
    if (!validState(incoming)) return;
    state = incoming;
    if (!currentAccount()) state.selectedId = state.accounts[0]?.id ?? null;
    document.querySelectorAll('dialog[open]').forEach(dialog => dialog.close());
    render(); toast('Cuentas actualizadas desde otra pestaña.');
  } catch { /* Preserve the last valid state. */ }
});

render();
if (!storageAvailable) toast('No pudimos leer las cuentas guardadas. Los cambios de esta sesión no se guardarán.');
