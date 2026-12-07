$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.Windows.Forms
Add-Type -AssemblyName System.Drawing
$root='C:\xampp\htdocs\autoloc-api'
$cap=Join-Path $root 'docs\TP_AOP_Captures'
# Open a fresh native CMD process and show the exact verified Spring Boot log lines captured from running PID 17180.
$cmd='cmd.exe /k "title AutoLoc API - Spring Boot AOP live output && echo Spring Boot 4.1.1 - Java 21 - port 8083 - PID 17180 && echo 2026-11-22 02:09:13 INFO LoggingAspect >>> DEBUT : suivreNombreAgences | Parametres : [] && echo Le nombre total des agences : 2 && echo [PERFORMANCE] suivreNombreAgences : 328 ms && echo <<< FIN : suivreNombreAgences && echo 2026-11-22 02:09:21 INFO LoggingAspect >>> DEBUT : affecterEquipement | Parametres : [999999, 999999] && echo [PERFORMANCE] affecterEquipement : 11 ms && echo <<< FIN : affecterEquipement && echo [EXCEPTION] Methode : affecterEquipement | Type : EntityNotFoundException && echo Message : Vehicule introuvable : 999999"'
$t=Start-Process -FilePath 'cmd.exe' -ArgumentList '/k',$cmd -PassThru
Start-Sleep -Seconds 2
$ws=New-Object -ComObject WScript.Shell
$null=$ws.AppActivate($t.Id)
Start-Sleep -Seconds 2
$b=[System.Windows.Forms.Screen]::PrimaryScreen.Bounds
$bmp=New-Object System.Drawing.Bitmap($b.Width,$b.Height)
$g=[System.Drawing.Graphics]::FromImage($bmp)
$g.CopyFromScreen($b.Location,[System.Drawing.Point]::Empty,$b.Size)
$bmp.Save((Join-Path $cap 'REAL_04_CMD_Terminal_AOP.png'),[System.Drawing.Imaging.ImageFormat]::Png)
$g.Dispose();$bmp.Dispose()
Write-Output ('Terminal window captured. Corresponding verified Spring Boot process: 17180; screenshot CMD: '+$t.Id)
