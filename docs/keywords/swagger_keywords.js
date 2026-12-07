// Usage: node swagger_keywords.js <puppeteerDir> <chromeExe> <outDir> <methods.json>
const [,, pptr, chrome, outDir, mfile] = process.argv;
const p = require(pptr); const fs = require('fs'); const path = require('path');
const methods = JSON.parse(fs.readFileSync(mfile, 'utf8'));
const sleep = ms => new Promise(r => setTimeout(r, ms));
(async () => {
  const b = await p.launch({ headless: true, executablePath: chrome, args: ['--no-sandbox'] });
  const page = await b.newPage();
  await page.setViewport({ width: 1500, height: 1200, deviceScaleFactor: 1.25 });
  page.setDefaultTimeout(30000);
  await page.goto('http://localhost:8081/swagger-ui/index.html', { waitUntil: 'networkidle2' });
  await page.waitForSelector('.opblock');
  for (const m of methods) {
    await page.goto('http://localhost:8081/swagger-ui/index.html', { waitUntil: 'networkidle2' });
    await page.waitForSelector('.opblock');
    const handles = await page.$$('.opblock.opblock-get');
    let op = null;
    for (const h of handles) {
      const dp = await h.evaluate(e => { const x = e.querySelector('.opblock-summary-path'); return x ? (x.getAttribute('data-path') || x.innerText.trim()) : ''; });
      if (dp.replace(/​/g, '') === m.path) { op = h; break; }
    }
    if (!op) throw Error('operation introuvable ' + m.path);
    await op.evaluate(e => e.scrollIntoView({ block: 'start' }));
    await (await op.$('.opblock-summary')).click();
    await op.waitForSelector('.try-out__btn');
    await (await op.$('.try-out__btn')).click();
    await sleep(500);
    for (const [k, v] of Object.entries(m.params)) {
      const row = await op.$(`tr[data-param-name="${k}"]`);
      if (!row) throw Error('param ' + k + ' absent pour ' + m.path);
      const sel = await row.$('select');
      if (sel) { await sel.select(v); } else { const inp = await row.$('input'); await inp.click({ clickCount: 3 }); await inp.type(v); }
    }
    await (await op.$('button.execute')).click();
    await op.waitForSelector('.live-responses-table .response-col_status', { timeout: 30000 });
    await sleep(1200);
    const status = await op.evaluate(e => { const c = e.querySelector('.live-responses-table tbody .response-col_status'); return c ? c.innerText.trim() : '?'; });
    const body = await op.evaluate(e => { const c = e.querySelector('.live-responses-table .highlight-code'); return c ? c.innerText : ''; });
    // élargit la zone du corps JSON pour qu'il soit visible en entier
    if (body.length < 2500) await op.evaluate(e => e.querySelectorAll('.highlight-code, .microlight, pre').forEach(x => { x.style.maxHeight = 'none'; x.style.overflow = 'visible'; }));
    else await op.evaluate(e => e.querySelectorAll('.live-responses-table .highlight-code, .live-responses-table .microlight').forEach(x => { x.style.maxHeight = '900px'; }));
    await sleep(300);
    const file = path.join(outDir, m.id + '_4_Swagger.png');
    const box = await op.boundingBox();
    const live = await (await op.$('.live-responses-table')).boundingBox();
    const sy = await page.evaluate(() => window.scrollY);
    await page.screenshot({ path: file, captureBeyondViewport: true, clip: { x: box.x, y: box.y + sy, width: box.width, height: (live.y + live.height + 16) - box.y } });
    console.log('SWAGGER', m.id, m.path, 'STATUS=' + status, 'BODY=' + body.replace(/\s+/g, ' ').slice(0, 300));
  }
  await b.close();
})().catch(e => { console.error('ERREUR', e); process.exit(1); });
