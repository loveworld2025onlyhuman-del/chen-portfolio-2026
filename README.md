# 陳晢豪｜互動式個人作品集

## 黑藍閱讀順序整理

預設使用黑底、藍色重點、白字。閱讀順序為代表作品、網站互動模組與實驗室、製作歷程、履歷及聯絡。作品篩選只控制兩件代表作品，三個網站模組獨立呈現。保留原提案的案例詳情、動態歷程、原生動效與履歷下載，以及教師要求的主要聯絡入口。參考 MakerLog 的內容分層原則，版面、文字、素材與案例均依本專案設計，未複製同學的作品內容。

2026 多媒體網頁設計期末實作，以期中提案為基礎完成的個人作品集。

**網站：** https://loveworld2025onlyhuman-del.github.io/chen-portfolio-2026/

## 作品內容

- 作品展間：兩件既有課程作品，加上三個作品集網站模組；分類篩選、原生 dialog 與焦點回復。
- [風嶼颱風互動作品](https://loveworld2025onlyhuman-del.github.io/Typhoon-updates/)：以正式新版為入口，包含典型路徑、測站、垂直剖面與風雨威脅度。
- [Java 校園設備借還系統](https://loveworld2025onlyhuman-del.github.io/chen-portfolio-2026/projects/equipment/)：實際畫面、原報告、原始碼與完整 Windows 作品下載。
- 原生動效實驗室：四種 easing、播放時間、重播與重設、參數同步程式碼。
- 動態製作時間軸：四階段歷程、捲動進場及閱讀進度。
- 課程履歷：保留原有一頁 PDF 預覽與下載，版本 2026.12.03。
- 聯絡入口：首頁與導覽以「與我聯繫」作為主要行動呼籲。
- 響應式設計、明暗主題、進度滑桿與減少動態偏好。

依教師建議，資料與功能拆成獨立檔案，以利維護。

## 本機開啟

直接開啟 `docs/index.html`，或使用靜態伺服器：

```sh
python -m http.server 8080 --directory docs
```

瀏覽 [本機網站](http://localhost:8080)。網站不需安裝 npm 套件。

## 原始碼

- `docs/index.html`：網站文字、語意結構與 metadata。
- `docs/styles.css`：OKLCH 色彩、版面、狀態、主題及減少動態樣式。
- `docs/app.js`：模組初始化。
- `docs/js/data/profile.js`：聯絡資料。
- `docs/js/data/projects.js`：案例資料。
- `docs/js/modules/`：導覽、作品、視窗、動效、主題、聯絡、時間軸與程式碼展示。
- `docs/assets/`：履歷 PDF、預覽圖片與圖示。
- `make_resume.py`：重新產生 PDF，需 reportlab 及 Windows 微軟正黑體。

## 驗證與範圍

已檢查 1440px、1024px、390px 版面及主要互動，JavaScript 語法檢查通過。減少動態、重設、ARIA 進度與範例程式碼同步另以隔離測試確認。尚未完成真人同儕計時測試或完整無障礙稽核。

兩件既有課程作品與三個作品集網站模組分別標示；時間軸仍為作品集的製作流程。製作使用 AI 協助程式實作、除錯及文件整理。寄信按鈕呼叫裝置郵件程式，網站本身沒有寄信後端。

## GitHub Pages

本儲存庫以 `main` 分支的 `/docs` 目錄發布。

## 2026.12.04 新增作品

本次僅更新期末作品集的展示內容。颱風原作檔案以副本原樣納入，Java 程式與原報告不修改；已繳交期中 PDF 維持原檔。Java 完整 Windows 包透過 GitHub Release 提供。

### 颱風展示版本修正

桌面作業包的 index.html 為 18,027 bytes；使用者指定的 Typhoon-updates 正式版為 50,385 bytes。作品入口與預覽圖已改用正式版，`docs/projects/typhoon/` 同步保留 GitHub 版本 b115bb4d75195566a51757fb3bcbde3b211b2276 的原樣副本。原始桌面作業、期中提案及 Java 作品未改動。
