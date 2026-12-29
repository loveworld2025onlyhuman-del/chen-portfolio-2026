# 陳晢豪｜互動式個人作品集

多媒體網頁設計期末實作，以期中提案為基礎，提供三件代表作品、案例閱讀、原生動效、動態製作歷程、履歷與聯絡入口。

- [公開網站](https://loveworld2025onlyhuman-del.github.io/chen-portfolio-2026/)
- [期末專案說明書 PDF](docs/submission/project-report.pdf)
- [系統拓樸圖 SVG](documentation/topology.svg)

## 1. 作業規格與展示順序

依最新作業照片：現場 Live Demo 共 5 分鐘，4 分鐘說明、1 分鐘問答；直接操作公開網址，展示響應式互動與原生動態。另需技術架構與合規答辯，以及可上傳的專案說明書。上傳資料包含部署流程、完整 README、系統拓樸圖、部署指令與常見排錯 FAQ。照片標示截止時間為 2027/01/03 23:59。

建議 Demo：首頁與主要聯絡入口 → 作品篩選／案例 → 動效播放／進度 → 製作歷程 → 手機版 → 履歷。問答時間保留給教師，不安排額外操作。實際講述時間仍須本人計時排練。

## 2. 作品、角色與範圍

| 代表作品 | 技術與內容 | 範圍 |
| --- | --- | --- |
| [風嶼 WIND ISLAND](https://loveworld2025onlyhuman-del.github.io/Typhoon-updates/) | SVG、JavaScript、時間軸與地形情境 | 教學模擬，數值不是即時氣象預報；原作自評不是教師成績 |
| [與書有約｜圖書館外賓管理](https://loveworld2025onlyhuman-del.github.io/chen-portfolio-2026/projects/equipment/) | Java 物件導向課程專題，外賓建檔、入離館、借閱與違規管理 | 線上展示使用虛構資料及瀏覽器儲存，另提供 Java 原始碼 |
| [Ours Chat](https://loveworld2025onlyhuman-del.github.io/chen-portfolio-2026/projects/ours-chat/) | Python、Flask-SocketIO | 小組作品：陳晢豪後端連線與資料轉發 50%；邱冠傑前端 50%；外部 Demo 後端獨立維護 |

三個網站模組（展間、動效、響應式案例）與三件代表作品分開呈現。作品分類不隱藏網站模組。Ours Chat 的 AI 聊天機器人屬未來擴充，不列為已完成功能。

## 3. 技術架構與系統拓樸

主站是 HTML、CSS、原生 JavaScript 靜態網站，不需 npm 建置，也沒有主站資料庫或寄信 API。

```mermaid
flowchart TD
  A[維護者修改 README 與 docs] --> B[GitHub main 分支]
  B --> C[GitHub Pages 建置與發布 /docs]
  C --> D[訪客瀏覽器 HTTPS]
  D --> E[HTML CSS JS 圖片 履歷 PDF]
  E --> F[分類 dialog 動效 歷程 輪播]
  F --> G[localStorage 主題偏好]
  E --> H[外部風嶼作品]
  E --> I[圖書館展示與 Java 下載]
  E --> J[Ours Chat 原作與外部後端]
  E --> K[mailto 裝置郵件程式]
```

![系統拓樸圖](documentation/topology.svg)

主站取得靜態檔案後，互動在瀏覽器內執行。外部聊天室是否能多人收發，取決於它自己的後端服務；GitHub Pages 不執行 Python 或 Java Server。

## 4. 原始碼與模組責任

| 路徑 | 責任 |
| --- | --- |
| `docs/index.html` | 語意結構、內容、metadata 與腳本載入順序 |
| `docs/styles.css` | 黑藍視覺、OKLCH 色彩、Grid/Flex、clamp 字階與斷點 |
| `docs/app.js` | 各功能模組初始化 |
| `docs/js/data/` | 作品與聯絡資料 |
| `docs/js/modules/projects.js` | 作品分類、案例內容與連結 |
| `dialogs.js`、`navigation.js` | 原生 dialog、Esc、焦點回復與手機導覽 |
| `motion.js`、`code-preview.js` | requestAnimationFrame、節奏曲線、重設及技術說明 |
| `showcase.js` | 輪播、自動播放暫停與進度圓環 |
| `theme.js`、`timeline.js`、`contact.js` | 主題偏好、歷程進度、郵件連結與複製 |
| `docs/assets/` | 預覽圖片、圖示與履歷 PDF |
| `docs/projects/` | 既有作品副本或介紹／展示頁 |

## 5. 本機啟動與檢查指令

先安裝 Git 與 Python 3，以下命令在終端機執行；不需 pip 或 npm 安裝主站套件。

```sh
git clone https://github.com/loveworld2025onlyhuman-del/chen-portfolio-2026.git
cd chen-portfolio-2026
python -m http.server 8080 --bind 127.0.0.1 --directory docs
```

開啟 http://127.0.0.1:8080/ 。Windows 若只有 Python Launcher，可將 `python` 改為 `py -3`；macOS/Linux 可用 `python3`。Ctrl+C 停止預覽。埠號衝突時改為 8081。

有 Node.js 時，可額外檢查語法：

```sh
node --check docs/app.js
node --check docs/js/modules/motion.js
node --check docs/js/modules/projects.js
node --check docs/js/modules/showcase.js
```

## 6. GitHub Pages 部署流程與指令

目前來源為 `main` 分支的 `/docs`。首次設定：儲存庫 Settings → Pages → Build and deployment → Deploy from a branch → main → /docs → Save。維持公開網站，成績公布前保持可用。

修改完成並在本機檢查後，在自己的 clone 中執行：

```sh
git status
git add README.md documentation docs
git diff --cached --stat
git commit -m "Update final portfolio documentation"
git push origin main
```

只在確認暫存區是要發布的檔案後提交；個人講稿不放入公開目錄。到 Actions 檢查 Pages 建置與部署成功，再開公開網址確認內容。不要只以 push 成功判斷網站已部署。若 main 有遠端更新，先整合最新變更、解決衝突並重新檢查，勿 force push。

## 7. 常見排錯 FAQ

| 問題 | 檢查及處理 |
| --- | --- |
| 網站 404 | 確認網址含 `/chen-portfolio-2026/`；main:/docs 已設定且 docs/index.html 存在；檢查 Pages 部署結果 |
| CSS 或圖片消失 | 檢查大小寫與相對路徑；專案網址有子目錄，不把資源路徑寫死成根目錄 `/assets/...` |
| 更新後還是舊畫面 | 先等部署成功；Ctrl+F5 或加版本查詢參數；確認你看的分支和 Pages 發布來源一致 |
| Python 指令找不到 | 確認已安裝 Python 3；試用 py -3 或 python3；仍可先直接開 docs/index.html 作備援 |
| 8080 已被使用 | 改用 8081，網址也一併改成 http://127.0.0.1:8081/ |
| 動畫沒有位移 | 檢查系統「減少動態」偏好；網站在該模式下直接呈現結果；一般模式需按播放 |
| 案例或篩選無回應 | 重新整理並等載入完成；查看 Console；確認 data 腳本先於模組、app.js 最後載入 |
| PDF 沒有內嵌預覽 | 使用下載／新分頁開啟；某些手機瀏覽器不支援 iframe PDF 預覽 |
| 寄信按鈕沒反應 | 裝置須有預設郵件程式；可改按複製信箱或手動選取，不代表主站寄信服務故障 |
| Ours Chat 連不上 | 主站只提供原作入口；外部服務可能休眠或不可用。可展示作品介紹與分工，不把靜態 Pages 誤當 Python 後端 |
| Java 無法在瀏覽器執行 | 線上展示與 Java 程式是不同執行環境；下載 Java 原始碼後依該作品說明在本機建置 |
| 手機內容太擠 | 用 390px 與真實手機重查，確保沒有水平捲動；檢查最新 CSS 及 viewport metadata |

## 8. 測試、合規與限制

檢查重點為分類與案例、Esc 與焦點回復、四種 easing、進度同步、主題、輪播、手機導覽、PDF 與公開連結。過去已做桌面與手機操作檢查；當次檢查證據與範圍見專案說明書，歷史結果不保證所有裝置。

採原生語意標籤、可見焦點、ARIA 狀態、跳至內容與 prefers-reduced-motion。這些是已採取的設計措施，未宣稱取得 WCAG/EAA 認證或完整稽核通過。真人同儕計時目標未當作已完成成績。

AI 協助程式實作、除錯與文件整理；作者負責內容整理、需求、版面取捨與驗證。參考同學 MakerLog 的內容順序概念，未複製其作品內容。既有作品保留分工與限制，未宣稱全部獨立完成。主站不收集訪客表單；主題偏好保存在目前瀏覽器。公開連結的個人資料由作者先前授權公開。圖書館展示採虛構資料；課程展示勿輸入真實證件資料。

## 9. 交付與維護

上傳：專案說明書 PDF 與 README／拓樸圖／部署文件。現場：直接操作公開網站。講稿與問答卡另存個人練習資料，不放在作品集下載區。老師照片說明成績出來後可以下線，本次保持網站上線，不排定自動下架。
