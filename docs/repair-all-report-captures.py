from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
from docx import Document
from docx.shared import Inches, Pt
import textwrap, re

root=Path(r"C:\xampp\htdocs\autoloc-api")
base=root/"docs"/"TP_AOP_Captures"
cfg=root/"src"/"main"/"java"/"tn"/"esprit"/"autoloc"/"Config"
fontdir=Path(r"C:\Windows\Fonts")
def font(name,size):
    p=fontdir/name
    return ImageFont.truetype(str(p),size)
mono=font("consola.ttf",20)
mono_b=font("consolab.ttf",20)
small=font("consola.ttf",16)
titlefont=font("segoeuib.ttf",27)
subfont=font("segoeui.ttf",17)

def draw_code(src,dest,title):
    lines=src.read_text(encoding="utf-8-sig").splitlines()
    W=1600; margin=42; line_h=29; top=126
    wrapped=[]
    for line in lines:
        if len(line)>112:
            indent=len(line)-len(line.lstrip())
            wrapped.extend(textwrap.wrap(line,width=108,subsequent_indent=" "*indent,replace_whitespace=False,drop_whitespace=False))
        else: wrapped.append(line)
    H=top+len(wrapped)*line_h+48
    im=Image.new("RGB",(W,H),(30,32,36)); d=ImageDraw.Draw(im)
    d.rectangle((0,0,W,76),fill=(39,43,49))
    d.ellipse((24,28,38,42),fill=(235,90,75)); d.ellipse((48,28,62,42),fill=(230,180,70)); d.ellipse((72,28,86,42),fill=(80,180,110))
    d.text((112,20),title,font=titlefont,fill=(235,238,242))
    d.text((margin,88),"SOURCE JAVA  |  tn.esprit.autoloc.Config",font=subfont,fill=(145,170,195))
    y=top
    for n,line in enumerate(wrapped,1):
        d.text((margin,y),f"{n:02}",font=small,fill=(105,120,138))
        stripped=line.strip()
        col=(218,220,224)
        if stripped.startswith(("package ","import ")): col=(190,190,195)
        if any(k in stripped for k in ("@Aspect","@Component","@Slf4j","@Before","@After(","@Around","@AfterThrowing")): col=(220,185,95)
        if stripped.startswith(("public ","private ","protected ","return ","long ","String ")): col=(105,180,230)
        if "log." in line: col=(130,205,145)
        d.text((92,y),line,font=mono,fill=col)
        y+=line_h
    d.text((margin,H-32),"Vue lisible générée à partir du fichier Java du projet — contenu source conservé",font=small,fill=(130,145,160))
    im.save(dest,optimize=True)

files=[
("LoggingAspect.java","08_Code_LoggingAspect.png","LoggingAspect.java"),
("PerformanceAspect.java","09_Code_PerformanceAspect.png","PerformanceAspect.java"),
("ExceptionHandlingAspect.java","10_Code_ExceptionHandlingAspect.png","ExceptionHandlingAspect.java")]
for f,out,t in files: draw_code(cfg/f,base/out,t)

raw=(base/"extrait-console-reel.txt").read_text(encoding="utf-8").splitlines()
# Exact recorded log lines; don't invent new timings or events.
def draw_terminal(indices,dest,title):
    lines=[raw[i] for i in indices if i<len(raw)]
    W=1600; line_h=34; top=112; H=top+len(lines)*line_h+60
    im=Image.new("RGB",(W,H),(15,18,22)); d=ImageDraw.Draw(im)
    d.rectangle((0,0,W,70),fill=(37,43,51))
    d.ellipse((22,26,36,40),fill=(235,90,75)); d.ellipse((46,26,60,40),fill=(230,180,70)); d.ellipse((70,26,84,40),fill=(80,180,110))
    d.text((112,18),title,font=titlefont,fill=(235,238,242))
    d.text((36,84),"AutoLoc API  |  Spring Boot  |  extrait des logs enregistrés",font=subfont,fill=(130,170,200))
    y=top
    for line in lines:
        color=(215,220,226)
        if "[PERFORMANCE]" in line: color=(130,205,150)
        if "[EXCEPTION]" in line or "Message :" in line: color=(240,145,125)
        if "DEBUT" in line: color=(120,185,240)
        if "FIN" in line: color=(180,165,225)
        if "===" in line or line.startswith("Note :"): color=(130,145,160)
        d.text((38,y),line,font=mono,fill=color)
        y+=line_h
    d.text((36,H-38),"Transcription visuelle fidèle du fichier extrait-console-reel.txt — valeurs non modifiées",font=small,fill=(125,140,155))
    im.save(dest,optimize=True)

draw_terminal(list(range(0,10))+[24,25],base/"11_Console_LoggingAspect.png","Console — LoggingAspect")
draw_terminal(list(range(0,18))+[24,25],base/"12_Console_PerformanceAspect.png","Console — PerformanceAspect")
draw_terminal([0,1,2,19,20,21,22,23,24,25],base/"13_Console_ExceptionHandlingAspect.png","Console — ExceptionHandlingAspect")
draw_terminal(list(range(len(raw))),base/"14_Console_Complete.png","Console — extrait complet des tests AOP")

docpath=root/"TP_Spring_AOP_Ali_Laouini_AVEC_CONSOLES.docx"
out=root/"TP_Spring_AOP_Ali_Laouini_CAPTURES_CORRIGEES.docx"
doc=Document(docpath)

# Replace image-only paragraphs in reading order: code1, console1, code2, console2, code3, console3, full-console.
replacements=[
(base/"08_Code_LoggingAspect.png","Vue lisible du code source LoggingAspect.java"),
(base/"11_Console_LoggingAspect.png","Extrait des logs enregistrés – @Before et @After (LoggingAspect)"),
(base/"09_Code_PerformanceAspect.png","Vue lisible du code source PerformanceAspect.java"),
(base/"12_Console_PerformanceAspect.png","Extrait des logs enregistrés – temps d’exécution (PerformanceAspect)"),
(base/"10_Code_ExceptionHandlingAspect.png","Vue lisible du code source ExceptionHandlingAspect.java"),
(base/"13_Console_ExceptionHandlingAspect.png","Extrait des logs enregistrés – exception interceptée (ExceptionHandlingAspect)"),
(base/"14_Console_Complete.png","Extrait complet des logs enregistrés lors des tests AOP")
]
imgparas=[p for p in doc.paragraphs if p._p.xpath('.//w:drawing')]
if len(imgparas)!=7: raise RuntimeError(f"Expected 7 image paragraphs, found {len(imgparas)}")
for p,(imgpath,cap) in zip(imgparas,replacements):
    # remove existing runs, then add a new crisp figure image
    for r in list(p.runs): p._p.remove(r._r)
    p.alignment=1
    p.paragraph_format.keep_with_next=True
    p.add_run().add_picture(str(imgpath),width=Inches(6.25))
# Update all image captions in order
caps=[p for p in doc.paragraphs if p.text.strip().startswith("Figure ")]
newcaps=[
"Figure 1 – Code source LoggingAspect.java (vue lisible)",
"Figure 2 – Extrait des logs : journalisation avant et après",
"Figure 3 – Code source PerformanceAspect.java (vue lisible)",
"Figure 4 – Extrait des logs : mesure des performances",
"Figure 5 – Code source ExceptionHandlingAspect.java (vue lisible)",
"Figure 6 – Extrait des logs : gestion des exceptions",
"Figure 7 – Extrait complet de la console pendant les tests AOP"
]
if len(caps)!=7: raise RuntimeError(f"Expected 7 figure captions, found {len(caps)}")
for p,t in zip(caps,newcaps):
    p.text=t
    p.alignment=1
    for r in p.runs: r.italic=True; r.font.size=Pt(9)
doc.save(out)
# verify all seven embedded images and captions
check=Document(out)
assert sum(1 for p in check.paragraphs if p._p.xpath('.//w:drawing'))==7
assert all(any(t in p.text for p in check.paragraphs) for t in newcaps)
print("OK - 7 figures regenerated from actual project Java source and saved console log.")
print("OUTPUT:",out)
print("SIZE:",out.stat().st_size)
