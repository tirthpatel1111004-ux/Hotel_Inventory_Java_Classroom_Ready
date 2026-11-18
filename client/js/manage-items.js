let items = [];
async function refresh() {
    const categories = await api('/api/categories');
    document.getElementById('categoryId').innerHTML = categories.map(c => `<option value="${c.id}">${escapeText(c.name)}</option>`).join('');
    items = await api('/api/inventory');
    document.getElementById('inventory-rows').innerHTML = items.map(i => row(i).replace('</tr>', `<td><button type="button" onclick="chooseItem(${i.id})">Edit</button></td></tr>`)).join('');
}
function chooseItem(id) {
    const i = items.find(x => x.id === id);
    if (!i) return;
    for (const key of ['name', 'categoryId', 'quantity', 'minimumQty']) document.getElementById(key).value = i[key];
    document.getElementById('id').value = i.id;
    document.getElementById('form-title').textContent = 'Edit Item #' + id;
}
function clearItem() {
    document.getElementById('item-form').reset();
    document.getElementById('id').value = '';
    document.getElementById('form-title').textContent = 'Add Item';
}
document.getElementById('item-form').addEventListener('submit', async e => {
    e.preventDefault();
    try {
        const data = Object.fromEntries(new FormData(e.target));
        await api(data.id ? '/api/items/edit' : '/api/items/add', data);
        clearItem();
        await refresh();
        notice('Item saved');
    }
    catch (err) {
        notice(err.message);
    }
}
);
requireLogin(true).then(me => {
    if (me) refresh().catch(e => notice(e.message));
}
);
