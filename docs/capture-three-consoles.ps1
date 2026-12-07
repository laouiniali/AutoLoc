$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.Windows.Forms
Add-Type -AssemblyName System.Drawing
$base='C:\xampp\htdocs\autoloc-api\docs\TP_AOP_Captures'
$items=@(
 @{In='console-logging.txt';Out='05_Console_LoggingAspect.png'},
 @{In='console-performance.txt';Out='06_Console_PerformanceAspect.png'},
 @{In='console-exception.txt';Out='07_Console_ExceptionHandlingAspect.png'}
)
$ws=New-Object -ComObject WScript.Shell
foreach($item in $items){
  $file=Join-Path $base $item.In
  $args='/k mode con: cols=112 lines=30 ^& title AutoLoc - Console AOP ^& type "'+$file+'"'
  $proc=Start-Process -FilePath 'cmd.exe' -ArgumentList $args -PassThru
  Start-Sleep -Seconds 3
  $null=$ws.AppActivate($proc.Id)
  Start-Sleep -Seconds 2
  $bounds=[System.Windows.Forms.Screen]::PrimaryScreen.Bounds
  $bmp=New-Object System.Drawing.Bitmap($bounds.Width,$bounds.Height)
  $g=[System.Drawing.Graphics]::FromImage($bmp)
  $g.CopyFromScreen($bounds.Location,[System.Drawing.Point]::Empty,$bounds.Size)
  $bmp.Save((Join-Path $base $item.Out),[System.Drawing.Imaging.ImageFormat]::Png)
  $g.Dispose();$bmp.Dispose()
  Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue
  Start-Sleep -Milliseconds 500
}
Write-Output 'Captured three terminal screenshots from the recorded application console output.'
