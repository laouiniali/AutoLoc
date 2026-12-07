from docx import Document
from docx.shared import Inches, Pt
from docx.enum.text import WD_ALIGN_PARAGRAPH
from pathlib import Path

src=Path(r"C:\xampp\htdocs\autoloc-api\TP_Spring_AOP_Ali_Laouini_FINAL_INTELLIJ_EVIDENCE.docx")
out=Path(r"C:\xampp\htdocs\autoloc-api\TP_Spring_AOP_Ali_Laouini_AVEC_SWAGGER.docx")
cap=Path(r"C:\xampp\htdocs\autoloc-api\docs\TP_AOP_Captures")
req=cap/"18_Swagger_Request_999999.png"
res=cap/"19_Swagger_Response_500.png"
assert src.exists() and req.exists() and res.exists()

doc=Document(str(src))
doc.add_page_break()
h=doc.add_heading("7. Preuve complémentaire – test via Swagger UI", level=1)
p=doc.add_paragraph("Le test d’exception a également été exécuté depuis l’interface Swagger UI de l’application locale. L’opération PUT affecterEquipement a été appelée avec les identifiants inexistants 999999 et 999999.")
p.paragraph_format.space_after=Pt(8)

p=doc.add_paragraph()
p.alignment=WD_ALIGN_PARAGRAPH.CENTER
p.add_run().add_picture(str(req), width=Inches(6.35))
cap1=doc.add_paragraph("Figure 8 – Swagger UI : paramètres du test PUT affecterEquipement (999999, 999999).")
cap1.alignment=WD_ALIGN_PARAGRAPH.CENTER
cap1.runs[0].italic=True
cap1.runs[0].font.size=Pt(9)

p=doc.add_paragraph()
p.alignment=WD_ALIGN_PARAGRAPH.CENTER
p.add_run().add_picture(str(res), width=Inches(6.35))
cap2=doc.add_paragraph("Figure 9 – Swagger UI : réponse HTTP 500 et EntityNotFoundException « Véhicule introuvable : 999999 ».")
cap2.alignment=WD_ALIGN_PARAGRAPH.CENTER
cap2.runs[0].italic=True
cap2.runs[0].font.size=Pt(9)

doc.save(str(out))
print("SAVED",out)
print("IMAGE_COUNT",len(doc.inline_shapes))
