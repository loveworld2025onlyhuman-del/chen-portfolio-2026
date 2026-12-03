# 陳晢豪｜互動式個人作品集

2026 多媒體網頁設計期末實作，以期中提案為基礎完成的個人作品集。

**網站：** https://loveworld2025onlyhuman-del.github.io/chen-portfolio-2026/

## 作品內容

- 作品展間：三個課程案例、分類篩選、原生 dialog 詳情及鍵盤焦點回復。
- 原生動效實驗室：四種 easing、播放時間、重播與重設、參數同步程式碼。
- 動態製作時間軸：四階段歷程、捲動進場及閱讀進度。
- 課程履歷：一頁 PDF 預覽與下載，版本 2026.12.03。
- 聯絡入口：首頁與導覽以「與我聯繫」作為主要行動呼籲。
- 響應式設計、明暗主題、進度滑桿與減少動態偏好。

依教師建議，資料與功能拆成獨立檔案，以利維護。

## 本機開啟

直接開啟 `docs/index.html`，或使用靜態伺服器：

```sh
python -m http.server 8080 --directory docs
```

瀏覽 http://localhost:8080。網站不需安裝 npm 套件。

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

案例均為本課程網站模組，時間軸為製作流程。製作使用 AI 協助程式實作、除錯及文件整理。寄信按鈕呼叫裝置郵件程式，網站本身沒有寄信後端。

## GitHub Pages

本儲存庫以 `main` 分支的 `/docs` 目錄發布。
