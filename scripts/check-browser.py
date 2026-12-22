from playwright.sync_api import sync_playwright, expect
import urllib.request, time, os
BASE='http://127.0.0.1:'+os.environ.get('LAB4_HTTP_PORT','18237')+'/lab4/'
# pip install playwright; playwright install chromium
# Use a clean test deployment: the test adds and clears points.
for i in range(60):
    try:
        if urllib.request.urlopen(BASE,timeout=2).status==200: break
    except Exception: time.sleep(1)
else: raise RuntimeError('WildFly did not start')
with sync_playwright() as p:
    browser=p.chromium.launch(executable_path=os.environ.get('LAB4_CHROMIUM'),headless=True,args=['--no-sandbox','--disable-dev-shm-usage','--disable-gpu','--no-proxy-server'])
    c=browser.new_context(viewport={'width':1100,'height':1000})
    page=c.new_page()
    errors=[]
    page.on('pageerror',lambda e: errors.append(str(e)))
    page.goto(BASE)
    expect(page.locator('.statistics strong')).to_have_text(['0','0','0'])
    page.get_by_role('link',name='Проверка точек').click()
    expect(page.locator('header')).to_contain_text('566641')
    expect(page.locator('header')).to_contain_text('P3207')
    expect(page.locator('header')).to_contain_text('Замалин Михаил Константинович')
    boxes=page.locator('input[name=x][type=checkbox]')
    expect(boxes).to_have_count(9)
    assert boxes.evaluate_all('(el) => el.map(e=>e.value)')==['-5','-4','-3','-2','-1','0','1','2','3']
    assert page.locator('.radius-button').evaluate_all('(el) => el.map(e=>e.dataset.radius)')==['1','2','3','4','5']
    graph=page.locator('#graph')
    graph.click(position={'x':210,'y':210})
    expect(page.locator('#message')).to_contain_text('сначала выберите R')
    page.locator('#check-button').click()
    expect(page.locator('#message')).to_contain_text('хотя бы одно')
    # checkbox selections really are independent, including explicit deselection
    for v in ['-5','-1','2']: page.locator(f'input[name=x][value="{v}"]').check()
    expect(page.locator('input[name=x]:checked')).to_have_count(3)
    page.locator('input[name=x][value="-1"]').uncheck()
    expect(page.locator('input[name=x]:checked')).to_have_count(2)
    page.locator('input[name=x][value="-1"]').check()
    page.locator('#y').fill('3')
    page.locator('button[data-radius="2"]').click()
    page.locator('#check-button').click()
    expect(page.locator('#message')).to_contain_text('строго между')
    page.locator('#y').fill('0')
    page.locator('#check-button').click()
    expect(page.locator('#last-result')).to_contain_text('X = -5')
    expect(page.locator('#last-result')).to_contain_text('X = -1')
    expect(page.locator('#last-result')).to_contain_text('X = 2')
    expect(page.locator('#history tr[data-hit]')).to_have_count(3)
    expect(page.locator('#history tr[data-hit="true"]')).to_have_count(2)
    page.reload()
    expect(page.locator('#history tr[data-hit]')).to_have_count(3)
    # actual Canvas click at fractional coordinates
    box=graph.bounding_box()
    for x,y,result in [(0.5,0.5,'true'),(-2,-2,'false')]:
        graph.click(position={'x':box['width']/2+x*box['width']/12,'y':box['height']/2-y*box['height']/12})
        expect(page.locator('#history tr[data-hit]').first).to_have_attribute('data-hit',result)
    expect(page.locator('#history tr[data-hit]')).to_have_count(5)
    assert page.locator('button[data-radius="2"]').get_attribute('aria-pressed')=='true'
    canvas_before=graph.evaluate('(el)=>el.toDataURL()')
    page.locator('button[data-radius="5"]').click()
    assert graph.evaluate('(el)=>el.toDataURL()')!=canvas_before
    for i in range(9): boxes.nth(i).check()
    expect(page.locator('input[name=x]:checked')).to_have_count(9)
    page.locator('#y').fill('0')
    page.locator('#check-button').click()
    expect(page.locator('#history tr[data-hit]')).to_have_count(14)
    expect(page.locator('#last-result > div')).to_have_count(9)
    # separate browser context sees same history/stats
    other=browser.new_context(viewport={'width':1100,'height':800})
    stats=other.new_page()
    stats.goto(BASE)
    expect(stats.locator('.statistics strong')).to_have_text(['14','9','5'])
    stats.locator('#open-clear').click()
    expect(stats.locator('#clear-dialog')).to_be_visible()
    stats.locator('#cancel-clear').click()
    expect(stats.locator('#clear-dialog')).not_to_be_visible()
    expect(stats.locator('.statistics strong')).to_have_text(['14','9','5'])
    stats.locator('#open-clear').click()
    stats.locator('#clear-dialog button[type=submit]').click()
    expect(stats.locator('.statistics strong')).to_have_text(['0','0','0'])
    expect(stats.locator('.clear-date')).not_to_contain_text('Ещё не очищалось')
    page.reload()
    expect(page.locator('#history tr[data-hit]')).to_have_count(0)
    assert not errors,errors
    browser.close()
    print('Browser: 3 and 9 independent checkbox selections, deselection, validation, batch results, Canvas click/redraw, radius switch, flash/refresh, cross-session stats, modal cancel/confirm, clear all passed.')
