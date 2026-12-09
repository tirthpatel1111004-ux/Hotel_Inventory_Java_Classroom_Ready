requireLogin().then(async me => {
    if (!me) return;
    try {
        const items = await api('/api/inventory');
        const low = items.filter(item => item.low);
        const zero = items.filter(item => item.quantity === 0);
        const totals = [['Inventory items', items.length], ['Total units', items.reduce((sum, item) => sum + item.quantity, 0)], ['Low-stock items', low.length], ['Out of stock', zero.length]];
        document.getElementById('stats').innerHTML = totals.map(([label, value]) => `<div class="stat"><span>${label}</span><strong>${value}</strong></div>`).join('');
        document.getElementById('low-rows').innerHTML = low.length ? low.map(row).join('') : '<tr><td colspan="6">No low-stock items.</td></tr>';
        const categories = new Map();
        items.forEach(x => categories.set(x.category,(categories.get(x.category)||0)+x.quantity));
        const max = Math.max(1,...categories.values());
        const bars = (values,limit,warning=false) => values.map(([name,n])=>`<div class="bar-line"><span>${escapeText(name)}</span><div class="bar-track"><div class="bar-fill ${warning?'warning':''}" style="width:${100*n/limit}%"></div></div><strong>${n}</strong></div>`).join('');
        document.getElementById('category-chart').innerHTML = bars([...categories],max) || 'No inventory data.';
        document.getElementById('health-chart').innerHTML = bars([['Healthy',items.length-low.length],['Low / empty',low.length]],Math.max(1,items.length));
        document.getElementById('reorder-rows').innerHTML = items.filter(x=>x.quantity===0 || x.quantity<x.minimumQty).map(x=>`<tr><td>${escapeText(x.name)}</td><td>${x.quantity}</td><td>${Math.max(1,x.minimumQty-x.quantity)}</td><td>${me.role==='manager'?`<a class="order-link" href="/orders?itemId=${x.id}">Order now</a>`:'Contact manager'}</td></tr>`).join('') || '<tr><td colspan="4">No shortage below minimum.</td></tr>';
    } catch (err) { notice(err.message); }
});
