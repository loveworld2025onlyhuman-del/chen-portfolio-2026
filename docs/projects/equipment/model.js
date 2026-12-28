/* 線上展示專用規則鏡像。正式作業請執行 Java；兩者不共用資料。 */
(function(global){
const day = value => {
    const d = new Date(value);
    return [d.getFullYear(), String(d.getMonth()+1).padStart(2,'0'), String(d.getDate()).padStart(2,'0')].join('-');
};
function plus(date, days) {
    const d = new Date(date + 'T12:00:00');
    d.setDate(d.getDate()+days);
    return day(d);
}
const due = row => row.due || plus(day(row.borrowed),14);
const limit = score => score>=85?5:score>=75?3:score>0?1:0;
function score(s,id) {
    return (s.credits||[]).filter(e=>e.visitorId===id)
        .reduce((n,e)=>Math.max(0,Math.min(100,n+e.delta)),100);
}
function sweep(s, now=new Date().toISOString()) {
    s.credits ||= [];
    s.reservations ||= [];
    for (const r of s.loans) {
        if (!r.returned && day(now)>due(r) && !s.credits.some(e=>e.loanId===r.id&&e.kind==='late')) {
            s.credits.push({visitorId:r.visitorId,loanId:r.id,delta:-Math.min(5,score(s,r.visitorId)),kind:'late',reason:'借閱逾期',at:now});
        }
    }
    return s;
}
const sampleNumbers = {DEMO001:'20261228001',DEMO002:'20261228002',DEMO003:'20261228003',DEMO090:'20261228004'};
function nextVisitorNumber(state, date=new Date()) {
    const prefix=day(date).replaceAll('-','');
    const ids=[...Object.values(sampleNumbers), ...state.visitors.map(v=>v.id)];
    const last=ids.reduce((max,id)=>/^\d{11}$/.test(id)&&id.startsWith(prefix)?Math.max(max,Number(id.slice(8))):max,0);
    if(last>=999)throw Error('今日來賓編號已用完');
    return prefix+String(last+1).padStart(3,'0');
}
function seed(){const n=Date.now();return {visitors:[{id:'DEMO001',name:'林小閱',unit:'校外研究者',purpose:'學術研究',blocked:false},{id:'DEMO002',name:'陳書宇',unit:'社區讀者',purpose:'閱覽',blocked:false},{id:'DEMO003',name:'王知行',unit:'訪問學者',purpose:'查找資料',blocked:true}],visits:[{token:'PASS-101',visitorId:'DEMO001',entered:new Date(n-10800000).toISOString(),exited:null}],loans:[{id:'BOOK-102',visitorId:'DEMO001',title:'Java 物件導向入門',borrowed:new Date(n-172800000).toISOString(),returned:null}],violations:[{id:'RULE-103',visitorId:'DEMO003',reason:'未遵守閱覽區安靜規範',resolved:false}],audits:[],sequence:103};}
function command(state,p){const s=JSON.parse(JSON.stringify(state)),id=p.action==='register'&&!p.id?nextVisitorNumber(s):(p.id||'').trim().toUpperCase(),v=s.visitors.find(v=>v.id===id),now=new Date().toISOString();const req=k=>{const x=(p[k]||'').trim();if(!x||x.length>120)throw Error('欄位未填或超過120字：'+k);return x;};let msg; sweep(s,now); const avatar=()=>{const n=Number(p.avatar??1);if(!Number.isInteger(n)||n<1||n>20)throw Error("請選擇頭像");return n;};
if(p.action==='register'){if(!/^(DEMO\d{3,8}|\d{11}|[A-Z][12]\d{8})$/.test(id))throw Error('請使用系統產生的來賓編號');if(v)throw Error('證件已建檔，請直接查詢入館');s.visitors.push({id,name:req('name'),unit:req('unit'),purpose:'',blocked:false,avatar:avatar()});msg='來賓建檔完成，編號 '+id;}
else{if(!v)throw Error('查無來賓，請先建檔');switch(p.action){
case 'avatar':v.avatar=avatar();msg='已更新頭像';break;
case 'enter':if(s.visits.some(r=>r.visitorId===id&&!r.exited))throw Error('此來賓已在館內，不能重複入館');if(v.blocked)throw Error('此來賓有未解除違規，暫停入館');if(s.visits.filter(r=>!r.exited).length>=6)throw Error('閱覽區已達容量，請稍候再試');{const token='PASS-'+(++s.sequence);s.visits.push({token,visitorId:id,entered:now,exited:null});msg='入館成功，臨時通行證 '+token;}break;
case 'exit':{const r=s.visits.find(r=>r.visitorId===id&&!r.exited);if(!r)throw Error('此來賓目前不在館內');r.exited=now;msg='離館完成，臨時通行證已失效';}break;
case 'borrow':
case 'reserve': {
    const points=score(s,id);
    const used=s.loans.filter(r=>r.visitorId===id&&!r.returned).length+s.reservations.filter(r=>r.visitorId===id&&r.active).length;
    if(!points) throw Error('信用 0 分，待館員複核');
    if(used>=limit(points)) throw Error('已用 '+used+' 本，上限 '+limit(points)+' 本');
    const title=req('title');
    if(p.action==='reserve') {
        s.reservations.push({id:'RES-'+(++s.sequence),visitorId:id,title,active:true});
        msg='預約完成';
    } else {
        s.loans.push({id:'BOOK-'+(++s.sequence),visitorId:id,title,borrowed:now,returned:null,due:plus(day(now),14),renewals:0});
        msg='借出完成';
    }
    break;
}
case 'cancel':
case 'pickup': {
    const r=s.reservations.find(r=>r.id===p.record&&r.visitorId===id&&r.active);
    if(!r) throw Error('查無有效預約');
    if(p.action==='pickup') {
        if(!score(s,id)) throw Error('信用 0 分，待館員複核');
        s.loans.push({id:'BOOK-'+(++s.sequence),visitorId:id,title:r.title,borrowed:now,returned:null,due:plus(day(now),14),renewals:0});
    }
    r.active=false;
    msg=p.action==='pickup'?'取書完成':'已取消預約';
    break;
}
case 'return':
case 'renew':
case 'correct': {
    const r=s.loans.find(r=>r.id===p.record&&r.visitorId===id);
    if(!r) throw Error('查無未歸還借閱紀錄');
    const add=(delta,kind,reason)=>s.credits.push({visitorId:id,loanId:r.id,delta,kind,reason,at:now});
    if(p.action==='renew') {
        if(r.returned||day(now)>due(r)||r.renewals||!score(s,id))throw Error('此筆借閱不可續借');
        if(s.reservations.some(x=>x.active&&x.visitorId!==id&&x.title.toLowerCase()===r.title.toLowerCase()))throw Error('此書已有其他人預約');
        r.due=plus(due(r),14);
        r.renewals=1;
        msg='續借完成，應還日 '+r.due;
    } else if(p.action==='correct') {
        const late=s.credits.find(e=>e.loanId===r.id&&e.kind==='late');
        if(!late||s.credits.some(e=>e.loanId===r.id&&e.kind==='correct'))throw Error('查無可更正扣分');
        const date=req('date');
        if(!/^\d{4}-\d{2}-\d{2}$/.test(date)||day(date+'T12:00:00')!==date||date>due(r)||date<day(r.borrowed)||date>day(now))throw Error('實際歸還日須介於借出與應還日期');
        r.returned=date+'T00:00:00';
        add(-late.delta,'correct',req('reason'));
        msg='已補登歸還並更正扣分';
    } else {
        if(r.returned) throw Error('查無未歸還借閱紀錄');
        r.returned=now;
        if(score(s,id)>0 && day(now)<=due(r)) add(Math.min(2,100-score(s,id)),'ontime','準時歸還');
        msg='歸還完成';
    }
    break;
}
case 'restore':
    if(score(s,id)!==0)throw Error('此來賓目前無 0 分複核案件');
    if(s.loans.some(r=>r.visitorId===id&&!r.returned&&day(now)>due(r)))throw Error('請先處理未還的逾期書籍');
    s.credits.push({visitorId:id,loanId:'',delta:60,kind:'restore',reason:req('reason'),at:now});
    msg='複核完成，已恢復 60 分';
    break;
case 'violate':s.violations.push({id:'RULE-'+(++s.sequence),visitorId:id,reason:req('reason'),resolved:false});v.blocked=true;msg='違規已登記，暫停再次入館';break;
case 'resolve':{const r=s.violations.find(r=>r.id===p.record&&r.visitorId===id&&!r.resolved);if(!r)throw Error('查無待處理違規紀錄');r.resolved=true;v.blocked=s.violations.some(r=>r.visitorId===id&&!r.resolved);msg='違規已解除';}break;
default:throw Error('未知操作');}}
s.audits.push({at:now,action:p.action,detail:id});return {state:s,message:msg};}
global.LibraryModel={seed,command,sweep,score,limit,due,day,plus,nextVisitorNumber,sampleNumbers};
})(typeof window==='undefined'?globalThis:window);
