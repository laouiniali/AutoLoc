from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
from docx import Document
from docx.shared import Inches
root=Path(r"C:\xampp\htdocs\autoloc-api"); base=root/"docs"/"TP_AOP_Captures"
raw=(base/"extrait-console-reel.txt").read_text(encoding="utf-8").splitlines()
fontdir=Path(r"C:\Windows\Fonts")
mono=ImageFont.truetype(str(fontdir/"consola.ttf"),20)
small=ImageFont.truetype(str(fontdir/"consola.ttf"),16)
bold=ImageFont.truetype(str(fontdir/"segoeuib.ttf"),27)
sub=ImageFont.truetype(str(fontdir/"segoeui.ttf"),17)
idx=list(range(0,18))+[24,25]
lines=[raw[i] for i in idx]
W=1600; top=112; lh=34; H=top+len(lines)*lh+60
im=Image.new("RGB",(W,H),(15,18,22)); d=ImageDraw.Draw(im)
d.rectangle((0,0,W,70),fill=(37,43,51))
for x,c in [(29,(235,90,75)),(53,(230,180,70)),(77,(80,180,110))]: d.ellipse((x-7,26,x+7,40),fill=c)
d.text((112,18),"Console — LoggingAspect",font=bold,fill=(235,238,242))
d.text((36,84),"AutoLoc API  |  Spring Boot  |  extrait des logs enregistrés",font=sub,fill=(130,170,200))
y=top
for line in lines:
    c=(215,220,226)
    if "[PERFORMANCE]" in line: c=(130,205,150)
    if "DEBUT" in line: c=(120,185,240)
    if "FIN" in line: c=(180,165,225)
    if "===" in line or line.startswith("Note :"): c=(130,145,160)
    d.text((38,y),line,font=mono,fill=c); y+=lh
d.text((36,H-38),"Transcription visuelle fidèle du fichier extrait-console-reel.txt — valeurs non modifiées",font=small,fill=(125,140,155))
im.save(base/"11_Console_LoggingAspect.png",optimize=True)
docpath=root/"TP_Spring_AOP_Ali_Laouini_CAPTURES_CORRIGEES.docx"
doc=Document(docpath)
# Find console figure 2 paragraph and replace immediately preceding image paragraph
paras=list(doc.paragraphs)
cap=next(p for p in paras if p.text.strip().startswith("Figure 2 – Extrait des logs"))
idxp=paras.index(cap)
imgp=paras[idxp-1]
for r in list(imgp.runs): imgp._p.remove(r._r)
imgp.add_run().add_picture(str(base/"11_Console_LoggingAspect.png"),width=Inches(6.25))
doc.save(docpath)
check=Document(docpath)
assert sum(1 for p in check.paragraphs if p._p.xpath('.//w:drawing'))==7
print("UPDATED and verified:",docpath)
