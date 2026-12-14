const $=id=>document.getElementById(id),phone=window.Phone;
const icons={
 search:'M17 17l5 5M19 10.5a8.5 8.5 0 1 1-17 0 8.5 8.5 0 1 1 17 0',
 layout:'M3 4h18v6H3zM3 14h18v6H3z',
 grid:'M3 3h7v7H3zM14 3h7v7h-7zM3 14h7v7H3zM14 14h7v7h-7z',
 pin:'M6 3h12l-2 3v5l4 4H4l4-4V6zM12 15v7',
 close:'M5 5l14 14M5 19L19 5',
 trash:'M3 6h18M9 6V3h6v3M6 6l1 15h10l1-15M10 10v7M14 10v7',
 Compras:'M2 3h3l3 13h11l3-9H6M10 20a1 1 0 1 0 0 .1M18 20a1 1 0 1 0 0 .1',
 Nota:'M4 3h16v12l-6 6H4zM14 21v-6h6M8 8h8M8 12h4',
 Lembrete:'M4 17h16l-2-3V9a6 6 0 1 0-12 0v5zM10 20q2 3 4 0M12 2v1',
 check:'M4 12l5 5L20 6'
};
function icon(k,s=21){return '<svg aria-hidden="true" width="'+s+'" height="'+s+'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><path d="'+icons[k]+'"/></svg>'}
for(let k of ['search','layout','close','trash'])$(k).innerHTML=icon(k);
const palette=['#ffeb93','#daceff','#bcebcf','#ffcad8','#bde4ff','#ffd09f'],names=['Amarelo','Lilás','Verde','Rosa','Azul','Laranja'],types=['Nota','Compras','Lembrete'];
let notes=[],current=null,filter=0,list=false,timer;
function toast(t){clearTimeout(timer);$('toast').textContent=t;$('toast').hidden=false;timer=setTimeout(()=>$('toast').hidden=true,3000)}
function store(next){
 try{let data=JSON.stringify(next);if(phone){if(!phone.save(data))throw Error()}else localStorage.notes=data;notes=next;return true}
 catch(e){toast('Falha ao salvar. Confira o espaço disponível.');return false}
}
function start(){
 let raw=phone?phone.read():localStorage.notes;
 if(raw)notes=JSON.parse(raw);
 else store([
 {id:'a',title:'Mercado',type:1,color:0,pin:true,body:'Pão integral\nLeite\nBanana\nCafé',checks:[true,false,true,false]},
 {id:'b',title:'Ideias pro sábado',type:0,color:1,body:'Piquenique no parque, fotos e um sorvete no fim da tarde ♡'},
 {id:'c',title:'Regar as plantas',type:2,color:2,body:'Não esquecer a varanda!',due:Date.now()+86400000,example:true},
 {id:'d',title:'Filmes pra ver',type:0,color:3,body:'O Auto da Compadecida\n\nCentral do Brasil'}]);
 draw()
}
function escapeText(t){return t.replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;')}
function clean(t){return t.normalize('NFD').replace(/[\u0300-\u036f]/g,'').toLowerCase()}
function buttons(id,labels,active,fn){$(id).innerHTML='';labels.forEach((t,i)=>{let b=document.createElement('button');b.type='button';b.textContent=t;b.className=i===active?'active':'';b.onclick=()=>fn(i);$(id).append(b)})}
function dueText(n){
 let d=new Date(n.due),now=new Date(),tomorrow=new Date();tomorrow.setDate(now.getDate()+1);
 let day=d.toDateString()===now.toDateString()?'Hoje':d.toDateString()===tomorrow.toDateString()?'Amanhã':d.toLocaleDateString('pt-BR');
 return n.done?'Concluído':day+' · '+d.toTimeString().slice(0,5)
}
function draw(){
 buttons('filters',['Tudo','Notas','Compras','Lembretes'],filter,i=>{filter=i;draw()});
 let data=notes.filter(n=>(!filter||n.type===filter-1)&&clean(n.title+' '+n.body).includes(clean($('query').value.trim()))).sort((a,b)=>Number(!!b.pin)-Number(!!a.pin));
 let board=$('board');board.innerHTML='';
 if(!data.length){board.textContent=$('query').value?'Nenhum post-it encontrado.':'Crie seu primeiro post-it nesta categoria.';return}
 let count=list?1:innerWidth>=900?4:innerWidth>=620?3:innerWidth<310?1:2;
 let cols=Array.from({length:count},()=>{let c=document.createElement('div');c.className='column';board.append(c);return c});
 data.forEach((n,i)=>{
 let a=document.createElement('article');a.style.setProperty('--color',palette[n.color]);
 a.innerHTML='<div class="row">'+icon(types[n.type],18)+types[n.type]+'<span class="grow"></span><button aria-label="'+(n.pin?'Desafixar':'Fixar')+'" class="pin '+(n.pin?'pinned':'')+'">'+icon('pin',18)+'</button></div><h2 class="'+(n.done?'strike':'')+'">'+escapeText(n.title)+'</h2>';
 if(n.type===1){
 n.body.split('\n').forEach((line,j)=>{a.insertAdjacentHTML('beforeend','<label class="item"><input type="checkbox" '+(n.checks[j]?'checked':'')+'><span>'+escapeText(line)+'</span></label>')});
 let total=n.checks.filter(Boolean).length;a.insertAdjacentHTML('beforeend','<progress max="'+n.checks.length+'" value="'+total+'"></progress><div>'+total+' de '+n.checks.length+'</div>');
 a.querySelectorAll('input').forEach((x,j)=>x.onchange=()=>{let checks=n.checks.slice();checks[j]=x.checked;update({...n,checks})})
 }else if(n.body)a.insertAdjacentHTML('beforeend','<p>'+escapeText(n.body)+'</p>');
 if(n.type===2)a.insertAdjacentHTML('beforeend','<small>'+dueText(n)+'</small>'+(n.example?'<br><small>Exemplo sem aviso</small>':''));
 a.querySelector('button').onclick=()=>update({...n,pin:!n.pin});
 a.onclick=e=>{if(!e.target.closest('label,button'))edit(n)};
 cols[i%count].append(a)
 })
}
function update(n){store(notes.map(x=>x.id===n.id?n:x));draw()}
function selectType(i){
 current.type=i;buttons('types',types,i,selectType);
 $('when').hidden=$('finished').hidden=i!==2;
 $('body').placeholder=i===1?'Um item por linha':'Escreva aqui…';
 $('body').required=i===1;$('date').required=i===2
}
function color(i){
 current.color=i;$('editor').style.background=palette[i];
 buttons('colors',names,i,color);
 Array.from($('colors').children).forEach((b,j)=>{b.setAttribute('aria-label',names[j]);b.style.background=palette[j];b.className=i===j?'chosen':'';b.innerHTML=i===j?icon('check'):''})
}
function edit(n){
 current=n?{...n}:{type:Math.max(0,filter-1),color:notes.length%6};
 $('heading').textContent=n?'Editar post-it':'Novo post-it';$('trash').hidden=!n;
 $('title').value=current.title||'';$('body').value=current.body||'';
 $('done').checked=!!current.done;let d=new Date(current.due||Date.now()+3600000);
 $('date').value=new Date(+d-d.getTimezoneOffset()*60000).toISOString().slice(0,16);
 selectType(current.type);color(current.color);$('shade').hidden=false;document.body.style.overflow='hidden';$('editor').scrollTop=0
}
function closeEditor(){$('shade').hidden=true;document.body.style.overflow='';current=null}
$('editor').onsubmit=e=>{
 e.preventDefault();let n={...current,title:$('title').value.trim(),body:$('body').value.trim(),done:current.type===2&&$('done').checked,due:current.type===2?new Date($('date').value).getTime():0,example:false};
 if(!n.title&&!n.body)return toast('Adicione um título ou texto.');
 if(!n.title)n.title=types[n.type];
 if(n.type===1){
 let items=n.body.split('\n').map(s=>s.trim()).filter(Boolean);
 if(!items.length)return toast('Adicione um item.');
 let old=(current.body||'').split('\n');
 n.checks=items.map(s=>{let i=old.indexOf(s);if(i<0)return false;old[i]=null;return !!(current.checks||[])[i]});n.body=items.join('\n')
 }else n.checks=[];
 if(n.type===2&&!n.done&&!(n.due>Date.now()))return toast('Escolha uma data e hora futuras.');
 if(!n.id)n.id=Date.now().toString(36);
 if(!store([n,...notes.filter(x=>x.id!==n.id)]))return;
 if(n.due&&!n.done&&phone)phone.alerts();
 closeEditor();filter=0;$('query').value='';draw();window.scrollTo(0,0);toast('Post-it salvo')
};
$('trash').onclick=()=>{if(confirm('Excluir este post-it?')&&store(notes.filter(n=>n.id!==current.id))){closeEditor();draw();toast('Post-it excluído')}};
$('close').onclick=closeEditor;$('add').onclick=()=>edit();
$('search').onclick=()=>{let q=$('query');q.hidden=!q.hidden;if(!q.hidden)q.focus();else{q.value='';draw()}};
$('query').oninput=draw;$('layout').onclick=()=>{list=!list;$('layout').innerHTML=icon(list?'grid':'layout');draw()};
function back(){if(current)closeEditor();else if(!$('query').hidden)$('search').click();else return false;return true}
window.onresize=draw;start();
