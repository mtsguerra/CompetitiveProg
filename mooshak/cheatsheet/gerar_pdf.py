# Gera o PDF de impressão a partir do markdown.
# Uso: python3 gerar_pdf.py CHEATSHEET.md CHEATSHEET.pdf 9.2 8.5 "CHEATSHEET Contest #2 (CC3032)"
#      No PDF os Javadocs viram so a linha Tempo/Espaco (o .md mantem completo).
#      (tamanho do texto, tamanho do código; com 9.2 / 8.5 dá 25 páginas A4)
import re, sys
from reportlab.lib.pagesizes import A4
from reportlab.lib.units import mm
from reportlab.lib import colors
from reportlab.lib.styles import ParagraphStyle
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import (BaseDocTemplate, Frame, PageTemplate, Paragraph, Preformatted,
                                Table, TableStyle, Spacer, HRFlowable, KeepTogether, CondPageBreak)

F = '/System/Library/Fonts/Supplemental/'
pdfmetrics.registerFont(TTFont('Body', F + 'Arial Unicode.ttf'))
pdfmetrics.registerFont(TTFont('BodyB', F + 'Arial Bold.ttf'))
pdfmetrics.registerFont(TTFont('Mono', F + 'Courier New.ttf'))
pdfmetrics.registerFont(TTFont('MonoB', F + 'Courier New Bold.ttf'))
from reportlab.pdfbase.pdfmetrics import registerFontFamily
registerFontFamily('Body', normal='Body', bold='BodyB', italic='Body', boldItalic='BodyB')

SRC, DST, BODY, CODE = sys.argv[1], sys.argv[2], float(sys.argv[3]), float(sys.argv[4])
TITLE = sys.argv[5] if len(sys.argv) > 5 else ''

st = {
 'p': ParagraphStyle('p', fontName='Body', fontSize=BODY, leading=BODY * 1.22, spaceAfter=1.2),
 'li': ParagraphStyle('li', fontName='Body', fontSize=BODY, leading=BODY * 1.22, leftIndent=9, bulletIndent=2),
 'q': ParagraphStyle('q', fontName='Body', fontSize=BODY, leading=BODY * 1.22, leftIndent=6,
                     textColor=colors.HexColor('#333333'), borderPadding=(1, 2, 1, 4)),
 'td': ParagraphStyle('td', fontName='Body', fontSize=BODY - 0.5, leading=(BODY - 0.5) * 1.18),
 'th': ParagraphStyle('th', fontName='BodyB', fontSize=BODY - 0.5, leading=(BODY - 0.5) * 1.18),
 'h1': ParagraphStyle('h1', fontName='BodyB', fontSize=BODY + 5, leading=BODY + 7, spaceAfter=3),
 'h2': ParagraphStyle('h2', fontName='BodyB', fontSize=BODY + 3.5, leading=BODY + 5, spaceBefore=3, spaceAfter=1.5,
                      textColor=colors.white, backColor=colors.HexColor('#222222'), borderPadding=(1.5, 3, 1.5, 3)),
 'h3': ParagraphStyle('h3', fontName='BodyB', fontSize=BODY + 1.5, leading=BODY + 3, spaceBefore=2.5, spaceAfter=1,
                      textColor=colors.HexColor('#0b3d91')),
 'h4': ParagraphStyle('h4', fontName='BodyB', fontSize=BODY + 0.5, leading=BODY + 2, spaceBefore=3, spaceAfter=1),
 'code': ParagraphStyle('code', fontName='Mono', fontSize=CODE, leading=CODE * 1.06, leftIndent=2,
                        backColor=colors.HexColor('#f4f4f4'), borderPadding=(1.5, 2, 1.5, 2), spaceBefore=1, spaceAfter=1.5),
}

def inline(s):
    s = s.replace('&', '&amp;').replace('<', '&lt;').replace('>', '&gt;')
    s = re.sub(r'\*\*(.+?)\*\*', '\x01\\1\x02', s)      # negrito antes de separar o código
    parts = re.split(r'(`[^`]*`)', s)
    out = []
    for p in parts:
        if p.startswith('`') and p.endswith('`') and len(p) >= 2:
            out.append('<font face="Mono" size="%.1f">%s</font>' % (BODY - 0.3, p[1:-1]))
        else:
            p = re.sub(r'\*\*(.+?)\*\*', r'<b>\1</b>', p)
            p = re.sub(r'(?<![\w*])\*([^*]+)\*(?![\w*])', r'<i>\1</i>', p)
            out.append(p)
    return ''.join(out).replace('\x01', '<b>').replace('\x02', '</b>')

def compact_javadoc(code):
    # No PDF cada Javadoc vira so a linha "Tempo/Espaco" (a ideia esta no "Ideia" do modelo M).
    def repl(m):
        tempo = re.search(r'Tempo:.*', m.group(0))
        if tempo:
            return m.group(1) + '// ' + tempo.group(0).strip()
        return m.group(1) + '// (Javadoc completo no .md)'
    return re.sub(r'^([ \t]*)/\*\*.*?\*/', repl, code, flags=re.S | re.M)

def table(rows, width):
    head = [c.strip() for c in rows[0].strip().strip('|').split('|')]
    body = []
    for r in rows[2:]:
        cells = [c.strip().replace('\\|', '|') for c in re.split(r'(?<!\\)\|', r.strip().strip('|'))]
        body.append(cells)
    n = len(head)
    data = [[Paragraph(inline(h), st['th']) for h in head]]
    for r in body:
        r = (r + [''] * n)[:n]
        data.append([Paragraph(inline(c), st['td']) for c in r])
    # column widths proportional to text length (capped)
    lens = [max(len(head[i]), *[len(r[i]) if i < len(r) else 0 for r in body]) for i in range(n)]
    lens = [min(max(l, 9), 70) for l in lens]          # coluna curta (ex.: PC038) não quebra
    tot = sum(lens)
    cw = [width * l / tot for l in lens]
    t = Table(data, colWidths=cw, repeatRows=1)
    t.setStyle(TableStyle([
        ('GRID', (0, 0), (-1, -1), 0.3, colors.HexColor('#999999')),
        ('BACKGROUND', (0, 0), (-1, 0), colors.HexColor('#e2e8f0')),
        ('VALIGN', (0, 0), (-1, -1), 'TOP'),
        ('LEFTPADDING', (0, 0), (-1, -1), 2), ('RIGHTPADDING', (0, 0), (-1, -1), 2),
        ('TOPPADDING', (0, 0), (-1, -1), 0.8), ('BOTTOMPADDING', (0, 0), (-1, -1), 1.2),
    ]))
    return t

def build():
    lines = open(SRC).read().splitlines()
    W, H = A4
    margin = 7 * mm
    width = W - 2 * margin
    story = []
    i = 0
    para = []
    def flush():
        if para:
            story.append(Paragraph(inline(' '.join(para)).replace('\x00 ', '<br/>').replace('\x00', ''), st['p']))
            para.clear()
    while i < len(lines):
        l = lines[i]
        if l.startswith('```'):
            flush()
            j = i + 1
            while not lines[j].startswith('```'): j += 1
            code = '\n'.join(lines[i + 1:j])
            code = compact_javadoc(code)
            story.append(Preformatted(code, st['code']))
            i = j + 1; continue
        if l.startswith('|'):
            flush()
            j = i
            while j < len(lines) and lines[j].startswith('|'): j += 1
            story.append(Spacer(1, 1)); story.append(table(lines[i:j], width)); story.append(Spacer(1, 2.5))
            i = j; continue
        m = re.match(r'^(#{1,4}) (.*)', l)
        if m:
            flush()
            story.append(CondPageBreak(BODY * 6))        # título não fica sozinho no fim da página
            story.append(Paragraph(inline(m.group(2)), st['h%d' % len(m.group(1))]))
            i += 1; continue
        if l.strip() == '---':
            flush(); story.append(HRFlowable(width='100%', thickness=0.4, color=colors.HexColor('#bbbbbb'), spaceBefore=1, spaceAfter=1))
            i += 1; continue
        if l.startswith('> '):
            flush()
            q = []
            while i < len(lines) and lines[i].startswith('>'):
                q.append(lines[i][1:].strip()); i += 1
            story.append(Paragraph(inline(' '.join(q)), st['q'])); continue
        m = re.match(r'^(\s*)([-*]|\d+\.) (.*)', l)
        if m:
            flush()
            bullet = '•' if m.group(2) in '-*' else m.group(2)
            text = [m.group(3)]
            i += 1
            while i < len(lines) and lines[i].startswith('   ') and lines[i].strip() and not re.match(r'^\s*([-*]|\d+\.) ', lines[i]):
                text.append(lines[i].strip()); i += 1
            story.append(Paragraph(inline(' '.join(text)), st['li'], bulletText=bullet)); continue
        if not l.strip():
            flush(); i += 1; continue
        para.append(l.strip() + ('\x00' if l.endswith('  ') else '')); i += 1
    flush()

    def footer(c, doc):
        c.saveState()
        c.setFont('Body', 6.5)
        c.setFillColor(colors.HexColor('#666666'))
        c.drawString(margin, 5 * mm, TITLE)
        c.drawRightString(W - margin, 5 * mm, 'p. %d' % doc.page)
        c.restoreState()

    doc = BaseDocTemplate(DST, pagesize=A4, leftMargin=margin, rightMargin=margin,
                          topMargin=6 * mm, bottomMargin=8 * mm, title=TITLE)
    frame = Frame(margin, 8 * mm, width, H - 14 * mm, leftPadding=0, rightPadding=0, topPadding=0, bottomPadding=0)
    doc.addPageTemplates([PageTemplate('p', [frame], onPage=footer)])
    doc.build(story)

build()
