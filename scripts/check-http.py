# Run only on a disposable test instance: this test clears all points.
import http.client, time, urllib.parse, os
BASE='/lab4/'
PORT = int(os.environ.get('LAB4_HTTP_PORT', '18237'))
def req(method,path,data=None,cookie=None):
    conn=http.client.HTTPConnection('127.0.0.1',PORT,timeout=10)
    headers={}
    if data is not None:
        headers['Content-Type']='application/x-www-form-urlencoded'
        if not isinstance(data,str): data=urllib.parse.urlencode(data)
    if cookie: headers['Cookie']=cookie
    conn.request(method,BASE+path,data,headers)
    res=conn.getresponse(); body=res.read().decode('utf-8'); headers=dict(res.getheaders()); conn.close()
    return res.status,headers,body
for i in range(60):
    try:
        if req('GET','')[0]==200: break
    except Exception: time.sleep(1)
else: raise RuntimeError('server not ready')
status,headers,body=req('GET','')
assert status==200
assert req('POST','clear')[0]==302
assert req('GET','points')[0]==200
assert req('GET','assets/points.js')[0]==200
assert req('GET','assets/style.css')[0]==200
status,headers,body=req('POST','points','x=-5&x=-1&x=2&y=0&r=2')
assert status==302,(status,body[:300])
cookie=headers.get('Set-Cookie','').split(';')[0]
status,headers,body=req('GET','points',cookie=cookie)
assert status==200 and 'id="last-result"' in body and 'data-hit="true"' in body
# refresh should not duplicate
assert req('GET','points',cookie=cookie)[2].count('data-hit="true"')==2
for d in ['x=0&y=3&r=2','x=0.5&y=0&r=2','x=0&x=0&y=0&r=2','x=0&x=4&y=0&r=2','x=0&y=0&y=1&r=2','x=0&y=0&r=1&r=2','x=0&y=0&r=6','x=0&y=no&r=2','y=0&r=2']:
    assert req('POST','points',d)[0]==400,d
assert body.count('data-hit=')==3
assert 'X = -5' in body and 'X = -1' in body and 'X = 2' in body
assert req('GET','points')[2].count('data-hit=')==3
assert req('POST','points/graph','x=0&x=1&y=0&r=2')[0]==400
for x,y,hit in [('0.6','0.8','true'),('0.6','0.80000000000000000001','false'),('2','-1','true'),('-1','-1','false')]:
    status,headers,body=req('POST','points/graph',{'x':x,'y':y,'r':'2'})
    assert status==200 and 'id="history"' in body and 'data-hit="'+hit+'"' in body,(status,body[:300])
    assert 'data-hit="'+hit+'"' in body.split('<tbody>')[1].split('</tr>')[0]
assert req('POST','points/graph',{'x':'6.1','y':'0','r':'2'})[0]==400
status,headers,body=req('GET','')
assert status==200
assert '<strong>7</strong>' in body and 'class="hit">4</strong>' in body and 'class="miss">3</strong>' in body,body
status,headers,body=req('GET','points')
assert status==200 and body.count('data-hit=')==7
assert req('GET','clear')[0]==405
assert req('POST','clear')[0]==302
status,headers,body=req('GET','')
assert status==200 and '<strong>0</strong>' in body and 'Ещё не очищалось' not in body
assert 'Проверок пока нет' in req('GET','points')[2]
print('HTTP: both pages, CSS/JS, redirect and flash, refresh without duplicate, validation 400, graph fragment, 7 global checks (4 hits / 3 misses), clear only POST passed.')
