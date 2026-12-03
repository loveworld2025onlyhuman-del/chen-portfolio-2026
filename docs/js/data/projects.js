'use strict';
const PROJECTS = {
  gallery: {
    title: '專案沉浸展間',
    summary: '從一張作品卡片，走進設計背後的問題、角色與決策。這個展間本身，就是本次課程的案例。',
    problem: '作品集若只有靜態截圖，訪客很難理解實際解決的問題，也不容易確認哪些部分可以操作。',
    role: '依期中提案規劃作品分類、卡片資訊與案例閱讀順序，整合原生 dialog 與篩選行為；AI 協助程式實作與除錯。',
    decisions: ['用分類按鈕協助聚焦，並以 aria-pressed 表達選取狀態。', '每個案例採「問題、角色、設計決策、實作與限制」的固定結構。', '關閉視窗後回到原本卡片，保留瀏覽脈絡。'],
    limits: '使用原生 <dialog> 提供模態視窗、鍵盤 Esc 與焦點範圍；篩選只切換本頁三個案例，不連接資料庫。所有案例均屬本次課程，未宣稱外部客戶成果。',
    sample: '<div class="sample-tabs"><span>全部作品</span><span>互動設計</span><span>介面設計</span></div><div class="sample-flow"><span>篩選作品</span><i></i><span>開啟案例</span><i></i><span>深入了解</span></div><p>此為閱讀動線示意；分類與案例視窗已可在作品區實際操作。</p>',
    target: '#works', action: '回到作品展間',
  },
  motion: {
    title: '原生動效實驗室',
    summary: '讓動效不只是裝飾。透過可調整的節奏、時間與進度，理解每次互動的視覺回饋。',
    problem: 'easing 與 duration 等參數對初學者較抽象；只看文字，難以感受節奏造成的差異。',
    role: '規劃可播放、重播與重設的動效示範，整合進度控制與全站主題切換；AI 協助程式實作與除錯。',
    decisions: ['保留相同距離，讓使用者專注比較移動節奏。', '以文字與進度同時呈現播放狀態，不只依賴顏色。', '由使用者啟動動畫；偏好減少動態時直接呈現完成結果。'],
    limits: '動效以 requestAnimationFrame 與 transform 實作，不使用大型套件。主題偏好儲存在目前瀏覽器；裝置或瀏覽器不同時不會同步。減少動態模式下不演示位移。',
    sample: '<div class="sample-motion"><span>CH.</span><i></i><b>100%</b></div><p>固定距離，調整節奏。可在互動實驗室比較四種 easing 與不同播放時間。</p>',
    target: '#lab', action: '前往互動實驗室',
  },
  responsive: {
    title: '跨螢幕，保持清晰',
    summary: '延續同一套資訊架構，讓電腦版與手機版都有清楚的閱讀順序和可操作的介面。',
    problem: '把桌面畫面直接縮小到手機，容易產生文字太小、按鈕難點、閱讀順序不連貫的問題。',
    role: '依 1440px 與 390px 的雙端規劃整合流體字階、版面斷點與手機導覽；AI 協助 CSS 實作與除錯。',
    decisions: ['桌面作品採兩欄，主要案例跨兩欄；手機轉為單欄閱讀。', '手機導覽可展開與收合，選取區段後回到頁面內容。', '以設計 token 統一色彩、間距與狀態，文字大小隨螢幕調整。'],
    limits: '採 CSS Grid、Flex 與 clamp()。768px 以下使用手機布局；dialog 內容可捲動。網站納入對比、鍵盤與減少動態的設計考量，未宣稱已取得無障礙認證。',
    sample: '<div class="sample-responsive"><div><i></i><i></i><i></i></div><div><i></i><i></i></div></div><p>可縮放瀏覽器，或直接以手機開啟網站，觀察排列、導覽與文字尺寸的變化。</p>',
    target: '#home', action: '回到首頁體驗',
  },
};
