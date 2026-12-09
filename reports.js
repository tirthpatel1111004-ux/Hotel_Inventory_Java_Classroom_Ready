requireLogin(true).then(async me => {
    if (!me) return;
    try {
        const report = await api('/api/reports');
        document.getElementById('stats').innerHTML = [['Inventory items', report.items], ['Total units', report.totalUnits], ['Low-stock items', report.lowStock]].map(([k, v]) => `<div class="stat"><strong>${k}</strong><h2>${v}</h2></div>`).join('');
        document.getElementById('category-rows').innerHTML = Object.entries(report.categories).map(([k, v]) => `<tr><td>${escapeText(k)}</td><td>${v}</td></tr>`).join('');
    }
    catch (err) {
        notice(err.message);
    }
}
);
