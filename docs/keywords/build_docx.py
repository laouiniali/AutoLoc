import sys, json, re, zipfile
from pathlib import Path
from docx import Document
from docx.shared import Cm
from docx.enum.text import WD_BREAK, WD_ALIGN_PARAGRAPH
from PIL import Image
cap = Path(sys.argv[1]); out = Path(sys.argv[2]); methods = json.load(open(sys.argv[3], encoding='utf-8'))
d = Document()
for s in d.sections:
    s.page_width, s.page_height = Cm(21), Cm(29.7)
    s.left_margin = s.right_margin = s.top_margin = s.bottom_margin = Cm(1)
    s.header_distance = s.footer_distance = Cm(0.5)
# supprime le paragraphe vide initial
body = d.element.body
for p in list(body.iterchildren()):
    if p.tag.endswith('}p'): body.remove(p)
W, H = 19.0, 27.2
first = True
for m in methods:
    for k in ['1_Repository', '2_Service', '3_Controller', '4_Swagger']:
        f = cap / f"{m['id']}_{k}.png"
        assert f.exists(), f
        w, h = Image.open(f).size
        wcm = W; hcm = W * h / w
        if hcm > H: hcm = H; wcm = H * w / h
        p = d.add_paragraph(); p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p.paragraph_format.space_after = Cm(0.2)
        if k == '1_Repository' and not first:
            p.paragraph_format.page_break_before = True
        first = False
        p.add_run().add_picture(str(f), width=Cm(wcm), height=Cm(hcm))
d.save(out)
x = zipfile.ZipFile(out).read('word/document.xml').decode('utf8')
txt = ''.join(re.findall(r'<w:t[^>]*>([^<]*)</w:t>', x))
print('IMAGES', x.count('<w:drawing>'), 'TEXT_CHARS', len(txt))
