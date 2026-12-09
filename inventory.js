const view = location.pathname.replace('.html', '');
const panels = document.querySelectorAll('main .panel');
const search = document.getElementById('search');
const select = document.getElementById('item-id');
const form = document.getElementById('quantity-form');
let cached = [];
let page = 1;
const pageSize = 10;
const controls = document.createElement('div');
controls.className = 'filterbar';
controls.innerHTML = `<label>Category<select id="category-filter"><option value="">All categories</option></select></label><label>Stock status<select id="stock-filter"><option value="">All stock</option><option value="low">Low stock</option><option value="zero">Out of stock</option><option value="ok">Healthy stock</option></select></label><label>Sort by<select id="sort-filter"><option value="name">Item name</option><option value="quantity">Lowest quantity</option><option value="category">Category</option></select></label><button type="button" id="reset-filters" class="secondary">Reset filters</button>`;
search.before(controls);
const pager = document.createElement('div');
pager.className = 'pager';
pager.innerHTML = '<span id="result-count" role="status"></span><button id="prev-page" type="button">Previous</button><button id="next-page" type="button">Next</button>';
panels[0].append(pager);
const current = document.createElement('p');
current.className = 'stock-preview';
form.before(current);
const mode = document.createElement('select');
mode.setAttribute('aria-label', 'Quantity operation');
mode.innerHTML = '<option value="set">Set exact quantity</option><option value="add">Receive stock (+)</option><option value="remove">Issue stock (−)</option>';
select.after(mode);
const amount = form.elements.quantity;
function preview() {
    const item = cached.find(x => x.id === Number(select.value));
    if (!item) { current.textContent = 'No item selected.'; return; }
    const n = Number(amount.value);
    const result = mode.value === 'add' ? item.quantity + n : mode.value === 'remove' ? item.quantity - n : n;
    current.textContent = `Current stock: ${item.quantity} units · Minimum: ${item.minimumQty} · New quantity: ${amount.value === '' ? '—' : result}`;
}
function render() {
    const q = search.value.toLowerCase().trim();
    const category = document.getElementById('category-filter').value;
    const stock = document.getElementById('stock-filter').value;
    const sort = document.getElementById('sort-filter').value;
    const items = cached.filter(x => (!q || `${x.name} ${x.category} ${x.id}`.toLowerCase().includes(q)) && (!category || x.category === category) && (!stock || (stock === 'low' ? x.low : stock === 'zero' ? x.quantity === 0 : !x.low)));
    items.sort((a,b) => sort === 'quantity' ? a.quantity-b.quantity : String(a[sort]).localeCompare(String(b[sort])));
    const pages = Math.max(1, Math.ceil(items.length/pageSize));
    page = Math.min(page, pages);
    document.getElementById('inventory-rows').innerHTML = items.slice((page-1)*pageSize,page*pageSize).map(row).join('') || '<tr><td colspan="6">No matching items.</td></tr>';
    document.getElementById('result-count').textContent = `${items.length} items · Page ${page} of ${pages}`;
    document.getElementById('prev-page').disabled = page === 1;
    document.getElementById('next-page').disabled = page === pages;
}
async function loadInventory() {
    cached = await api('/api/inventory');
    const chosen = select.value;
    select.innerHTML = cached.map(x => `<option value="${x.id}">${escapeText(x.name)} (#${x.id})</option>`).join('');
    if (cached.some(x => String(x.id) === chosen)) select.value = chosen;
    const filter = document.getElementById('category-filter');
    const selected = filter.value;
    filter.innerHTML = '<option value="">All categories</option>' + [...new Set(cached.map(x=>x.category))].sort().map(x=>`<option>${escapeText(x)}</option>`).join('');
    filter.value = selected;
    render(); preview();
}
if (view === '/quantity') panels[0].hidden = true;
else {
    panels[1].hidden = true;
    panels[0].append(document.getElementById('message'));
    panels[0].querySelector('h2').textContent = view === '/search' ? 'Search Inventory' : 'View Inventory';
}
[search, ...controls.querySelectorAll('select')].forEach(el=>el.addEventListener('input',()=>{page=1;render();}));
document.getElementById('reset-filters').onclick = ()=>{search.value='';controls.querySelectorAll('select').forEach(x=>x.selectedIndex=0);page=1;render();};
document.getElementById('prev-page').onclick=()=>{page--;render();};
document.getElementById('next-page').onclick=()=>{page++;render();};
[select,mode,amount].forEach(el=>el.addEventListener('input',preview));
form.addEventListener('submit',async e=>{
    e.preventDefault();
    const button=form.querySelector('button');
    button.disabled=true;
    try {
        const item=cached.find(x=>x.id===Number(select.value));
        if(!item) throw new Error('Select an item.');
        const fresh=(await api('/api/inventory')).find(x=>x.id===item.id);
        if(!fresh || fresh.quantity!==item.quantity){await loadInventory();throw new Error('Stock changed. Review the current quantity and try again.');}
        const n=Number(amount.value);
        const quantity=mode.value==='add'?item.quantity+n:mode.value==='remove'?item.quantity-n:n;
        if(!Number.isSafeInteger(quantity)||quantity<0||quantity>2147483647) throw new Error('Enter a valid quantity; stock cannot be negative.');
        await api('/api/quantity',{id:item.id,quantity});
        amount.value=''; await loadInventory(); notice('Stock updated successfully.');
    } catch(err){notice(err.message);} finally {button.disabled=false;}
});
requireLogin().then(me=>{if(me)loadInventory().catch(err=>notice(err.message));});
