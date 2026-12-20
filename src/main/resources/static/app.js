const add = document.querySelector('#add');
const list = document.querySelector('#items');
const status = document.querySelector('#status');

async function request(path, method = 'GET', data) {
  const response = await fetch('/api/items' + path, {
    method,
    headers: data ? {'Content-Type': 'application/json'} : undefined,
    body: data ? JSON.stringify(data) : undefined
  });
  if (!response.ok) throw new Error(response.status === 409
    ? 'The count changed. Reload before trying again.'
    : 'The request failed. Check your values and try again.');
  return response.json();
}

function row(item) {
  const li = document.createElement('li');
  const summary = document.createElement('div');
  const title = document.createElement('strong');
  const details = document.createElement('div');
  title.textContent = item.name;
  details.textContent = `${item.quantity} in stock · reorder at ${item.reorderPoint}`;
  const state = document.createElement('div');
  state.textContent = item.reorderNeeded ? 'Reorder needed' : 'Stock OK';
  state.classList.toggle('low', item.reorderNeeded);
  summary.append(title, details, state);
  const form = document.createElement('form');
  const count = document.createElement('input');
  count.type = 'number';
  count.min = 0;
  count.max = 2147483647;
  count.required = true;
  count.value = item.quantity;
  count.setAttribute('aria-label', 'New count for ' + item.name);
  const button = document.createElement('button');
  button.textContent = 'Save count';
  form.append(count, button);
  form.addEventListener('submit', event => {
    event.preventDefault();
    void save(button, () => request('/' + item.id, 'PATCH', {quantity: count.valueAsNumber}), 'Count updated.');
  });
  li.append(summary, form);
  return li;
}

async function refresh() {
  const items = await request('');
  list.replaceChildren(...items.map(row));
  if (!items.length) {
    const empty = document.createElement('li');
    empty.textContent = 'Add your first inventory item.';
    list.append(empty);
  }
}

async function save(button, action, message) {
  button.disabled = true;
  try {
    await action();
    status.textContent = message;
    try { await refresh(); }
    catch { status.textContent = message + ' Reload the page to see the latest inventory.'; }
  } catch (error) {
    status.textContent = error.message;
  } finally {
    button.disabled = false;
  }
}

add.addEventListener('submit', event => {
  event.preventDefault();
  const {name, quantity, reorderPoint} = add.elements;
  void save(add.querySelector('button'), async () => {
    await request('', 'POST', {name: name.value, quantity: quantity.valueAsNumber, reorderPoint: reorderPoint.valueAsNumber});
    add.reset();
  }, 'Item added.');
});
refresh().catch(() => { status.textContent = 'Inventory could not load. Refresh to try again.'; });
