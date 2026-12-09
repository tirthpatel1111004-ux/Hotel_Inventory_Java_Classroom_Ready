async function api(url, data) {
    const settings = data === undefined ? {
    }
        : {
            method: 'POST', headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            }
            , body: new URLSearchParams(data)
        }
        ;
    const response = await fetch(url, settings);
    const result = await response.json();
    if (!response.ok) throw new Error(result.error || 'Unable to save. Check input or access.');
    return result;
}
function escapeText(value) {
    return String(value).replace(/[&<>"']/g, c => ({
        '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
    }
    [c]));
}
function notice(text) {
    document.getElementById('message').textContent = text;
}
async function requireLogin(manager = false) {
    try {
        const me = await api('/api/me');
        if (manager && me.role !== 'manager') {
            location.href = '/dashboard';
            return null;
        }
        document.getElementById('welcome').textContent = me.employeeId + ' (' + me.role + ')';
        document.querySelectorAll('.manager-only').forEach(el => el.hidden = me.role !== 'manager');
        document.getElementById('database-mode').textContent = me.mode === 'mysql' ? 'MySQL database' : 'Demo data (not MySQL)';
        return me;
    }
    catch (e) {
        location.href = '/login';
        return null;
    }
}
async function logout() {
    await api('/api/logout', {
    }
    );
    location.href = '/login';
}
function row(item) {
    return `<tr><td>${item.id}</td><td>${escapeText(item.name)}</td><td>${escapeText(item.category)}</td><td>${item.quantity}</td><td>${item.minimumQty}</td><td class="${item.low ? 'low' : 'ok'}">${item.low ? 'LOW' : 'OK'}</td></tr>`;
}

document.querySelectorAll('nav a').forEach(link => {
    if (location.pathname.replace('.html', '') === link.getAttribute('href')) {
        link.classList.add('active');
        link.setAttribute('aria-current', 'page');
    }
});
