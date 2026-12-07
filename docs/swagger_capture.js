const p=require('C:\\Users\\proxy_ih9ghpv\\AppData\\Local\\npm-cache\\_npx\\4b4c857f6efdfb61\\node_modules\\puppeteer');
(async()=>{
 const b=await p.launch({headless:true,executablePath:'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe',args:['--no-sandbox','--disable-dev-shm-usage']});
 const page=await b.newPage({viewport:{width:1600,height:1400},deviceScaleFactor:1});
 page.setDefaultTimeout(20000);await page.goto('http://localhost:8081/swagger-ui/index.html',{waitUntil:'networkidle2'});
 const ops=await page.$$('.opblock');let op=null;
 for(const o of ops){const t=await o.evaluate(e=>e.innerText);if(t.includes('/vehicule/{idVehicule}/equipements/{idEquipement}')&&t.includes('PUT')){op=o;break;}}
 if(!op)throw Error('operation not found');
 await op.evaluate(e=>e.scrollIntoView({block:'start'}));await (await op.$('.opblock-summary')).click();
 await page.waitForSelector('.opblock.is-open .try-out__btn');await (await op.$('.try-out__btn')).click();
 const inputs=await op.$$('input[type="text"]');await inputs[0].type('999999');await inputs[1].type('999999');
 await new Promise(r=>setTimeout(r,400));
 const req='C:\\xampp\\htdocs\\autoloc-api\\docs\\TP_AOP_Captures\\18_Swagger_Request_999999.png';
 await page.screenshot({path:req,fullPage:false});console.log('REQUEST_CAPTURE',req);
 await (await op.$('.execute')).click();
 await page.waitForFunction(()=>{const e=document.querySelector('.opblock.is-open .responses-wrapper .response');return e&&e.innerText.includes('500')},{timeout:20000});
 await new Promise(r=>setTimeout(r,700));
 await op.evaluate(e=>{const x=e.querySelector('.responses-wrapper');x.scrollIntoView({block:'start'});});
 await new Promise(r=>setTimeout(r,400));
 const res='C:\\xampp\\htdocs\\autoloc-api\\docs\\TP_AOP_Captures\\19_Swagger_Response_500.png';
 await page.screenshot({path:res,fullPage:false});console.log('RESPONSE_CAPTURE',res);
 console.log('RESPONSE_TEXT',await op.evaluate(e=>e.querySelector('.responses-wrapper').innerText.slice(0,1600)));
 await b.close();
})().catch(e=>{console.error(e);process.exit(1)});