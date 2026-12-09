document.getElementById('login-form').addEventListener('submit', async e => {
    e.preventDefault();
    const data = new FormData(e.target);
    try {
        await api('/api/login', Object.fromEntries(data));
        location.href = '/inventory';
    }
    catch (err) {
        notice(err.message);
    }
}
);
