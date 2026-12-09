requireLogin().then(async me => {
    if (!me) return;
    try {
        const items = await api('/api/low-stock');
        document.getElementById('inventory-rows').innerHTML = items.map(item => row(item).replace('</tr>', `<td>${item.quantity===0 || item.quantity<item.minimumQty ? (me.role==='manager' ? `<a class="order-link" href="/orders?itemId=${item.id}">Order now</a>` : 'Contact manager') : 'At minimum'}</td></tr>`)).join('');
        notice(items.length + ' low-stock item(s)');
    }
    catch (err) {
        notice(err.message);
    }
}
);
