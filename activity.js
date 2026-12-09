let entries = [];
function showEntries() {
    const query = document.getElementById('filter').value.toLowerCase();
    const matches = entries.filter(entry => Object.values(entry).join(' ').toLowerCase().includes(query));
    document.getElementById('activity-rows').innerHTML = matches.length ? matches.map(entry => `<tr><td>${escapeText(entry.time)}</td><td>${escapeText(entry.employee)}</td><td>${escapeText(entry.action)}</td><td>${escapeText(entry.details)}</td></tr>`).join('') : '<tr><td colspan="4">No matching activity.</td></tr>';
}
async function loadEntries() {
    try {
        entries = await api('/api/activity');
        showEntries();
        notice('');
    } catch (err) {
        notice(err.message);
    }
}
document.getElementById('filter').addEventListener('input', showEntries);
document.getElementById('refresh').addEventListener('click', loadEntries);
requireLogin(true).then(me => { if (me) loadEntries(); });
