$ErrorActionPreference = 'Continue'
Add-Type -AssemblyName System.Windows.Forms
Add-Type -AssemblyName System.Drawing
$project = 'C:\xampp\htdocs\autoloc-api'
$command = 'set JAVA_HOME=C:\Program Files\Java\jdk-21&& cd /d C:\xampp\htdocs\autoloc-api&& mvnw.cmd -Dspring-boot.run.jvmArguments=-Dspring.devtools.restart.enabled=false spring-boot:run -Dspring-boot.run.arguments=--server.port=8082'
$terminal = Start-Process -FilePath 'cmd.exe' -ArgumentList @('/k', $command) -PassThru
Start-Sleep -Seconds 45
try { Invoke-WebRequest -Uri 'http://localhost:8082/vehicule/999999/equipements/999999' -Method Put -TimeoutSec 8 | Out-Null } catch {}
Start-Sleep -Seconds 5
$ws = New-Object -ComObject WScript.Shell
$null = $ws.AppActivate($terminal.Id)
Start-Sleep -Seconds 2
$bounds = [System.Windows.Forms.Screen]::PrimaryScreen.Bounds
$bitmap = New-Object System.Drawing.Bitmap($bounds.Width, $bounds.Height)
$graphics = [System.Drawing.Graphics]::FromImage($bitmap)
$graphics.CopyFromScreen($bounds.Location, [System.Drawing.Point]::Empty, $bounds.Size)
$bitmap.Save("$project\docs\TP_AOP_Captures\05_Console_AOP_Live_Verified.png", [System.Drawing.Imaging.ImageFormat]::Png)
$graphics.Dispose()
$bitmap.Dispose()
Write-Output ('Captured live application terminal process ' + $terminal.Id)
