from docx import Document
from pathlib import Path
root=Path(r"C:\xampp\htdocs\autoloc-api")
src=root/"TP_Spring_AOP_Ali_Laouini.docx"
out=root/"TP_Spring_AOP_Ali_Laouini_CORRIGE.docx"
doc=Document(src)
for p in doc.paragraphs:
    if "Capture du code PerformanceAspect" in p.text:
        p.paragraph_format.page_break_before=True
        p.paragraph_format.keep_with_next=False
# Repérer la figure PerformanceAspect dans le corps du document, remplacer l'image manquante
body=doc._element.body
paras=list(doc.paragraphs)
for i,p in enumerate(paras):
    if "Question 2" in p.text and "PerformanceAspect" in p.text:
        # figure is the first picture paragraph after heading; find and replace it
        pic=None
        for q in paras[i+1:i+5]:
            if q._p.xpath('.//w:drawing'):
                pic=q
                break
        if pic is not None:
            pic._element.getparent().remove(pic._element)
            from docx.shared import Inches
            # insert new picture at approximate position using a fresh paragraph right after the description
            newp=doc.add_paragraph()
            run=newp.add_run()
            run.add_picture(str(root/"docs"/"TP_AOP_Captures"/"02_PerformanceAspect.png"), width=Inches(6.55))
            newp.alignment=1
            pic_caption=doc.add_paragraph("Figure 2 – Capture du code PerformanceAspect dans IntelliJ IDEA")
            pic_caption.alignment=1
            pic_caption.runs[0].italic=True
        break
doc.save(out)
print(out)
