from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.section import WD_SECTION
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_CELL_VERTICAL_ALIGNMENT
from pathlib import Path

root = Path(r"C:\xampp\htdocs\autoloc-api")
caps = root / "docs" / "TP_AOP_Captures"
out = root / "TP_Spring_AOP_Ali_Laouini.docx"

doc = Document()
sec = doc.sections[0]
sec.top_margin = Inches(0.65)
sec.bottom_margin = Inches(0.65)
sec.left_margin = Inches(0.78)
sec.right_margin = Inches(0.78)

styles = doc.styles
styles['Normal'].font.name = 'Aptos'
styles['Normal'].font.size = Pt(10)
styles['Normal'].font.color.rgb = RGBColor(45, 55, 72)
for s in ['Title','Heading 1','Heading 2']:
    styles[s].font.name = 'Aptos Display'
styles['Heading 1'].font.color.rgb = RGBColor(25, 62, 99)
styles['Heading 1'].font.size = Pt(19)
styles['Heading 2'].font.color.rgb = RGBColor(0, 112, 150)
styles['Heading 2'].font.size = Pt(14)

# Header and footer
header = sec.header.paragraphs[0]
header.text = "ESPRIT  |  ARCHITECTURE DES SI  |  4SSA10"
header.alignment = WD_ALIGN_PARAGRAPH.RIGHT
for run in header.runs:
    run.font.size = Pt(8)
    run.font.color.rgb = RGBColor(100, 116, 139)
footer = sec.footer.paragraphs[0]
footer.alignment = WD_ALIGN_PARAGRAPH.CENTER
r = footer.add_run("TP Spring AOP  •  Ali Laouini  |  ")
r.font.size = Pt(8)
fld = OxmlElement('w:fldSimple')
fld.set(qn('w:instr'), 'PAGE')
footer._p.append(fld)

# Cover
p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
p.paragraph_format.space_before = Pt(65)
r = p.add_run("TRAVAUX PRATIQUES")
r.bold = True
r.font.size = Pt(12)
r.font.color.rgb = RGBColor(0, 112, 150)

p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
p.paragraph_format.space_before = Pt(12)
r = p.add_run("SPRING AOP")
r.bold = True
r.font.size = Pt(34)
r.font.color.rgb = RGBColor(25, 62, 99)

p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
r = p.add_run("Journalisation  •  Performance  •  Gestion des exceptions")
r.font.size = Pt(14)
r.font.color.rgb = RGBColor(71, 85, 105)

doc.add_paragraph("")
tbl = doc.add_table(rows=4, cols=2)
tbl.alignment = WD_TABLE_ALIGNMENT.CENTER
tbl.style = 'Light Shading Accent 1'
rows = [
    ("Étudiant", "Ali Laouini"),
    ("Module", "Architecture des SI – 4SSA10"),
    ("Projet", "AutoLoc API – Spring Boot"),
    ("Date", "20 novembre 2026"),
]
for row, (a,b) in zip(tbl.rows, rows):
    row.cells[0].text = a
    row.cells[1].text = b
    row.cells[0].width = Inches(1.6)
    row.cells[1].width = Inches(4.6)
    for c in row.cells:
        c.vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.CENTER
    row.cells[0].paragraphs[0].runs[0].bold = True

p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
p.paragraph_format.space_before = Pt(48)
r = p.add_run("Objectif")
r.bold = True
r.font.size = Pt(12)
r.font.color.rgb = RGBColor(0,112,150)
p = doc.add_paragraph("Mettre en œuvre la programmation orientée aspect avec Spring afin de centraliser les journaux d’exécution, mesurer les performances des méthodes métier et tracer les exceptions.")
p.alignment = WD_ALIGN_PARAGRAPH.CENTER

doc.add_page_break()

doc.add_heading("1. Environnement et intégration", level=1)
doc.add_paragraph("Le TP a été intégré dans le projet existant C:\\xampp\\htdocs\\autoloc-api, sans remplacer les services métier.")
for line in [
    "Spring Boot : 4.1.1",
    "Java utilisé pour la compilation et l’exécution : 21",
    "Package des aspects : tn.esprit.autoloc.Config",
    "Package métier intercepté : tn.esprit.autoloc.service",
    "Port de l’application principale : 8081",
]:
    doc.add_paragraph(line, style='List Bullet')
doc.add_paragraph("Dépendance ajoutée dans pom.xml : spring-boot-starter-aspectj. Avec Spring Boot 4, ce starter remplace spring-boot-starter-aop.")
doc.add_heading("2. Question 1 – LoggingAspect", level=1)
doc.add_paragraph("L’annotation @Before affiche le nom de la méthode et tous ses paramètres avant son exécution. L’annotation @After affiche le nom de la méthode à la fin de son exécution, y compris lorsqu’une exception survient.")
doc.add_picture(str(caps / "01_LoggingAspect.png"), width=Inches(6.55))
p = doc.add_paragraph("Figure 1 – Capture du code LoggingAspect dans IntelliJ IDEA")
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
p.runs[0].italic = True
p.runs[0].font.size = Pt(9)

doc.add_page_break()
doc.add_heading("3. Question 2 – PerformanceAspect", level=1)
doc.add_paragraph("L’advice @Around mesure la durée avec System.nanoTime(), appelle la méthode interceptée avec proceed(), retourne son résultat et affiche la durée en millisecondes. Un avertissement est écrit lorsque la durée dépasse 1 000 ms. Le bloc finally garantit la mesure même si la méthode déclenche une exception.")
doc.add_picture(str(caps / "02_PerformanceAspect.png"), width=Inches(6.55))
p = doc.add_paragraph("Figure 2 – Capture du code PerformanceAspect dans IntelliJ IDEA")
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
p.runs[0].italic = True
p.runs[0].font.size = Pt(9)

doc.add_page_break()
doc.add_heading("4. Question 3 – ExceptionHandlingAspect", level=1)
doc.add_paragraph("L’advice @AfterThrowing intercepte les exceptions des méthodes du package service et journalise le nom de la méthode, le type de l’exception et son message.")
doc.add_picture(str(caps / "03_ExceptionHandlingAspect.png"), width=Inches(6.55))
p = doc.add_paragraph("Figure 3 – Capture du code ExceptionHandlingAspect dans IntelliJ IDEA")
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
p.runs[0].italic = True
p.runs[0].font.size = Pt(9)

doc.add_page_break()
doc.add_heading("5. Vérification et résultats d’exécution", level=1)
doc.add_paragraph("La compilation Maven a été exécutée avec la commande mvnw.cmd -DskipTests compile et s’est terminée avec le résultat BUILD SUCCESS. L’application Spring Boot a ensuite démarré avec une connexion MySQL opérationnelle.")
doc.add_heading("Exemples observés dans les logs", level=2)
for line in [
    "suivreNombreAgences : 2 agences trouvées ; durée mesurée : 312 ms.",
    "actualiserEtatVehicules : 0 véhicule trouvé ; durée mesurée : 9 ms.",
    "affecterEquipement(999999, 999999) : exception EntityNotFoundException ; message « Véhicule introuvable : 999999 » ; durée mesurée : 19 ms.",
]:
    doc.add_paragraph(line, style='List Bullet')
doc.add_paragraph("Le cas d’exception a été déclenché par une requête PUT de test vers /vehicule/999999/equipements/999999. Aucun véhicule ni équipement n’a été créé ou modifié par ce test.")
doc.add_picture(str(caps / "04_Console_AOP_Live.png"), width=Inches(6.55))
p = doc.add_paragraph("Figure 4 – Capture de la console d’exécution Spring Boot montrant les traces AOP.")
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
p.runs[0].italic = True
p.runs[0].font.size = Pt(9)

doc.add_heading("6. Conclusion", level=1)
doc.add_paragraph("Les trois aspects demandés sont intégrés et actifs. Les tests d’exécution confirment la journalisation avant/après, la mesure des performances et la capture des exceptions. Le seuil de 1 000 ms est pris en charge par le code de PerformanceAspect ; les méthodes observées pendant ce test sont restées sous ce seuil.")

doc.save(out)
print(f"DOCX_CREATED={out}")
print(f"SCREENSHOTS={sum(1 for x in caps.glob('*.png'))}")
