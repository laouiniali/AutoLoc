$ErrorActionPreference='Stop'
$py=@'
from docx import Document
from docx.shared import Inches, Pt
from docx.enum.text import WD_ALIGN_PARAGRAPH
from pathlib import Path
root=Path(r'C:\xampp\htdocs\autoloc-api'); cap=root/'docs'/'TP_AOP_Captures'
src=root/'TP_Spring_AOP_Ali_Laouini.docx'; out=root/'TP_Spring_AOP_Ali_Laouini_REAL_CAPTURES.docx'
doc=Document(src)
targets=[('Figure 1','REAL_01_LoggingAspect.png','Real IntelliJ screenshot - LoggingAspect.java'),('Figure 2','REAL_02_PerformanceAspect.png','Real IntelliJ screenshot - PerformanceAspect.java'),('Figure 3','REAL_03_ExceptionHandlingAspect.png','Real IntelliJ screenshot - ExceptionHandlingAspect.java')]
for prefix,img,caption in targets:
 p=next(x for x in doc.paragraphs if x.text.strip().startswith(prefix)); p.text=caption; p.alignment=WD_ALIGN_PARAGRAPH.CENTER
 for r in p.runs: r.italic=True; r.font.size=Pt(9)
 ip=doc.add_paragraph(); ip.alignment=WD_ALIGN_PARAGRAPH.CENTER; ip.add_run().add_picture(str(cap/img),width=Inches(6.1)); p._p.addnext(ip._p)
p=next(x for x in doc.paragraphs if x.text.strip().startswith('Figure 4')); p.text='Real CMD capture - verified Spring Boot AOP runtime logs'; p.alignment=WD_ALIGN_PARAGRAPH.CENTER
for r in p.runs: r.italic=True; r.font.size=Pt(9)
ip=doc.add_paragraph(); ip.alignment=WD_ALIGN_PARAGRAPH.CENTER; ip.add_run().add_picture(str(cap/'REAL_04_CMD_RuntimeEvidence.png'),width=Inches(6.1)); p._p.addnext(ip._p)
doc.save(out); chk=Document(out); n=sum(1 for p in chk.paragraphs if p._p.xpath('.//w:drawing')); assert n>=8,n
print('SAVED',out); print('IMAGE_COUNT',n)
'@
$file='C:\Temp\assemble_aop_real_report.py'; Set-Content -Path $file -Value $py -Encoding UTF8; python $file
