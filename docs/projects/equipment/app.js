let state,tab='overview',java=false,selected='DEMO002',filter='',guide=false,step=0;
const $=s=>document.querySelector(s),esc=s=>String(s??'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c])),fmt=d=>d?new Date(d).toLocaleString('zh-TW',{hour12:false}):'尚未離館',mask=id=>id.startsWith('DEMO')?id:id.slice(0,2)+'••••••'+id.slice(-2),name=id=>state.visitors.find(v=>v.id===id)?.name||id;
const active=()=>state.visits.filter(r=>!r.exited),today=d=>new Date(d).toLocaleDateString()===new Date().toLocaleDateString();
const sampleNumbers = LibraryModel.sampleNumbers;
const visitorNumber = id => sampleNumbers[id] || (/^\d{11}$/.test(id)?id:/^DEMO\d+$/.test(id)?'000'+id.slice(4).padStart(8,'0'):mask(id));
const resolveVisitor = value => {
    const query=value.trim().toUpperCase();
    return state.visitors.find(v=>v.id===query || visitorNumber(v.id)===query)?.id || query;
};
function newVisitorNumber(){return LibraryModel.nextVisitorNumber(state);}
const avatarStyle = v => v.avatar || ({DEMO001:1, DEMO002:5, DEMO003:7, DEMO090:10}[v.id] || 2);
const portrait = (variant,mini=false) => {
    const i=Math.min(20,Math.max(1,Number(variant)||1))-1;
    const x=[139,372,604,837,1070][i%5], y=[115,312,507,703][Math.floor(i/5)];
    return '<span class="portrait'+(mini?' portrait-mini':'')+'" style="--portrait-x:'+((x-79)/1049*100)+'%;--portrait-y:'+((y-79)/659*100)+'%" aria-hidden="true"></span>';
};
function avatarPicker(current){
    return '<fieldset class="avatar-picker"><legend>選擇頭像</legend><div>'+
        Array.from({length:20},(_,i)=>'<label><input type="radio" name="avatar" value="'+(i+1)+'" '+(i+1===current?'checked':'')+'><span>'+portrait(i+1)+'<span>'+(i+1)+'</span></span></label>').join('')+'</div></fieldset>';
}
function visitorPicker(){
    return '<div class="visitor-picker"><label class="field">選擇來賓<select id="quick-visitor"><option value="">請選擇</option>'+
        state.visitors.map(v=>'<option value="'+esc(v.id)+'" '+(v.id===selected?'selected':'')+'>'+esc(v.name)+'｜'+esc(visitorNumber(v.id))+'</option>').join('')+
        '</select></label><button class="secondary" id="quick-register">新增來賓</button></div>';
}
function openAvatar(id){
    const v=state.visitors.find(row=>row.id===id);
    if(!v)return;
    $('#dialogtitle').textContent='更換頭像';
    $('#fields').innerHTML=avatarPicker(avatarStyle(v));
    $('#editform').onsubmit=async e=>{
        e.preventDefault();
        const submit=e.target.querySelector('[type=submit]');
        submit.disabled=true;
        if(await act({action:'avatar',id,avatar:new FormData(e.target).get('avatar')}))$('#editor').close();
        submit.disabled=false;
    };
    $('#editor').showModal();
}
function toast(m,error=false){$('#toast').textContent=m;$('#toast').className=error?'error':'';$('#toast').style.display='block';clearTimeout(toast.timer);toast.timer=setTimeout(()=>$('#toast').style.display='none',4500);}
async function act(p){try{let message;if(java){const r=await fetch('/api/command',{method:'POST',body:new URLSearchParams(p)});const j=await r.json();if(!r.ok)throw Error(j.message||'操作失敗');message=j.message;state=await (await fetch('/api/state')).json();}else{const stored=p.action==='register'?localStorage.getItem('libraryflow-v1'):null;const result=LibraryModel.command(stored?JSON.parse(stored):state,p);localStorage.setItem('libraryflow-v1',JSON.stringify(result.state));state=result.state;message=result.message;}if(p.action==='register')selected=message.match(/[0-9]{11}$/)?.[0]||selected;render();toast(message);return true;}catch(e){toast(e.message,true);return false;}}
function table(headers,rows){return '<div class="tablewrap"><table><thead><tr>'+headers.map(h=>'<th>'+h+'</th>').join('')+'</tr></thead><tbody>'+(rows.length?rows.map(r=>'<tr>'+r.map(c=>'<td>'+c+'</td>').join('')+'</tr>').join(''):'<tr><td colspan="'+headers.length+'" class="empty">目前沒有符合的紀錄</td></tr>')+'</tbody></table></div>';}
const button=(label,action,id,record='',cls='smallbtn')=>`<button class="${cls}" data-action="${action}" data-id="${esc(id)}" data-record="${esc(record)}">${label}</button>`;
function pageTop(title,desc,actions=''){return `<div class="top"><div><h1>${title}</h1><p class="muted">${desc}</p></div><div class="actions">${actions}</div></div>`;}
let closingPreview='';
function closingClock(now=new Date()){
    const at=new Date(now);
    if(closingPreview==='soon')at.setHours(20,40,0,0);
    if(closingPreview==='after')at.setHours(21,5,0,0);
    return at;
}
function durationText(entered, now=new Date()){
    const minutes=Math.max(0,Math.floor((now-new Date(entered))/60000));
    if(minutes<1)return '未滿 1 分鐘';
    const hours=Math.floor(minutes/60);
    return hours?hours+' 小時 '+(minutes%60)+' 分':minutes+' 分鐘';
}
function closingStatus(visits, now, preview=false){
    const closing=new Date(now);
    closing.setHours(21,0,0,0);
    const minutes=Math.ceil((closing-now)/60000);
    const pending=visits.filter(r=>!r.exited&&(preview||new Date(r.entered)<=now));
    const previous=pending.filter(r=>LibraryModel.day(r.entered)<LibraryModel.day(now));
    const current=pending.filter(r=>LibraryModel.day(r.entered)===LibraryModel.day(now));
    return {previous,current,minutes,closed:now>=closing,soon:minutes<=30&&now<closing};
}
function closingPanel(now){
    const {previous,current,minutes,closed,soon}=closingStatus(state.visits,now,!!closingPreview);
    const list=(heading,rows)=>'<section class="closing-group"><h3>'+esc(heading)+'</h3><ul>'+rows.map(r=>
        '<li><a href="#visit-'+esc(r.token)+'">'+esc(name(r.visitorId))+'</a> <span class="muted">'+esc(fmt(r.entered))+' 簽到</span></li>').join('')+'</ul></section>';
    return (previous.length?list('前日及更早尚未簽退（'+previous.length+' 人）',previous):'')+
        (closed&&current.length?list('閉館後待確認（'+current.length+' 人）',current):'')+
        (soon&&current.length?list('距閉館 '+minutes+' 分鐘，館內 '+current.length+' 人',current):'')+
        (!previous.length&&(!(closed||soon)||!current.length)?'<p class="muted">目前無待確認紀錄。</p>':'');
}
function visitRows(rows,history=false){
    return rows.map(r=>[
        '<span id="visit-'+esc(r.token)+'">'+esc(name(r.visitorId))+'</span><small>'+esc(visitorNumber(r.visitorId))+'</small>',
        '<span class="pill '+(r.exited?'':'green')+'">'+(r.exited?'已簽退':'已簽到')+'</span>',
        esc(fmt(r.entered)),
        history?(r.exited?esc(fmt(r.exited)):'尚未簽退')
            :'<span data-duration="'+esc(r.entered)+'">'+esc(durationText(r.entered))+'</span>',
        r.exited?'已簽退':button('簽退','exit',r.visitorId)
    ]);
}
function updateOverviewClock(now=new Date()){
    if(tab!=='overview')return;
    document.querySelectorAll('[data-duration]').forEach(cell=>{
        const value=durationText(cell.dataset.duration,now);
        if(cell.textContent!==value)cell.textContent=value;
    });
    const slot=$('#closing-items');
    if(slot){
        const content=closingPanel(closingClock(now));
        if(slot.dataset.rendered!==content){
            slot.innerHTML=content;
            slot.dataset.rendered=content;
        }
    }
}
function overview(){const n=active().length,entries=state.visits.filter(r=>today(r.entered)).length,unique=new Set(state.visits.filter(r=>today(r.entered)).map(r=>r.visitorId)).size;return pageTop('館務總覽','',`<button class="secondary" id="guide">展示引導</button><button class="primary" data-nav="desk">辦理入館</button>`)+
`<section class="hero"><div><h2>閱覽區容量</h2><button class="secondary" data-nav="visitors">查看來賓檔案</button></div><div class="occupancy"><strong>${n}<span style="font-size:22px;color:#93acd0"> / 6</span></strong><div class="caption">在館人數／上限</div><div class="bar"><span style="width:${n/6*100}%"></span></div></div></section>`+
`<section class="stats"><div class="stat"><label>目前館內人數</label><strong class="accent">${n}</strong><small>有效入館，尚未簽退</small></div><div class="stat"><label>今日入館人次</label><strong>${entries}</strong><small>今日不重複來賓 ${unique} 人</small></div><div class="stat"><label>累計建檔來賓</label><strong>${state.visitors.length}</strong><small>依證件編號去重</small></div><div class="stat"><label>待處理違規</label><strong class="warn">${state.violations.filter(r=>!r.resolved).length}</strong><small>未解除者暫停再次入館</small></div></section>`+
`<div class="grid"><section class="card"><div class="cardhead"><h2>在館動態</h2><span class="badge">${n} 位館內來賓</span></div>${table(['來賓','狀態','入館時間','在館時長','操作'],visitRows(active()))}</section><section class="card"><div class="cardhead"><h2>館務待辦</h2><span class="badge">閉館 21:00</span></div><div id="closing-items"></div><details class="closing-preview"><summary>預覽閉館情境</summary><label class="field">顯示時間<select id="closing-preview"><option value="">現在</option><option value="soon">20:40，閉館前</option><option value="after">21:05，閉館後</option></select></label><p class="muted">以目前在館名單預覽，實際簽退時間照常記錄。</p></details></section></div>`;}
function desk(){let v=state.visitors.find(v=>v.id===selected),r=active().find(r=>r.visitorId===selected);return pageTop('入離館服務','輸入來賓編號查詢。',`<button class="primary" id="register">新增來賓</button>`)+`<div class="grid"><section class="card"><h2>查詢來賓</h2>${visitorPicker()}<form id="lookup" class="searchrow"><label class="sr" for="lookupid" hidden>證件編號</label><input id="lookupid" placeholder="輸入來賓編號" value="${esc(state.visitors.some(v=>v.id===selected)?visitorNumber(selected):selected)}" maxlength="120" required><button class="primary">查詢</button></form>${v?`<div class="profile">${portrait(avatarStyle(v))}<div><h2>${esc(v.name)}</h2><span class="muted">${esc(visitorNumber(v.id))} · ${esc(v.unit)}</span></div>${button("更換頭像","avatarform",v.id)}</div><p><span class="pill ${v.blocked?'red':r?'green':''}">${r?'已簽到':v.blocked?'暫停入館':'可簽到'}</span></p><div class="actions">${r?button('簽退','exit',v.id,'','primary'):v.blocked?'':button('簽到','enter',v.id,'','primary')}</div>${r?`<div class="meter"><b>臨時通行證 ${esc(r.token)}</b><p class="muted">${esc(fmt(r.entered))} 起有效，簽退即失效。僅模擬閱覽區通行。</p></div>`:''}`:'<div class="empty">查無來賓，請新增建檔。</div>'}</section><section class="card"><h2>通行證驗證</h2><p class="muted">輸入通行證編號，查詢是否有效。</p><form id="passform" class="searchrow"><input id="pass" aria-label="通行證編號" placeholder="例如 PASS-101" required><button class="secondary">驗證</button></form><div id="passresult" aria-live="polite"></div><div class="notice">離館或停權後，通行證失效。</div><h3>櫃台流程</h3><div class="steps"><div class="step">首次到訪請先建檔</div><div class="step">再次來訪依來賓編號查詢</div><div class="step">檢查違規、重複入館與容量</div><div class="step">離館回收憑證，保留歷史紀錄</div></div></section></div>`;}
function visitors(){const rows=state.visitors.filter(v=>(v.name+visitorNumber(v.id)+v.id+v.unit).toLowerCase().includes(filter.toLowerCase()));return pageTop('來賓檔案','','<button class="primary" id="register">新增來賓</button>')+`<section class="card"><form id="searchform" class="searchrow"><input id="search" value="${esc(filter)}" aria-label="搜尋來賓" placeholder="搜尋姓名、證件或所屬單位"><button class="secondary">搜尋</button></form>${table(['姓名／證件','所屬單位','歷次到訪','入館資格','操作'],rows.map(v=>['<span class="portrait-row">'+portrait(avatarStyle(v),true)+esc(v.name)+'</span>'+`<small>${esc(visitorNumber(v.id))}</small>`,esc(v.unit),state.visits.filter(r=>r.visitorId===v.id).length,`<span class="pill ${v.blocked?'red':'green'}">${v.blocked?'暫停入館':'正常'}</span>`,button('服務台','select',v.id)+' '+button('更換頭像','avatarform',v.id)]))}</section>`;}
function visitorTasks({rows,reservations,credits,points}) {
    const today=LibraryModel.day(new Date());
    const items=[];
    if(points===0){
        const trigger=[...credits].reverse().find(e=>e.kind==='late'&&e.delta<0);
        const index=rows.findIndex(r=>r.id===trigger?.loanId);
        items.push(['待館員複核',index>=0?rows[index].title:'查看積分異動',index>=0?'loan-'+index:'credit-history']);
    }
    rows.forEach((row,index)=>{
        if(row.returned)return;
        const due=LibraryModel.due(row);
        if(due<=today)items.push([due===today?'今日到期':'已逾期',row.title,'loan-'+index]);
    });
    if(points>0)reservations.forEach((row,index)=>{
        items.push(['預約待取',row.title,'reservation-'+index]);
    });
    if(!items.length)return '';
    return '<section class="visitor-tasks" aria-label="來賓待辦"><h3>來賓待辦</h3><ul>'+
        items.map(([status,title,target])=>'<li><button type="button" class="secondary" data-task-target="'+target+'"><strong>'+esc(status)+'</strong><span>'+esc(title)+'</span></button></li>').join('')+
        '</ul></section>';
}
function focusTask(target) {
    const cell=document.getElementById(target);
    if(!cell)return;
    const row=cell.closest('tr') || cell;
    document.querySelector('.task-highlight')?.classList.remove('task-highlight');
    row.classList.add('task-highlight');
    cell.focus({preventScroll:true});
    cell.scrollIntoView({block:'center'});
}
function creditDesk(){
    const id=selected, v=state.visitors.find(r=>r.id===id);
    const points=LibraryModel.score(state,id), ceiling=LibraryModel.limit(points);
    const rows=state.loans.filter(r=>r.visitorId===id);
    const reservations=(state.reservations||[]).filter(r=>r.visitorId===id&&r.active);
    const used=rows.filter(r=>!r.returned).length+reservations.length;
    const credits=(state.credits||[]).filter(r=>r.visitorId===id);
    const controls=button('登記借出','loanform',id)+button('預約取書','reserveform',id);
    const corrected=r=>credits.some(e=>e.loanId===r.id&&e.kind==='correct');
    const late=r=>credits.some(e=>e.loanId===r.id&&e.kind==='late');
    const unavailable=r=>r.renewals?'已續借一次':LibraryModel.day(new Date())>LibraryModel.due(r)?'已逾期':points===0?'待館員複核':(state.reservations||[]).some(x=>x.active&&x.visitorId!==id&&x.title.toLowerCase()===r.title.toLowerCase())?'已有其他人預約':'';
    return pageTop('借閱櫃台','','<button class="secondary" id="review-demo">載入複核案例</button>')+
        '<section class="card">'+visitorPicker()+'<form class="searchrow" id="credit-lookup"><input id="credit-id" aria-label="證件編號" value="'+esc(v?visitorNumber(id):id)+'" placeholder="來賓編號" required><button class="primary">查詢</button></form>'+
        (!v?'<p>查無來賓</p>':'<div class="profile">'+portrait(avatarStyle(v))+'<h2>'+esc(v.name)+'</h2>'+button('更換頭像','avatarform',id)+'</div><p>信用 '+points+' 分　已用 '+used+'／'+ceiling+' 本　剩餘 '+Math.max(0,ceiling-used)+' 本</p>'+
        (!points?'<p class="notice">待館員複核。可歸還或取消預約。</p>'+button('複核結案','restoreform',id):'')+
        (points>0&&used<ceiling?controls:'')+visitorTasks({rows,reservations,credits,points})+
        '<h3>借閱紀錄</h3>'+table(['書名','應還日','歸還日','操作'],rows.map((r,index)=>{
            const reason=unavailable(r);
            const actions=r.returned?'已歸還':(reason?esc(reason)+' ':button('續借','renew',id,r.id)+' ')+button('歸還','return',id,r.id);
            return ['<span id="loan-'+index+'" tabindex="-1">'+esc(r.title)+'</span>',esc(LibraryModel.due(r)),r.returned?esc(fmt(r.returned)):'尚未歸還',actions+(late(r)&&!corrected(r)?' '+button('更正歸還','correctform',id,r.id):'')];
        }))+
        '<h3>有效預約</h3>'+table(['書名','操作'],reservations.map((r,index)=>['<span id="reservation-'+index+'" tabindex="-1">'+esc(r.title)+'</span>',(points?button('取書','pickup',id,r.id)+' ':'')+button('取消預約','cancel',id,r.id)]))+
        '<h3 id="credit-history" tabindex="-1">積分與複核紀錄</h3>'+table(['時間','對應借閱','分數異動','原因'],[...credits].reverse().map(e=>[esc(fmt(e.at)),esc(state.loans.find(r=>r.id===e.loanId)?.title || '—'),(e.delta>0?'+':'')+e.delta,esc(e.reason)])))+'</section>';
}
function loans(){return creditDesk();}
function violations(){return pageTop('違規與權限','所有違規解除後，才可恢復入館。','<button class="primary" id="violate">登記違規</button>')+`<section class="card">${table(['來賓','違規原因','狀態','操作'],[...state.violations].reverse().map(r=>[esc(name(r.visitorId)),esc(r.reason),`<span class="pill ${r.resolved?'green':'red'}">${r.resolved?'已解除':'暫停入館'}</span>`,r.resolved?'已完成':button('確認解除','resolve',r.visitorId,r.id)]))}</section>`;}
function reports(){return pageTop('入離館紀錄','','<button class="secondary" id="export">匯出篩選後 CSV</button>')+`<section class="card"><div class="searchrow"><input type="date" id="datefilter" value="${esc(reportDate)}" aria-label="篩選入館日期"><button class="secondary" id="applydate">篩選日期</button><button class="secondary" id="cleardate">全部日期</button></div><div id="reporttable">${table(['來賓','狀態','進入時間','離開時間','操作'],visitRows(reportRows(),true))}</div></section><details class="card operations-history"><summary>操作紀錄</summary>${table(['時間','操作','證件編號'],[...state.audits].reverse().map(r=>[esc(fmt(r.at)),esc(({register:'建檔',enter:'簽到',exit:'簽退',borrow:'借閱',return:'歸還',violate:'登記違規',resolve:'解除違規',renew:'續借',reserve:'預約',pickup:'取書',cancel:'取消預約',correct:'更正歸還',restore:'複核結案',avatar:'更新頭像',reviewDemo:'載入案例'})[r.action]||r.action),esc(visitorNumber(r.detail))]))}</details>`;}
function project(){
    return pageTop('系統介紹','圖書館外賓入離館與借閱管理')+
    '<div class="grid"><section class="card"><h2>服務功能</h2>'+
    table(['功能','櫃台操作'],[
       ['入離館','查詢證件、辦理入館與簽退、驗證臨時通行證'],
       ['來賓檔案','新增及查詢來賓資料'],
       ['借閱櫃台','辦理借出、續借、歸還與預約取書'],
       ['借閱積分','查看額度、逾期扣分與積分異動'],
       ['館員複核','查核 0 分案件、更正歸還紀錄與結案'],
       ['入離館紀錄','查詢入離館紀錄並匯出報表']
    ])+
    '<div class="actions"><a class="secondary" href="report.html">系統文件</a><a class="secondary" href="Java_source.zip" download>下載本機操作版</a></div></section>'+
    '<section class="card"><h2>使用方式</h2><div class="listitem"><b>線上試用</b>可直接操作，資料儲存在目前瀏覽器。</div>'+
    '<div class="listitem"><b>本機操作</b>解壓後執行啟動檔。下載版需安裝 Java 17 或更新版本。</div>'+
    '<div class="listitem"><b>試用資料</b>請使用虛構資料。通行證及館藏操作為模擬。</div>'+
    (java?'':'<h3>展示資料</h3><button class="danger" id="reset">恢復範例資料</button>')+
    '</section></div>';
}
const guideSteps=[['先看館務總覽','辨認館內人數、人次、在館時長與閉館待辦。','overview'],['查詢並入館','選擇陳書宇並按「簽到」。簽到後按鈕會切換為「簽退」。','desk'],['首次來訪建檔','按新增來賓，選擇頭像、輸入虛構姓名建檔。','visitors'],['借閱與歸還','選擇林小閱，直接續借並確認新應還日。','loans'],['館員複核','在借閱櫃台載入複核案例，查看積分與應還日。','loans'],['離館與稽核','到服務台簽退，再展示統計、日期篩選及 CSV 匯出。','reports']];
function render(){document.querySelectorAll('[data-tab]').forEach(b=>{b.classList.toggle('selected',b.dataset.tab===tab);b.setAttribute('aria-current',b.dataset.tab===tab?'page':'false');});let html=({overview,desk,visitors,loans,violations,reports,project})[tab]();if(guide){const s=guideSteps[step];html=`<section class="guide"><b>展示引導 ${step+1} / 6：${s[0]}</b><p>${s[1]}</p><div class="actions"><button class="smallbtn" id="guidepage">開啟此步功能</button><button class="secondary" id="prevstep">上一步</button><button class="primary" id="nextstep">${step===5?'完成引導':'下一步'}</button><button class="secondary" id="endguide">關閉引導</button></div></section>`+html;}$('#main').innerHTML=html;bind();}
function go(t){tab=t;filter='';render();}
function openForm(kind){const options=state.visitors.map(v=>`<option value="${esc(v.id)}">${esc(v.name)} (${esc(visitorNumber(v.id))})</option>`).join('');const field=(key,label,placeholder)=>`<label class="field" for="f-${key}">${label}</label><input id="f-${key}" name="${key}" placeholder="${placeholder}" required maxlength="120">`;$('#dialogtitle').textContent=({register:'新增來賓',borrow:'借閱登記',violate:'違規登記'})[kind];$('#fields').innerHTML=kind==='register'?'<label class="field">來賓編號<input value="'+esc(newVisitorNumber())+'" readonly></label>'+field('name','姓名','請填虛構姓名')+'<label class="field">所屬單位或身分類別<input name="unit" list="visitor-units" placeholder="選擇或輸入" maxlength="120" required></label><datalist id="visitor-units"><option>社區讀者</option><option>校外學生</option><option>校外教師</option><option>訪問學者</option><option>校友</option><option>其他</option></datalist>'+
avatarPicker(1):`<label class="field" for="f-id">選擇來賓</label><select id="f-id" name="id">${options}</select>`+(kind==='borrow'?field('title','書名','物件導向程式設計'):field('reason','違規原因','請描述具體事件'));$('#editform').onsubmit=async e=>{e.preventDefault();const p=Object.fromEntries(new FormData(e.target));p.action=kind;const b=e.target.querySelector('[type=submit]');b.disabled=true;if(await act(p)){$('#editor').close();if(kind==='register')go('desk');}b.disabled=false;};$('#editor').showModal();}
let reportDate='';function reportRows(){return [...state.visits].reverse().filter(r=>!reportDate||LibraryModel.day(r.entered)===reportDate);}
function csv(){const rows=[['來賓','來賓編號','通行證','進入時間','離開時間'],...reportRows().map(r=>[name(r.visitorId),visitorNumber(r.visitorId),r.token,fmt(r.entered),r.exited?fmt(r.exited):'尚未離館'])];const safe=v=>{let s=String(v);if(/^[=+@\-\t\r]/.test(s))s="'"+s;return '"'+s.replace(/"/g,'""')+'"';};const u=URL.createObjectURL(new Blob(['\ufeff'+rows.map(r=>r.map(safe).join(',')).join('\r\n')],{type:'text/csv;charset=utf-8'}));const a=document.createElement('a');a.href=u;a.download='與書有約_入離館紀錄.csv';a.click();setTimeout(()=>URL.revokeObjectURL(u),2000);}
function openCreditForm(action,id,record){
    const kind={loanform:'borrow',reserveform:'reserve',correctform:'correct',restoreform:'restore'}[action];
    $('#dialogtitle').textContent={borrow:'登記借出',reserve:'預約取書',correct:'更正歸還',restore:'複核結案'}[kind];
    $('#fields').innerHTML=kind==='borrow'||kind==='reserve'
      ? '<label class="field">書名或館藏條碼<input name="title" required maxlength="120"></label>'
      : (kind==='correct'?'<label class="field">實際歸還日<input type="date" name="date" required></label>':'<p>結案後恢復為 60 分。</p>')+'<label class="field">處理理由<input name="reason" required maxlength="120"></label>';
    $('#editform').onsubmit=async e=>{
        e.preventDefault();
        const submit=e.target.querySelector('[type=submit]');
        submit.disabled=true;
        if(await act({...Object.fromEntries(new FormData(e.target)),action:kind,id,record})) $('#editor').close();
        submit.disabled=false;
    };
    $('#editor').showModal();
}
function bind(){
if($('#closing-preview')){const select=$('#closing-preview');select.value=closingPreview;select.onchange=()=>{closingPreview=select.value;updateOverviewClock();};}
updateOverviewClock();
document.querySelectorAll('[data-task-target]').forEach(control=>{control.onclick=()=>focusTask(control.dataset.taskTarget);});
if($('#quick-visitor'))$('#quick-visitor').onchange=e=>{if(e.target.value){selected=e.target.value;render();}};
if($('#quick-register'))$('#quick-register').onclick=()=>openForm('register');
if($('#credit-lookup'))$('#credit-lookup').onsubmit=e=>{e.preventDefault();selected=resolveVisitor($('#credit-id').value);render();};
if($('#review-demo'))$('#review-demo').onclick=async()=>{
    const id='DEMO090', key='DEMO-REVIEW-LOAN';
    if(java){if(await act({action:'reviewDemo',id})){selected=id;render();}return;}
    if(state.visitors.some(v=>v.id===id)){
        selected=id;render();return;
    }
    const now=new Date().toISOString(), date=LibraryModel.day(now);
    const copy=JSON.parse(JSON.stringify(state));
    copy.visitors.push({id,name:'複核示範來賓',unit:'示範',purpose:'閱覽',blocked:false});
    copy.loans.push({id:key,visitorId:id,title:'圖書館導讀',borrowed:LibraryModel.plus(date,-15)+'T09:00:00',due:LibraryModel.plus(date,-1),returned:null,renewals:0});
    (copy.credits ||= []).push({visitorId:id,loanId:'',delta:-95,kind:'demo',reason:'示範起始分數 5 分',at:now});
    LibraryModel.sweep(copy);
    try {localStorage.setItem('libraryflow-v1',JSON.stringify(copy));state=copy;selected=id;render();}
    catch(e){toast('無法儲存示範資料',true);}
};
document.querySelectorAll('[data-nav]').forEach(b=>b.onclick=()=>go(b.dataset.nav));document.querySelectorAll('[data-action]').forEach(b=>b.onclick=async()=>{if(b.dataset.action==='avatarform'){openAvatar(b.dataset.id);return;}
if(['loanform','reserveform','correctform','restoreform'].includes(b.dataset.action)){
    openCreditForm(b.dataset.action,b.dataset.id,b.dataset.record);
    return;
}
if(b.dataset.action==='select'){selected=b.dataset.id;go('desk');return;}b.disabled=true;await act({action:b.dataset.action,id:b.dataset.id,record:b.dataset.record});b.disabled=false;});for(const k of ['register','borrow','violate'])if($('#'+k))$('#'+k).onclick=()=>openForm(k);
if($('#lookup'))$('#lookup').onsubmit=e=>{e.preventDefault();selected=resolveVisitor($('#lookupid').value);render();};if($('#searchform'))$('#searchform').onsubmit=e=>{e.preventDefault();filter=$('#search').value;render();};
if($('#passform'))$('#passform').onsubmit=e=>{e.preventDefault();const r=state.visits.find(r=>r.token===$('#pass').value.trim().toUpperCase()),v=r&&state.visitors.find(v=>v.id===r.visitorId);$('#passresult').innerHTML=r&&!r.exited&&!v.blocked?`<div class="notice" style="background:#e7f6ef;color:#21805c">憑證有效：${esc(name(r.visitorId))}，可通行模擬閱覽區。</div>`:'<div class="notice">拒絕通行：憑證不存在、已簽退或來賓已停權。</div>';};
if($('#guide'))$('#guide').onclick=()=>{guide=true;step=0;render();};if($('#guidepage'))$('#guidepage').onclick=()=>go(guideSteps[step][2]);if($('#prevstep'))$('#prevstep').onclick=()=>{step=Math.max(0,step-1);render();};if($('#nextstep'))$('#nextstep').onclick=()=>{if(step===5)guide=false;else step++;render();};if($('#endguide'))$('#endguide').onclick=()=>{guide=false;render();};
if($('#export'))$('#export').onclick=csv;if($('#applydate')){$('#applydate').onclick=()=>{reportDate=$('#datefilter').value;$('#reporttable').innerHTML=table(['來賓','狀態','進入時間','離開時間','操作'],visitRows(reportRows(),true));bindTable();};$('#cleardate').onclick=()=>{reportDate='';$('#datefilter').value='';$('#reporttable').innerHTML=table(['來賓','狀態','進入時間','離開時間','操作'],visitRows(reportRows(),true));bindTable();};}
if($('#reset'))$('#reset').onclick=()=>{if(confirm('確定刪除此瀏覽器的展示資料並還原範例？')){const s=LibraryModel.seed();try{localStorage.setItem('libraryflow-v1',JSON.stringify(s));state=s;render();toast('已恢復虛構範例');}catch(e){toast('瀏覽器無法儲存資料',true);}}};}
function bindTable(){document.querySelectorAll('#reporttable [data-action]').forEach(b=>b.onclick=()=>act({action:b.dataset.action,id:b.dataset.id}));}
async function init(){try{const controller=new AbortController();const timer=setTimeout(()=>controller.abort(),2000);try{const r=await fetch('/api/state',{signal:controller.signal});if(r.ok&&r.headers.get('content-type')?.includes('application/json')){state=await r.json();java=true;}}finally{clearTimeout(timer);}}catch{}if(!java){try{const saved=localStorage.getItem('libraryflow-v1');state=saved?JSON.parse(saved):LibraryModel.seed();if(!Array.isArray(state.visitors)||!Array.isArray(state.visits))throw Error('invalid');}catch{state=LibraryModel.seed();toast('無法讀取儲存資料，已載入初始虛構範例',true);}}if(!java){LibraryModel.sweep(state);try{localStorage.setItem('libraryflow-v1',JSON.stringify(state));}catch{}}$('#mode').textContent=java?'本機操作':'線上試用';document.querySelectorAll('[data-tab]').forEach(b=>b.onclick=()=>go(b.dataset.tab));$('#close').onclick=()=>$('#editor').close();render();setInterval(()=>{$('#clock').textContent=new Date().toLocaleString('zh-TW',{hour12:false});updateOverviewClock();},1000);}
init();
