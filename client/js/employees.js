async function refreshEmployees() {
    const users = await api('/api/employees');
    document.getElementById('user-rows').innerHTML = users.map(x => `<tr><td>${escapeText(x.employeeId)}</td><td>${escapeText(x.role)}</td></tr>`).join('');
}
document.getElementById('user-form').addEventListener('submit', async e => {
    e.preventDefault();
    try {
        await api('/api/employees/add', Object.fromEntries(new FormData(e.target)));
        e.target.reset();
        await refreshEmployees();
        notice('Employee account created');
    }
    catch (err) {
        notice(err.message);
    }
}
);
requireLogin(true).then(me => {
    if (me) refreshEmployees().catch(e => notice(e.message));
}
);
