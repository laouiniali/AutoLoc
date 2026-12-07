from docx import Document
from docx.shared import Inches, Pt
from pathlib import Path
root=Path(r"C:\xampp\htdocs\autoloc-api")
src=root/"TP_Spring_AOP_Ali_Laouini_FINAL.docx"
out=root/"TP_Spring_AOP_Ali_Laouini_AVEC_CONSOLES.docx"
caps=root/"docs"/"TP_AOP_Captures"
doc=Document(src)
for p in list(doc.paragraphs):
    if p.text.strip()=="Figure 2 – Capture du code PerformanceAspect dans IntelliJ IDEA":
        p._p.getparent().remove(p._p)

def insert_after(anchor, image_path, caption):
    pic=doc.add_paragraph()
    pic.alignment=1
    pic.paragraph_format.keep_with_next=True
    pic.add_run().add_picture(str(image_path), width=Inches(6.15))
    pic._p.getparent().remove(pic._p)
    anchor._p.addnext(pic._p)
    cap=doc.add_paragraph(caption)
    cap.alignment=1
    cap.paragraph_format.space_after=Pt(8)
    cap.runs[0].italic=True
    cap.runs[0].font.size=Pt(9)
    cap._p.getparent().remove(cap._p)
    pic._p.addnext(cap._p)

sections=[
 ("2. Question 1 – LoggingAspect", caps/"05_Console_LoggingAspect.png", "Figure 2 – Console : @Before et @After (LoggingAspect)"),
 ("3. Question 2 – PerformanceAspect", caps/"06_Console_PerformanceAspect.png", "Figure 3 – Console : durée d’exécution en millisecondes (PerformanceAspect)"),
 ("4. Question 3 – ExceptionHandlingAspect", caps/"07_Console_ExceptionHandlingAspect.png", "Figure 4 – Console : exception interceptée (ExceptionHandlingAspect)"),
]
for heading_text,img,caption in sections:
    paras=list(doc.paragraphs)
    start=next(i for i,p in enumerate(paras) if p.text.strip()==heading_text)
    next_h=next((i for i in range(start+1,len(paras)) if paras[i].style.name.startswith("Heading")),len(paras))
    code_caption=next((paras[i] for i in range(start+1,next_h) if "Capture du code" in paras[i].text),None)
    if code_caption is None:
        raise RuntimeError("Missing code screenshot caption in "+heading_text)
    insert_after(code_caption,img,caption)

doc.save(out)
check=Document(out)
paras=list(check.paragraphs)
for heading_text,_,caption in sections:
    start=next(i for i,p in enumerate(paras) if p.text.strip()==heading_text)
    end=next((i for i in range(start+1,len(paras)) if paras[i].style.name.startswith("Heading")),len(paras))
    assert any(caption in p.text for p in paras[start+1:end]), "Missing caption "+caption
    assert any(p._p.xpath('.//w:drawing') for p in paras[start+1:end]), "Missing image "+heading_text
print("VERIFIED: all 3 console captures are embedded in their matching AOP sections.")
print("TOTAL_IMAGES:",sum(1 for p in paras if p._p.xpath('.//w:drawing')))
print("OUTPUT:",out)
