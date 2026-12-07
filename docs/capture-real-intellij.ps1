$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.Windows.Forms
Add-Type -AssemblyName System.Drawing
$root='C:\xampp\htdocs\autoloc-api'
$cap=Join-Path $root 'docs\TP_AOP_Captures'
$null=New-Item -ItemType Directory -Force -Path $cap
$exe=(Get-CimInstance Win32_Process -Filter "Name='idea64.exe'" | Select-Object -First 1 -ExpandProperty ExecutablePath)
if(-not $exe){ throw 'IntelliJ IDEA is not running.' }
$items=@(
 @{Name='REAL_01_LoggingAspect.png'; File="$root\src\main\java\tn\esprit\autoloc\Config\LoggingAspect.java"},
 @{Name='REAL_02_PerformanceAspect.png'; File="$root\src\main\java\tn\esprit\autoloc\Config\PerformanceAspect.java"},
 @{Name='REAL_03_ExceptionHandlingAspect.png'; File="$root\src\main\java\tn\esprit\autoloc\Config\ExceptionHandlingAspect.java"}
)
$ws=New-Object -ComObject WScript.Shell
foreach($it in $items){
 Start-Process -FilePath $exe -ArgumentList ('"' + $it.File + '"') | Out-Null
 Start-Sleep -Seconds 5
 $null=$ws.AppActivate('IntelliJ IDEA')
 Start-Sleep -Seconds 2
 $b=[System.Windows.Forms.Screen]::PrimaryScreen.Bounds
 $bmp=New-Object System.Drawing.Bitmap($b.Width,$b.Height)
 $g=[System.Drawing.Graphics]::FromImage($bmp)
 $g.CopyFromScreen($b.Location,[System.Drawing.Point]::Empty,$b.Size)
 $bmp.Save((Join-Path $cap $it.Name),[System.Drawing.Imaging.ImageFormat]::Png)
 $g.Dispose(); $bmp.Dispose()
}
Write-Output 'Native IntelliJ captures saved.'
