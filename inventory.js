let cached = [];
async function loadInventory() {
    try {
        cached = await api('/api/inventory?search=' + encodeURIComponent(document.getElementById('search').value));
        document.getElementById('inventory-rows').innerHTML = cached.map(row).join('');
        document.getElementById('item-id').innerHTML = cached.map(x => `<option value="${x.id}">${escapeText(x.name)} (#${x.id})</option>`).join('');
    }
    catch (e) {
        notice(e.message);
    }
}
document.getElementById('search').addEventListener('input', loadInventory);
document.getElementById('quantity-form').addEventListener('submit', async e => {
    e.preventDefault();
    try {
        await api('/api/quantity', Object.fromEntries(new FormData(e.target)));
        notice('Quantity saved');
        await loadInventory();
    }
    catch (err) {
        notice(err.message);
    }
}
);
requireLogin().then(me => {
    if (me) loadInventory();
}
);
