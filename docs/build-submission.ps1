$ErrorActionPreference='Stop'
$py=@'
from docx import Document
from docx.shared import Inches, Pt
from docx.enum.text import WD_ALIGN_PARAGRAPH
from pathlib import Path
root=Path(r'C:\xampp\htdocs\autoloc-api'); cap=root/'docs'/'TP_AOP_Captures'
src=root/'TP_Spring_AOP_Ali_Laouini_AVEC_CONSOLES.docx'
out=root/'TP_Spring_AOP_Ali_Laouini_SUBMISSION.docx'
d=Document(src)
imgs=[p for p in d.paragraphs if p._p.xpath('.//w:drawing')]
for pos,name in zip([0,2,4],['REAL_01_LoggingAspect.png','REAL_02_PerformanceAspect.png','REAL_03_ExceptionHandlingAspect.png']):
 p=imgs[pos]
 for r in list(p.runs): p._p.remove(r._r)
 p.alignment=WD_ALIGN_PARAGRAPH.CENTER; p.paragraph_format.keep_with_next=True
 p.add_run().add_picture(str(cap/name),width=Inches(5.75))
# use original individual console log extracts already preserved in the DOCX for each advice
for pos in [1,3,5]:
 p=imgs[pos]
 p.alignment=WD_ALIGN_PARAGRAPH.CENTER
 p.paragraph_format.keep_with_next=True
 p.paragraph_format.space_after=Pt(4)
# final overview: keep the original terminal evidence image from the 7th image slot
for r in list(imgs[6].runs): imgs[6]._p.remove(r._r)
imgs[6].alignment=WD_ALIGN_PARAGRAPH.CENTER
imgs[6].add_run().add_picture(str(cap/'REAL_04_CMD_RuntimeEvidence.png'),width=Inches(5.75))
d.save(out)
chk=Document(out); assert len([p for p in chk.paragraphs if p._p.xpath('.//w:drawing')])==7
print('Saved corrected full-content report',out)
'@
Set-Content -Path 'C:\Temp\build_aop_submission.py' -Value $py -Encoding UTF8
python 'C:\Temp\build_aop_submission.py'
