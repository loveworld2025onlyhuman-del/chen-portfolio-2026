/* 線上展示專用規則鏡像。正式作業請執行 Java；兩者不共用資料。 */
(function(global){
function seed(){const n=Date.now();return {visitors:[{id:'DEMO001',name:'林小閱',unit:'校外研究者',purpose:'學術研究',blocked:false},{id:'DEMO002',name:'陳書宇',unit:'社區讀者',purpose:'閱覽',blocked:false},{id:'DEMO003',name:'王知行',unit:'訪問學者',purpose:'查找資料',blocked:true}],visits:[{token:'PASS-101',visitorId:'DEMO001',entered:new Date(n-10800000).toISOString(),exited:null}],loans:[{id:'BOOK-102',visitorId:'DEMO001',title:'Java 物件導向入門',borrowed:new Date(n-172800000).toISOString(),returned:null}],violations:[{id:'RULE-103',visitorId:'DEMO003',reason:'未遵守閱覽區安靜規範',resolved:false}],audits:[],sequence:103};}
function command(state,p){const s=JSON.parse(JSON.stringify(state)),id=(p.id||'').trim().toUpperCase(),v=s.visitors.find(v=>v.id===id),now=new Date().toISOString();const req=k=>{const x=(p[k]||'').trim();if(!x||x.length>120)throw Error('欄位未填或超過120字：'+k);return x;};let msg;
if(p.action==='register'){if(!/^(DEMO\d{3,8}|[A-Z][12]\d{8})$/.test(id))throw Error('請使用 DEMO 加3至8位數字，或證件格式；展示請勿輸入真實個資');if(v)throw Error('證件已建檔，請直接查詢入館');s.visitors.push({id,name:req('name'),unit:req('unit'),purpose:req('purpose'),blocked:false});msg='來賓建檔完成';}
else{if(!v)throw Error('查無來賓，請先建檔');switch(p.action){
case 'enter':if(s.visits.some(r=>r.visitorId===id&&!r.exited))throw Error('此來賓已在館內，不能重複入館');if(v.blocked)throw Error('此來賓有未解除違規，暫停入館');if(s.visits.filter(r=>!r.exited).length>=6)throw Error('閱覽區已達容量，請稍候再試');{const token='PASS-'+(++s.sequence);s.visits.push({token,visitorId:id,entered:now,exited:null});msg='入館成功，臨時通行證 '+token;}break;
case 'exit':{const r=s.visits.find(r=>r.visitorId===id&&!r.exited);if(!r)throw Error('此來賓目前不在館內');r.exited=now;msg='離館完成，臨時通行證已失效';}break;
case 'borrow':s.loans.push({id:'BOOK-'+(++s.sequence),visitorId:id,title:req('title'),borrowed:now,returned:null});msg='借閱登記完成（模擬借閱資格）';break;
case 'return':{const r=s.loans.find(r=>r.id===p.record&&r.visitorId===id&&!r.returned);if(!r)throw Error('查無未歸還借閱紀錄');r.returned=now;msg='歸還完成';}break;
case 'violate':s.violations.push({id:'RULE-'+(++s.sequence),visitorId:id,reason:req('reason'),resolved:false});v.blocked=true;msg='違規已登記，暫停再次入館';break;
case 'resolve':{const r=s.violations.find(r=>r.id===p.record&&r.visitorId===id&&!r.resolved);if(!r)throw Error('查無待處理違規紀錄');r.resolved=true;v.blocked=s.violations.some(r=>r.visitorId===id&&!r.resolved);msg='違規已解除';}break;
default:throw Error('未知操作');}}
s.audits.push({at:now,action:p.action,detail:id});return {state:s,message:msg};}
global.LibraryModel={seed,command};
})(typeof window==='undefined'?globalThis:window);
