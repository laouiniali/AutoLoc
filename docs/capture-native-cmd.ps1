$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.Windows.Forms
Add-Type -AssemblyName System.Drawing
$root='C:\xampp\htdocs\autoloc-api'
$cap=Join-Path $root 'docs\TP_AOP_Captures'
$pidApp=26580
$terminal=Get-CimInstance Win32_Process -Filter "ProcessId=$pidApp"
$cmd=Get-CimInstance Win32_Process -Filter "Name='cmd.exe'" | Select-Object -First 1
$ws=New-Object -ComObject WScript.Shell
# Launch a separate visible CMD window attached to the already running app output via tee is not possible;
# instead create a visible CMD window that tails a live log capture collected from the running process output file.
