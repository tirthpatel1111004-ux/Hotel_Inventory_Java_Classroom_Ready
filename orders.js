const form = document.getElementById('order-form');
const select = form.elements.itemId;
const filter = document.getElementById('order-filter');
let items = [], orders = [];
let requested = new URLSearchParams(location.search).get('itemId');
function preview() {
    const item = items.find(i => i.id === Number(select.value));
    const suggested = item ? Math.max(1,item.minimumQty-item.quantity) : 0;
    form.elements.quantity.value = suggested || '';
    document.getElementById('order-preview').textContent = item ? `Current: ${item.quantity} · Minimum: ${item.minimumQty} · Suggested: ${suggested}` : 'No eligible items without an open order.';
    form.querySelector('button').disabled = !item;
}
function render() {
    document.getElementById('order-stats').innerHTML = ['OPEN','RECEIVED','CANCELLED'].map(status=>`<div class="stat"><span>${status}</span><strong>${orders.filter(o=>o.status===status).length}</strong></div>`).join('');
    document.getElementById('order-rows').innerHTML = orders.filter(o=>!filter.value||o.status===filter.value).map(o=>`<tr><td>#${o.id}</td><td>${escapeText(o.itemName)}</td><td>${o.quantity}</td><td>${escapeText(o.supplier)}</td><td>${escapeText(o.status)}</td><td>${escapeText(o.createdBy)}<br>${escapeText(o.createdAt)}</td><td>${o.status==='OPEN'?`<button data-id="${o.id}" data-action="receive">Receive</button> <button class="secondary" data-id="${o.id}" data-action="cancel">Cancel</button>`:'—'}</td></tr>`).join('') || '<tr><td colspan="7">No matching orders.</td></tr>';
}
async function load() {
    [items,orders] = await Promise.all([api('/api/inventory'),api('/api/orders')]);
    const eligible = items.filter(i=>(i.quantity===0||i.quantity<i.minimumQty)&&!orders.some(o=>o.itemId===i.id&&o.status==='OPEN'));
    const chosen = requested || select.value;
    select.innerHTML = eligible.map(i=>`<option value="${i.id}">${escapeText(i.name)}</option>`).join('');
    if(eligible.some(i=>String(i.id)===chosen)) select.value=chosen;
    else if(requested) notice('Requested item is not eligible or already has an open order.');
    requested=null;
    preview(); render();
}
select.addEventListener('change',preview);
filter.addEventListener('change',render);
form.addEventListener('submit',async e=>{
    e.preventDefault(); form.querySelector('button').disabled=true;
    try { await api('/api/orders/create',Object.fromEntries(new FormData(form))); form.elements.supplier.value=''; await load(); notice('Order created. Inventory remains unchanged until receipt.'); }
    catch(err){notice(err.message);form.querySelector('button').disabled=false;}
});
document.getElementById('order-rows').addEventListener('click',async e=>{
    const button=e.target.closest('button[data-action]'); if(!button)return;
    const action=button.dataset.action;
    if(!confirm(action==='receive'?'Confirm that the entire order has arrived?':'Cancel this open order?'))return;
    button.disabled=true;
    try {await api('/api/orders/'+action,{id:button.dataset.id});await load();notice(action==='receive'?'Order received and stock updated.':'Order cancelled.');}
    catch(err){notice(err.message);button.disabled=false;}
});
requireLogin(true).then(me=>{if(me)load().catch(err=>notice(err.message));});
