from docx import Document
from pathlib import Path

base = Path(r"C:\xampp\htdocs\autoloc-api\TP_Spring_AOP_Ali_Laouini_SUBMISSION.docx")
out = Path(r"C:\xampp\htdocs\autoloc-api\TP_Spring_AOP_Ali_Laouini_FINAL_INTELLIJ_EVIDENCE.docx")
cap = Path(r"C:\xampp\htdocs\autoloc-api\docs\TP_AOP_Captures")

images = [
    cap / "15_Console_Logging_IntelliJ.png",
    cap / "16_Console_Performance_IntelliJ.png",
    cap / "17_Console_Exception_IntelliJ.png",
]
doc = Document(str(base))
shapes = list(doc.inline_shapes)
assert len(shapes) >= 6, f"Expected at least 6 images, found {len(shapes)}"
for shape_index, image_path in zip((1, 3, 5), images):
    assert image_path.exists(), f"Missing capture: {image_path}"
    shape = shapes[shape_index]
    blip = shape._inline.graphic.graphicData.pic.blipFill.blip
    rel = doc.part.related_parts[blip.embed]
    rel._blob = image_path.read_bytes()

replacements = {
    "Figure 1 – Capture du code LoggingAspect dans IntelliJ IDEA": "Figure 1 – Code LoggingAspect dans IntelliJ IDEA",
    "Figure 2 – Console : @Before et @After (LoggingAspect)": "Figure 2 – Console Run IntelliJ : @Before, paramètres et @After (LoggingAspect)",
    "Figure 2 – Capture du code PerformanceAspect.java dans IntelliJ IDEA": "Figure 3 – Code PerformanceAspect.java dans IntelliJ IDEA",
    "Figure 3 – Console : durée d’exécution en millisecondes (PerformanceAspect)": "Figure 4 – Console Run IntelliJ : durée d’exécution en millisecondes (PerformanceAspect)",
    "Figure 3 – Capture du code ExceptionHandlingAspect dans IntelliJ IDEA": "Figure 5 – Code ExceptionHandlingAspect dans IntelliJ IDEA",
    "Figure 4 – Console : exception interceptée (ExceptionHandlingAspect)": "Figure 6 – Console Run IntelliJ : exception interceptée (ExceptionHandlingAspect)",
    "Figure 4 – Capture de la console d’exécution Spring Boot montrant les traces AOP.": "Figure 7 – Vue complémentaire de la console Run IntelliJ montrant les traces AOP.",
    "20 novembre 2026": "22 novembre 2026",
    "affecterEquipement(999999, 999999) : exception EntityNotFoundException ; message « Véhicule introuvable : 999999 » ; durée mesurée : 19 ms.": "affecterEquipement(999999, 999999) : exception EntityNotFoundException ; message « Véhicule introuvable : 999999 » ; durée mesurée : 18 ms.",
}
for p in doc.paragraphs:
    if p.text in replacements:
        p.text = replacements[p.text]
for table in doc.tables:
    for row in table.rows:
        for cell in row.cells:
            if cell.text == "20 novembre 2026":
                cell.text = "22 novembre 2026"

doc.save(str(out))
print("SAVED", out)
print("IMAGE_COUNT", len(doc.inline_shapes))
for i, s in enumerate(doc.inline_shapes):
    b = s._inline.graphic.graphicData.pic.blipFill.blip
    part = doc.part.related_parts[b.embed]
    print(i, s.width, s.height, len(part.blob))
