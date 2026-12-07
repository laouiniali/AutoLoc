from docx import Document
from docx.shared import Inches, Pt
from pathlib import Path
root=Path(r"C:\xampp\htdocs\autoloc-api")
src=root/"TP_Spring_AOP_Ali_Laouini_CORRIGE.docx"
out=root/"TP_Spring_AOP_Ali_Laouini_FINAL.docx"
img=root/"docs"/"TP_AOP_Captures"/"02_PerformanceAspect.png"
doc=Document(src)
ps=list(doc.paragraphs)
heading=next(p for p in ps if p.text.strip()=="3. Question 2 – PerformanceAspect")
desc=next(p for p in ps[ps.index(heading)+1:] if p.text.strip().startswith("L’advice @Around"))
conclusion=next(p for p in ps if p.text.strip().startswith("Les trois aspects"))
body=list(doc._element.body)
cut=body.index(conclusion._p)
for child in list(body):
    if body.index(child)>cut and child.tag.endswith('}p'):
        if child.xpath('.//w:drawing') or ''.join(child.itertext()).find("Figure 2 – Capture du code PerformanceAspect")>=0:
            child.getparent().remove(child)
picp=doc.add_paragraph()
picp.alignment=1
picp.add_run().add_picture(str(img), width=Inches(6.45))
picp._p.getparent().remove(picp._p)
desc._p.addnext(picp._p)
cap=doc.add_paragraph("Figure 2 – Capture du code PerformanceAspect.java dans IntelliJ IDEA")
cap.alignment=1
cap.runs[0].italic=True
cap.runs[0].font.size=Pt(9)
cap._p.getparent().remove(cap._p)
picp._p.addnext(cap._p)
doc.save(out)
check=Document(out)
body2=list(check._element.body)
p2=list(check.paragraphs)
h=next(p for p in p2 if p.text.strip()=="3. Question 2 – PerformanceAspect")
e=next(p for p in p2 if p.text.strip()=="4. Question 3 – ExceptionHandlingAspect")
assert any(x.xpath('.//w:drawing') for x in body2[body2.index(h._p)+1:body2.index(e._p)]), "Screenshot not in section"
print("VERIFIED: PerformanceAspect screenshot is embedded between section 3 and section 4.")
print(out)
