requireLogin().then(async me => {
    if (!me) return;
    try {
        const items = await api('/api/low-stock');
        document.getElementById('inventory-rows').innerHTML = items.map(row).join('');
        notice(items.length + ' low-stock item(s)');
    }
    catch (err) {
        notice(err.message);
    }
}
);
