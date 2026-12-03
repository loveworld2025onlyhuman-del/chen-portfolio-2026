"""Generate the one-page course-project resume shipped with the portfolio."""
from pathlib import Path
from reportlab.pdfgen import canvas
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.lib.colors import HexColor
from reportlab.lib.utils import simpleSplit

ROOT = Path(__file__).resolve().parent
pdfmetrics.registerFont(TTFont('JhengHei', 'C:/Windows/Fonts/msjh.ttc', subfontIndex=0))
pdfmetrics.registerFont(TTFont('JhengHei-Bold', 'C:/Windows/Fonts/msjhbd.ttc', subfontIndex=0))
OUT = ROOT / 'docs/assets/resume.pdf'
c = canvas.Canvas(str(OUT), pagesize=(595.28, 841.89))
c.setTitle('陳晢豪｜課程專案版履歷')
c.setAuthor('陳晢豪')
NAVY, INK, MUTED, BLUE, LINE = map(HexColor, ['#193A63', '#17212D', '#526277', '#2563EB', '#DCE2E9'])

def text(x, y, value, size=10, bold=False, color=INK):
    c.setFillColor(color)
    c.setFont('JhengHei-Bold' if bold else 'JhengHei', size)
    c.drawString(x, y, value)

def paragraph(x, y, value, width=493, size=10, leading=17):
    # Chinese paragraphs wrap character by character, preserving real text.
    line = ''
    for char in value:
        candidate = line + char
        if pdfmetrics.stringWidth(candidate, 'JhengHei', size) > width:
            text(x, y, line, size=size, color=MUTED)
            y -= leading
            line = char
        else:
            line = candidate
    if line:
        text(x, y, line, size=size, color=MUTED)
        y -= leading
    return y

def section(y, english, title):
    c.setStrokeColor(LINE)
    c.line(50, y, 545, y)
    text(50, y-23, english, size=8, bold=True, color=BLUE)
    text(50, y-46, title, size=14, bold=True, color=NAVY)
    return y-70

c.setFillColor(HexColor('#F7F8FA'))
c.rect(0, 0, 595.28, 841.89, stroke=0, fill=1)
c.setFillColor(NAVY)
c.rect(0, 832, 595.28, 10, stroke=0, fill=1)
text(50, 795, 'CHEN ZHE HAO / COURSE PROJECT', 9, True, NAVY)
text(50, 746, '陳晢豪', 32, True, NAVY)
text(50, 716, '前端開發 ＋ 互動網頁設計', 13, True)
text(50, 690, '多媒體網頁設計課程專案版履歷 · 學號 514170052', 9, color=MUTED)
y = paragraph(50, 659, '以清楚的資訊架構、原生互動與響應式設計，將期中提案轉化為可操作的個人作品集。案例內容均取自本次網站實作，不代表客戶專案或工作經歷。')
y = section(y-10, 'PROJECT / INTERACTIVE PORTFOLIO', '本次專案與實作模組')
for title, desc in [
    ('專案沉浸展間', '作品分類與案例視窗；以問題、角色、設計決策、實作與限制呈現內容。'),
    ('原生動效實驗室', '可調整 easing 與播放時間，提供進度滑桿及全站明暗主題切換。'),
    ('動態歷程、響應式介面與履歷下載', '桌面與手機布局、可收合導覽、PDF 預覽及下載、電子郵件聯絡入口。'),
]:
    text(50, y, title, 11, True)
    y = paragraph(50, y-21, desc, size=9.5, leading=16) - 10
y = section(y+1, 'METHOD / DESIGN & DEVELOPMENT', '設計與實作原則')
y = paragraph(50, y, '技術：語意化 HTML、原生 CSS、JavaScript、CSS Grid / Flex、流體字階與色彩 token。')
y = paragraph(50, y-4, '互動：鍵盤焦點、Esc 關閉、狀態文字與減少動態偏好。納入可及性考量，未取得無障礙認證。')
y = paragraph(50, y-4, '角色與流程：依期中提案規劃與整合；製作過程使用 AI 協助程式實作與除錯。後續以同儕操作回饋持續修正。')
y = section(y-8, 'CONTACT', '聯絡方式')
text(50, y, '常用信箱', 9, True)
text(118, y, 'loveworld2025onlyhuman@gmail.com', 9, color=NAVY)
c.linkURL('mailto:loveworld2025onlyhuman@gmail.com', (118, y-3, 380, y+12))
text(50, y-23, '學校信箱', 9, True)
text(118, y-23, '514170052@cloud.fju.edu.tw', 9, color=NAVY)
c.linkURL('mailto:514170052@cloud.fju.edu.tw', (118, y-26, 350, y-11))
c.setStrokeColor(LINE)
c.line(50, 54, 545, 54)
text(50, 36, '課程專案版 · 更新日期 2026.12.03', 8, color=MUTED)
text(494, 36, '1 / 1', 8, color=MUTED)
assert y-23 > 75, 'Resume content overlaps footer'
c.showPage()
c.save()
print(f'Created {OUT}')
