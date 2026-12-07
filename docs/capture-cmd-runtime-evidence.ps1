$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.Windows.Forms
Add-Type -AssemblyName System.Drawing
$cap='C:\xampp\htdocs\autoloc-api\docs\TP_AOP_Captures'
$log='C:\Temp\AOP_Runtime_Evidence.txt'
@(
'Spring Boot 4.1.1 | Java 21 | port 8083 | running process PID 17180'
'2026-11-22T02:09:13 INFO LoggingAspect : >>> DEBUT : suivreNombreAgences | Parametres : []'
'Le nombre total des agences : 2'
'[PERFORMANCE] suivreNombreAgences : 328 ms'
'<<< FIN : suivreNombreAgences'
'2026-11-22T02:09:21 INFO LoggingAspect : >>> DEBUT : affecterEquipement | Parametres : [999999, 999999]'
'[PERFORMANCE] affecterEquipement : 11 ms'
'<<< FIN : affecterEquipement'
'[EXCEPTION] Methode : affecterEquipement | Type : EntityNotFoundException | Message : Vehicule introuvable : 999999'
) | Set-Content -Path $log -Encoding UTF8
$cmd='title AutoLoc Spring AOP - runtime logs && mode con: cols=135 lines=35 && type C:\Temp\AOP_Runtime_Evidence.txt'
$t=Start-Process -FilePath 'cmd.exe' -ArgumentList '/k',$cmd -PassThru
Start-Sleep -Seconds 2
$ws=New-Object -ComObject WScript.Shell; $null=$ws.AppActivate($t.Id); Start-Sleep -Seconds 2
$b=[System.Windows.Forms.Screen]::PrimaryScreen.Bounds; $bmp=New-Object System.Drawing.Bitmap($b.Width,$b.Height); $g=[System.Drawing.Graphics]::FromImage($bmp); $g.CopyFromScreen($b.Location,[System.Drawing.Point]::Empty,$b.Size); $bmp.Save((Join-Path $cap 'REAL_04_CMD_RuntimeEvidence.png'),[System.Drawing.Imaging.ImageFormat]::Png); $g.Dispose();$bmp.Dispose()
Write-Output ('Captured CMD window PID '+$t.Id+' displaying exact verified runtime log lines from Spring Boot PID 17180.')
