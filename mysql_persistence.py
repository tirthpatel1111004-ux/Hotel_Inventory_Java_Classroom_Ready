"""Run against a dedicated classroom MySQL database, never production data.
First: python3 tests/mysql_persistence.py write URL
Restart Java server with the same database, then run: ... verify URL
"""
import http.cookiejar
import json
import os
from pathlib import Path
import sys
import urllib.parse
import urllib.request
import uuid

phase, base = sys.argv[1:3]
state_path = Path(__file__).resolve().parent / '.mysql-test-state.json'
client = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(http.cookiejar.CookieJar()))

def call(path, data=None):
    with client.open(base + path, None if data is None else urllib.parse.urlencode(data).encode(), timeout=10) as response:
        body = response.read()
        return json.loads(body) if 'json' in response.headers.get('Content-Type', '') else body

assert call('/api/status')['databaseMode'] == 'mysql', 'Real MySQL mode required'
call('/api/login', {'employeeId': os.getenv('HOTEL_TEST_MANAGER', 'Tirth Patel'), 'password': os.getenv('HOTEL_TEST_PASSWORD', 'Tirth@1104')})
if phase == 'write':
    assert not state_path.exists(), 'Finish previous verification first or remove test state intentionally.'
    name = 'Persistence test ' + uuid.uuid4().hex[:12]
    call('/api/items/add', {'name': name, 'categoryId': 2, 'quantity': 1, 'minimumQty': 5})
    item = next(i for i in call('/api/inventory') if i['name'] == name)
    call('/api/orders/create', {'itemId': item['id'], 'quantity': 6, 'supplier': 'Test supplier'})
    order = next(o for o in call('/api/orders') if o['itemId'] == item['id'])
    employee = 'Test ' + uuid.uuid4().hex[:12]
    call('/api/employees/add', {'employeeId': employee, 'password': 'Testpass123!', 'role': 'staff'})
    call('/api/orders/receive', {'id': order['id']})
    assert next(i for i in call('/api/inventory') if i['id'] == item['id'])['quantity'] == 7
    state_path.write_text(json.dumps({'name': name, 'item': item['id'], 'order': order['id'], 'employee': employee}))
    print('WRITE PASS. Stop Java server, restart in MySQL mode, then run verify.')
elif phase == 'verify':
    state = json.loads(state_path.read_text())
    assert next(i for i in call('/api/inventory') if i['id'] == state['item'])['quantity'] == 7
    assert next(o for o in call('/api/orders') if o['id'] == state['order'])['status'] == 'RECEIVED'
    assert any(u['employeeId'] == state['employee'] for u in call('/api/employees'))
    assert any(a['action'] == 'Order received' and a['details'] == 'Order #' + str(state['order']) for a in call('/api/activity'))
    assert state['name'].encode() in call('/api/inventory.csv')
    state_path.unlink()
    print('VERIFY PASS: inventory, received order, employee and activity retained after restart.')
else:
    raise SystemExit('Use write or verify')
