import urllib.request as u, urllib.parse as p, http.cookiejar as cj, json
import sys
base=sys.argv[1] if len(sys.argv)>1 else 'http://127.0.0.1:5000'
def client(): return u.build_opener(u.HTTPCookieProcessor(cj.CookieJar()))
def call(c,path,data=None,status=200):
 try:
  r=c.open(base+path,None if data is None else p.urlencode(data).encode()); code=r.status; body=r.read(); headers=r.headers
 except u.HTTPError as e: code=e.code;body=e.read();headers=e.headers
 assert code==status,(path,code,body);return body,headers
m=client(); st=client(); anon=client()
assert json.loads(call(anon,"/api/status")[0])["databaseMode"] == "demo", "Run only against a fresh demo server"
assert b'Employee Login' in call(anon,'/dashboard')[0]
call(m,'/api/login',{'employeeId':'Tirth Patel','password':'Tirth@1104'});call(st,'/api/login',{'employeeId':'Staff','password':'Staff2026'})
for path in ['dashboard','inventory','search','quantity','low-stock','manage-items','reports','employees','activity']:
 b,_=call(m,'/'+path);assert b'Main Dashboard' in b;assert path=='dashboard' or b'Back to Dashboard' in b
for path in ['manage-items','reports','employees','activity','api/activity','api/inventory.csv']:call(st,'/'+path,status=403)
for path in ['dashboard','inventory','search','quantity','low-stock']:call(st,'/'+path)
assert len(json.loads(call(m,'/api/inventory')[0]))==5
assert len(json.loads(call(m,'/api/inventory?search=coffee')[0]))==1
call(st,'/api/quantity',{'id':1,'quantity':7});call(st,'/api/quantity',{'id':1,'quantity':-1},400)
call(m,'/api/items/add',{'name':'Test Cups','categoryId':2,'quantity':10,'minimumQty':5})
items=json.loads(call(m,'/api/inventory?search=Test+Cups')[0]);assert len(items)==1
call(m,'/api/items/edit',{'id':items[0]['id'],'name':'Test Cups Updated','categoryId':2,'quantity':12,'minimumQty':5})
call(m,'/api/employees/add',{'employeeId':'Test Staff','password':'Testpass123!','role':'staff'})
assert len(json.loads(call(m,'/api/activity')[0]))==4
assert b'Quantity updated' in call(m,'/api/activity.csv')[0]
assert b'Test Cups Updated' in call(m,'/api/inventory.csv')[0]
assert json.loads(call(m,'/api/reports')[0])['items']==6
assert any(x['id']==1 for x in json.loads(call(m,'/api/low-stock')[0]))
call(m,'/api/logout',{});call(m,'/api/me',status=401)
print('PASS: startup, nine pages, manager/staff permissions, search, quantity validation, low stock, add/edit, employee creation, reports, activity, CSV, logout.')
