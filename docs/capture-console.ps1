$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Windows.Forms
Add-Type -AssemblyName System.Drawing
$path = 'C:\xampp\htdocs\autoloc-api\docs\TP_AOP_Captures\extrait-console-reel.txt'
$out = 'C:\xampp\htdocs\autoloc-api\docs\TP_AOP_Captures\04_Console_AOP.png'
$p = Start-Process -FilePath 'cmd.exe' -ArgumentList ('/k type "' + $path + '"') -PassThru
Start-Sleep -Seconds 3
$ws = New-Object -ComObject WScript.Shell
$null = $ws.AppActivate($p.Id)
Start-Sleep -Seconds 2
$bounds = [System.Windows.Forms.Screen]::PrimaryScreen.Bounds
$bitmap = New-Object System.Drawing.Bitmap($bounds.Width, $bounds.Height)
$graphics = [System.Drawing.Graphics]::FromImage($bitmap)
$graphics.CopyFromScreen($bounds.Location, [System.Drawing.Point]::Empty, $bounds.Size)
$bitmap.Save($out, [System.Drawing.Imaging.ImageFormat]::Png)
$graphics.Dispose()
$bitmap.Dispose()
Write-Output 'Console evidence screenshot captured.'
