const $=id=>document.getElementById(id);
let worker=null,timer=null,history=[];
try{history=JSON.parse(localStorage.getItem('history')||'[]');$('source').value=localStorage.getItem('code')||$('source').value}catch(e){}
function show(id){document.querySelectorAll('section').forEach(s=>s.hidden=s.id!==id);if(id==='history')renderHistory()}
document.querySelectorAll('nav button').forEach(b=>b.onclick=()=>show(b.dataset.view));
$('theme').onclick=()=>document.body.classList.toggle('light');
let fontSize=15;
try{fontSize=Math.max(10,Math.min(32,Number(localStorage.getItem('fontSize'))||15))}catch(e){}
function resizeText(delta){fontSize=Math.max(10,Math.min(32,fontSize+delta));document.documentElement.style.setProperty('--code-size',fontSize+'px');try{localStorage.setItem('fontSize',String(fontSize))}catch(e){}}
resizeText(0);
$('larger').onclick=()=>resizeText(1);
$('smaller').onclick=()=>resizeText(-1);
function status(text){$('fileStatus').textContent=text}
window.fileResult=(event,name,code)=>{if(event==='error'){status(code);return}if(event==='opened')$('source').value=code;$('filename').textContent=name;try{localStorage.setItem('code',$('source').value)}catch(e){}status(event==='opened'?'Opened '+name:'Saved '+name)};
$('open').onclick=()=>{if(confirm('Open another file? Save any unsaved changes first.'))AndroidFiles.open()};
function saveCode(asNew){try{localStorage.setItem('code',$('source').value);AndroidFiles.save($('source').value,$('filename').textContent,asNew)}catch(e){status('Could not save: '+e.message)}}
$('save').onclick=()=>saveCode(false);
$('saveas').onclick=()=>saveCode(true);
$('clear').onclick=()=>$('output').textContent='';
function tile(id,title,code){let a=document.createElement('article'),h=document.createElement('h3'),b=document.createElement('button');h.textContent=title;b.textContent='Open code';b.onclick=()=>{$('source').value=code;show('editor')};a.append(h,b);$(id).append(a)}
tile('learn','Variables','name = "Student"\nprint(name)');tile('learn','Loops','for i in range(5):\n    print(i)');tile('learn','Functions','def greet(name):\n    return "Hello " + name\nprint(greet("Student"))');
tile('challenges','Add two numbers','a, b = 12, 18\n# Print their sum');tile('challenges','Factorial','n = 5\n# Calculate factorial');tile('challenges','Palindrome','word = "madam"\n# Check palindrome');
function renderHistory(){$('history').replaceChildren();history.forEach(h=>tile('history',h.time,h.code));if(!history.length)$('history').textContent='No runs yet.'}
function finish(msg){clearTimeout(timer);if(worker)worker.terminate();worker=null;$('run').disabled=false;$('stop').disabled=true;$('output').textContent+='\n'+msg;history.unshift({time:new Date().toLocaleString(),code:$('source').value});history=history.slice(0,20);try{localStorage.setItem('history',JSON.stringify(history))}catch(e){}}
$('stop').onclick=()=>finish('Stopped.');
$('run').onclick=()=>{if(worker)return;$('run').disabled=true;$('stop').disabled=false;$('output').textContent='Loading Python runtime…\n';try{worker=new Worker('worker.js');worker.onmessage=e=>{let d=e.data;if(d.type==='ready'){$('output').textContent='';clearTimeout(timer);timer=setTimeout(()=>finish('Execution timed out.'),15000)}else if(d.type==='output'){$('output').textContent+=d.text+'\n'}else finish(d.text)};worker.onerror=e=>finish('Runtime error: '+e.message);worker.postMessage({code:$('source').value,input:$('stdin').value});timer=setTimeout(()=>finish('Runtime loading timed out. Check internet.'),90000)}catch(e){finish(String(e))}};
