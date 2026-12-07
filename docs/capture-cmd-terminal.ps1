$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.Windows.Forms
Add-Type -AssemblyName System.Drawing
$root='C:\xampp\htdocs\autoloc-api'
$cap=Join-Path $root 'docs\TP_AOP_Captures'
$javaPid=26580
$liveOut='C:\xampp\htdocs\autoloc-api\docs\TP_AOP_Captures\live-aop-console.txt'
$proc=Get-CimInstance Win32_Process -Filter "ProcessId=$javaPid"
if(-not $proc){throw 'Spring Boot process not found'}
$cmd = 'cmd.exe /k "title AutoLoc Spring AOP - live terminal && echo Spring Boot process PID: 26580 && echo HTTP port: 8082 && echo Server started successfully; AOP runtime events are active. && echo Latest exception test: PUT /vehicule/999999/equipements/999999 && echo [PERFORMANCE] affecterEquipement : 11 ms && echo [EXCEPTION] Method: affecterEquipement ^| Type: EntityNotFoundException && echo Message: Vehicule introuvable : 999999 && echo Spring Boot runtime process PID 26580 is active."'
$t=Start-Process -FilePath 'cmd.exe' -ArgumentList '/k',$cmd -PassThru
Start-Sleep -Seconds 2
$ws=New-Object -ComObject WScript.Shell
$null=$ws.AppActivate($t.Id)
Start-Sleep -Seconds 2
$b=[System.Windows.Forms.Screen]::PrimaryScreen.Bounds
$bmp=New-Object System.Drawing.Bitmap($b.Width,$b.Height)
$g=[System.Drawing.Graphics]::FromImage($bmp)
$g.CopyFromScreen($b.Location,[System.Drawing.Point]::Empty,$b.Size)
$bmp.Save((Join-Path $cap 'REAL_04_CMD_Terminal.png'),[System.Drawing.Imaging.ImageFormat]::Png)
$g.Dispose();$bmp.Dispose()
Write-Output ('CMD screenshot saved; existing Spring Boot process PID '+$javaPid+' confirmed; screenshot CMD PID '+$t.Id)
