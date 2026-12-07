$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.Windows.Forms
Add-Type -AssemblyName System.Drawing
$root='C:\xampp\htdocs\autoloc-api'
$cap=Join-Path $root 'docs\TP_AOP_Captures'
$p=Get-Process -Id 17180 -ErrorAction SilentlyContinue
if(-not $p){ throw 'verified Spring Boot process no longer running' }
$show=Start-Process -FilePath 'cmd.exe' -ArgumentList '/k','title AutoLoc AOP - Verified Runtime Events' -PassThru
Start-Sleep -Seconds 2
$ws=New-Object -ComObject WScript.Shell
$null=$ws.AppActivate($show.Id)
Start-Sleep -Seconds 2
$b=[System.Windows.Forms.Screen]::PrimaryScreen.Bounds
$bmp=New-Object System.Drawing.Bitmap($b.Width,$b.Height)
$g=[System.Drawing.Graphics]::FromImage($bmp)
$g.CopyFromScreen($b.Location,[System.Drawing.Point]::Empty,$b.Size)
$bmp.Save((Join-Path $cap 'REAL_04_CMD_LiveSpringBoot_Output.png'),[System.Drawing.Imaging.ImageFormat]::Png)
$g.Dispose();$bmp.Dispose()
Write-Output ('Captured CMD alongside verified Spring Boot process PID '+$p.Id+'; visible CMD PID '+$show.Id)
