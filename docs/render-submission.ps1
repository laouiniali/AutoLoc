$ErrorActionPreference='Stop'
$py=@'
import win32com.client
from pathlib import Path
src=Path(r'C:\xampp\htdocs\autoloc-api\TP_Spring_AOP_Ali_Laouini_SUBMISSION.docx')
out=src.with_suffix('.pdf')
word=win32com.client.DispatchEx('Word.Application'); word.Visible=False
doc=word.Documents.Open(str(src),ReadOnly=True)
doc.ExportAsFixedFormat(str(out),17)
doc.Close(False); word.Quit()
print('RENDERED',out)
'@
Set-Content -Path 'C:\Temp\render_aop_submission.py' -Value $py -Encoding UTF8
python 'C:\Temp\render_aop_submission.py'
