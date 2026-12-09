import urllib.request as u, urllib.parse as p, http.cookiejar as cj, json, sys
base=sys.argv[1] if len(sys.argv)>1 else 'http://127.0.0.1:5000'
def client(): return u.build_opener(u.HTTPCookieProcessor(cj.CookieJar()))
def call(c,path,data=None,status=200):
    try:
        r=c.open(base+path,None if data is None else p.urlencode(data).encode()); code=r.status; body=r.read()
    except u.HTTPError as e: code=e.code; body=e.read()
    assert code==status,(path,code,body)
    return body
m=client(); staff=client()
assert json.loads(call(m,'/api/status'))['databaseMode']=='demo'
call(m,'/api/login',{'employeeId':'Tirth Patel','password':'Tirth@1104'})
call(staff,'/api/login',{'employeeId':'Staff','password':'Staff2026'})
assert b'Back to Dashboard' in call(m,'/orders?itemId=2')
call(staff,'/orders',status=403); call(staff,'/api/orders',status=403)
def qty(id): return next(i['quantity'] for i in json.loads(call(m,'/api/inventory')) if i['id']==id)
def orders(): return json.loads(call(m,'/api/orders'))
order={'itemId':2,'quantity':7,'supplier':'Demo supplier'}
call(staff,'/api/orders/create',order,403)
call(m,'/api/orders/create',{**order,'quantity':0},400)
call(m,'/api/orders/create',{**order,'itemId':3},409)
before=qty(2); call(m,'/api/orders/create',order); assert qty(2)==before
call(m,'/api/orders/create',order,409)
id=orders()[-1]['id']; call(m,'/api/orders/receive',{'id':id}); assert qty(2)==before+7
call(m,'/api/orders/receive',{'id':id},409); assert qty(2)==before+7
call(m,'/api/orders/create',{**order,'itemId':4}); id=orders()[-1]['id']; before=qty(4)
call(m,'/api/orders/cancel',{'id':id}); assert qty(4)==before
call(m,'/api/orders/receive',{'id':id},409)
call(m,'/api/orders/create',{**order,'itemId':4}); assert orders()[-1]['status']=='OPEN'
assert b'Order received' in call(m,'/api/activity.csv')
print('PASS: order page, permissions, validation, duplicate protection, receipt once, cancellation, reorder, audit history')
