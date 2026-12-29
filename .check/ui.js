const {chromium}=require('playwright');const {execSync}=require('child_process');const fs=require('fs');
const ROOT=process.env.DEMO;const B='http://localhost:8088';let bad=0;
const q=s=>execSync(`docker compose exec -T qopt-db psql -U postgres -d qopt -qtA`,{cwd:ROOT,input:s}).toString().trim();
(async()=>{const b=await chromium.launch();const c=await b.newContext({viewport:{width:1440,height:900},deviceScaleFactor:2});const p=await c.newPage();
p.on('response',r=>{if(r.status()>=400)console.log('HTTP',r.status(),r.request().method(),r.url())});p.on('pageerror',e=>console.log('PAGEERROR',e.message));
const text=async(n,l=1500)=>{console.log(`=== ${n} ${p.url()}\n`+(await p.innerText('main')).replace(/\n+/g,' | ').slice(0,l));fs.mkdirSync('/tmp/shots',{recursive:true});await p.screenshot({path:`/tmp/shots/${n}.png`,fullPage:true})};
const guide=async n=>{fs.mkdirSync('/tmp/shots/guide',{recursive:true});await p.waitForTimeout(600);await p.screenshot({path:`/tmp/shots/guide/${n}.png`})};
const tour=async()=>{const s=p.getByText('Skip tour');if(await s.count())await s.first().click()};
const go=async(u)=>{await p.goto(B+u);await p.waitForTimeout(3000);await tour()};
const step=async(n,f)=>{try{await f();console.log('OK  ',n)}catch(e){bad++;console.log('FAIL',n,e.message.split('\n').slice(0,4).join(' '));await text('fail-'+n.replace(/\W+/g,'-')).catch(()=>{})}};
const btn=n=>p.getByRole('button',{name:n});
await p.goto(B);await p.waitForTimeout(2500);
if(await p.locator('#username').count()==0){await p.getByRole('link',{name:/sign in/i}).or(btn(/sign in/i)).first().click();await p.waitForTimeout(2500)}
await p.fill('#username','tester@example.org');await p.fill('#password','petclinic-demo');await p.keyboard.press('Enter');await p.waitForTimeout(5000);
await go('/projects/1/problems');console.log('MENU',(await p.locator('nav').allInnerTexts()).join(' || ').replace(/\n+/g,' | '));await text('problems',2500);
let tel,inv,ddl;
try{tel=q(`select r.problem_id from recommendation r join index_recommendation i on i.recommendation_id=r.id where i.table_name='owners' and i.index_ddl like '%("telephone")%' order by r.id limit 1`);
inv=q(`select r.problem_id from recommendation r join index_recommendation i on i.recommendation_id=r.id where i.table_name='invoices' order by r.id limit 1`);
ddl=q(`select i.index_ddl from index_recommendation i where i.table_name='owners' and i.index_ddl like '%("telephone")%' limit 1`)}catch(e){console.log('SQL',e.message)}
await guide('1-problems');await go(`/projects/1/problems/${tel}`);await guide('2-problem-owners');await go(`/projects/1/problems/${tel}?view=full`);await guide('2-problem-owners-full');await p.getByRole('link',{name:'Details',exact:true}).first().click();await p.waitForTimeout(3000);await guide('4-result-owners');
console.log('telephone problem',tel,'| invoices problem',inv,'|',ddl);
// 1. a fix without a test: Test now on the problem page
await step('test now',async()=>{await go(`/projects/1/problems/${inv}?view=full`);await text('problem-untested',2500);await guide('2-problem-untested-full');await go(`/projects/1/problems/${inv}`);await guide('2-problem-untested');await btn('Test now').first().click();await p.waitForTimeout(4000);await text('problem-testing',1500);await guide('3-test-start');await p.getByText(/Running the queries/).first().waitFor({timeout:120000}).then(()=>guide('3-test-running')).catch(()=>console.log('no running step seen'));
await p.getByRole('link',{name:'Details',exact:true}).first().waitFor({timeout:300000});await p.waitForTimeout(1000);await text('problem-tested',2000)});
await step('test details',async()=>{await p.getByRole('link',{name:'Details',exact:true}).first().click();await p.waitForTimeout(3000);await text('test-result',2500);await guide('4-result')});
// 2. reject and bring back
await step('reject',async()=>{await go(`/projects/1/problems/${inv}?view=full`);await btn('Reject').first().click();const d=p.getByRole('dialog');await d.getByLabel('Reason').fill('Not needed in this check.');await d.getByRole('button',{name:'Reject'}).click();await d.waitFor({state:'hidden'});
await go('/projects/1/problems');await p.waitForTimeout(1500);await p.locator('label').filter({hasText:/^Rejected/}).click();await p.waitForTimeout(2500);await text('rejected',900);await btn('Back to To do').first().click();await p.waitForTimeout(2500);await text('rejected-back',500)});
// 3. the prepared telephone fix goes through the plan
await step('add to plan',async()=>{await go(`/projects/1/problems/${tel}?view=full`);await text('telephone',2500);await btn('Add to plan').first().click();await p.waitForTimeout(2500);await p.getByRole('link',{name:'Open Fix plan'}).first().click();await p.waitForTimeout(3000);await text('plan',2500);await guide('5-plan')});
await step('show the prompt',async()=>{await p.getByText('Show the change').first().click();await p.waitForTimeout(600);await guide('5-plan-change');await p.getByText('Show the prompt').first().click();await p.waitForTimeout(800);await text('plan-prompt',2500);await guide('5-plan-prompt')});
await step('apply the index',async()=>{fs.writeFileSync(ROOT+'/demo/migrations/V8__owners_telephone_index.sql',ddl.replace(/;?\s*$/,';\n'));
console.log(execSync('docker compose up -d petclinic-migrate 2>&1 && sleep 8 && docker compose logs --no-log-prefix petclinic-migrate | tail -3',{cwd:ROOT}).toString())});
await step('check live',async()=>{await btn('Check live').click();await text('ask',300);console.log('DIALOG',(await p.getByRole('dialog').innerText()).replace(/\n+/g,' | '));await btn('Yes, check live').click();await p.waitForTimeout(3000);await text('live-before',1800)});
await step('open page',async()=>{const l=p.getByRole('link',{name:'Open page'}).first();const u=await l.getAttribute('href');console.log('LINK',u);
const x=await c.newPage();for(let i=1;i<=6;i++){if(i==3){await p.waitForTimeout(9000);await text('live-2-seen',900);await guide('6-live')}const r=await x.goto(u);console.log('page',i,r.status(),x.url());if(i==1)console.log((await x.innerText('body')).replace(/\n+/g,' | ').slice(0,300));await x.waitForTimeout(700)}await x.close();
await p.waitForTimeout(1500);console.log('BODY',(await p.innerText('body')).includes('It moved to Fixed'));await p.waitForTimeout(7000);await text('live-link-only',1500)});
await step('works live',async()=>{const t=execSync(`docker compose exec -T -e PGPASSWORD=petclinic petclinic-db psql -U petclinic -d petclinic -qtA -c "select telephone from owners where id in (1234,15678,39000,77,500,9999)"`,{cwd:ROOT}).toString().trim().split('\n');
const x=await c.newPage();for(const n of t){const r=await x.goto('http://localhost:8080/reports/owners-by-phone?telephone='+n);console.log('phone',r.status());await x.waitForTimeout(700)}await x.close();
await p.waitForTimeout(9000);await text('works',900);await p.locator('nav').getByRole('link',{name:/^Fixed/}).first().click();await p.waitForTimeout(3000);await guide('7-fixed');if(!(await p.innerText('main')).includes('owners'))throw new Error('Fixed page has no telephone fix');await text('fixed',1200)});
// 4. settings
for(const u of ['settings','settings/repository','live'])await step('page '+u,async()=>{await go('/projects/1/'+u);await text(u.replace('/','-'),1200)});
await step('search by endpoint',async()=>{await go('/projects/1/problems');await p.getByRole('searchbox').first().fill('visits-after');await p.waitForTimeout(1500);await text('search',700)});
for(const n of ['Latest'])await step('live '+n,async()=>{await go('/projects/1/live');await p.getByText(n,{exact:true}).first().click();await p.waitForTimeout(1500);await text('live-latest',900)});
console.log('REPO',await p.evaluate(async()=>(await fetch('/api/v1/projects/1/repository')).text()));
await b.close();console.log('FAILED STEPS',bad);process.exit(bad?1:0)})().catch(e=>{console.log('FAILED',e.message);process.exit(1)})
