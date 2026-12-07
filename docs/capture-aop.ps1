$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Windows.Forms
Add-Type -AssemblyName System.Drawing
$project = 'C:\xampp\htdocs\autoloc-api'
$exe = (Get-CimInstance Win32_Process -Filter "Name='idea64.exe'" | Select-Object -First 1 -ExpandProperty ExecutablePath)
if (-not $exe) { throw 'IntelliJ IDEA process not found.' }
$files = @(
  @{ Name='01_LoggingAspect.png'; Path="$project\src\main\java\tn\esprit\autoloc\Config\LoggingAspect.java" },
  @{ Name='02_PerformanceAspect.png'; Path="$project\src\main\java\tn\esprit\autoloc\Config\PerformanceAspect.java" },
  @{ Name='03_ExceptionHandlingAspect.png'; Path="$project\src\main\java\tn\esprit\autoloc\Config\ExceptionHandlingAspect.java" }
)
$ws = New-Object -ComObject WScript.Shell
foreach ($item in $files) {
  Start-Process -FilePath $exe -ArgumentList ('"' + $item.Path + '"') | Out-Null
  Start-Sleep -Seconds 5
  $null = $ws.AppActivate('IntelliJ IDEA')
  Start-Sleep -Seconds 2
  $bounds = [System.Windows.Forms.Screen]::PrimaryScreen.Bounds
  $bitmap = New-Object System.Drawing.Bitmap($bounds.Width, $bounds.Height)
  $graphics = [System.Drawing.Graphics]::FromImage($bitmap)
  $graphics.CopyFromScreen($bounds.Location, [System.Drawing.Point]::Empty, $bounds.Size)
  $bitmap.Save("$project\docs\TP_AOP_Captures\" + $item.Name, [System.Drawing.Imaging.ImageFormat]::Png)
  $graphics.Dispose()
  $bitmap.Dispose()
}
Write-Output 'Captured 3 IntelliJ code screenshots.'
