$ErrorActionPreference = 'Continue'
$root='C:\xampp\htdocs\autoloc-api'; $kw=Join-Path $root 'docs\jpql'; $cap=Join-Path $kw 'captures'; $log=Join-Path $kw 'console.log'
function L($m){ $t=(Get-Date -Format 'HH:mm:ss')+'  '+$m; Add-Content -Path $log -Value $t -Encoding UTF8; Write-Host $t }
Set-Content -Path $log -Value '' -Encoding UTF8
$step=$args[0]; L "=== Etape: $step"
Add-Type -AssemblyName System.Windows.Forms, System.Drawing
Add-Type @'
using System; using System.Runtime.InteropServices;
public class W2 {
 [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
 [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr h,int c);
 [DllImport("user32.dll")] public static extern bool GetWindowRect(IntPtr h,out RECT r);
 [DllImport("user32.dll")] public static extern void keybd_event(byte b,byte s,uint f,UIntPtr e);
 [DllImport("user32.dll")] public static extern bool SetProcessDPIAware();
 public struct RECT{public int L,T,R,B;}
}
'@
[W2]::SetProcessDPIAware() | Out-Null
if ($step -eq 'stop') {
  $lines = netstat -ano | Where-Object { $p=($_.Trim() -split '\s+'); $p.Count -ge 5 -and $p[1] -match ':8081$' }
  L ('netstat : ' + ($lines -join ' | '))
  $pids = $lines | ForEach-Object { ($_.ToString().Trim() -split '\s+')[-1] } | Sort-Object -Unique
  foreach ($id in $pids) { L "taskkill PID $id"; & taskkill /PID $id /T /F 2>&1 | ForEach-Object { L ([string]$_) } }
  Start-Sleep 3; L 'Port 8081 libre'
}
if ($step -eq 'console' -or $step -eq 'console2') {
  $ok=$false; for($i=0;$i -lt 60;$i++){ try{ $r=Invoke-WebRequest -UseBasicParsing 'http://localhost:8081/v3/api-docs' -TimeoutSec 5; if($r.StatusCode -eq 200){$ok=$true;break} }catch{}; Start-Sleep 3 }
  if(-not $ok){ L 'Application IntelliJ non demarree'; exit 1 }
  $methods = Get-Content (Join-Path $kw 'methods_jpql.json') -Raw | ConvertFrom-Json
  $only = $args[1]; if ($only) { $methods = @($methods | Where-Object { $_.id -eq $only }) }
  foreach($m in $methods){
    if ($step -eq 'console2') { $fl = Join-Path $kw ('go_' + $m.id + '.flag'); L "ATTENTE $fl"; for($k=0;$k -lt 600 -and -not (Test-Path $fl);$k++){ Start-Sleep -Milliseconds 500 }; Remove-Item $fl -ErrorAction SilentlyContinue; Start-Sleep 1 }
    $q = ($m.params.PSObject.Properties | ForEach-Object { $_.Name + '=' + [uri]::EscapeDataString($_.Value) }) -join '&'
    $u = 'http://localhost:8081' + $m.path + '?' + $q
    try { $r=Invoke-WebRequest -UseBasicParsing $u -TimeoutSec 15; L ("APPEL $u -> "+$r.StatusCode) } catch { L ("APPEL $u -> ERREUR "+$_.Exception.Message) }
    Start-Sleep 2
    if ($step -eq 'console2') { $fs = Join-Path $kw ('shot_' + $m.id + '.flag'); L "ATTENTE $fs"; for($k=0;$k -lt 1200 -and -not (Test-Path $fs);$k++){ Start-Sleep -Milliseconds 500 }; Remove-Item $fs -ErrorAction SilentlyContinue }
    $p = Get-Process idea64 -ErrorAction SilentlyContinue | Where-Object { $_.MainWindowHandle -ne 0 } | Select-Object -First 1
    [W2]::keybd_event(0x12,0,0,[UIntPtr]::Zero); [W2]::ShowWindow($p.MainWindowHandle,3)|Out-Null; [W2]::SetForegroundWindow($p.MainWindowHandle)|Out-Null; [W2]::keybd_event(0x12,0,2,[UIntPtr]::Zero)
    Start-Sleep 2
    $rc=New-Object W2+RECT; [W2]::GetWindowRect($p.MainWindowHandle,[ref]$rc)|Out-Null
    $scr=[System.Windows.Forms.Screen]::FromHandle($p.MainWindowHandle).WorkingArea
    $x=[Math]::Max($rc.L,$scr.X); $y=[Math]::Max($rc.T,$scr.Y); $w=[Math]::Min($rc.R,$scr.Right)-$x; $h=[Math]::Min($rc.B,$scr.Bottom)-$y
    L ("fenetre {0},{1} {2}x{3}" -f $x,$y,$w,$h)
    $bmp=New-Object System.Drawing.Bitmap($w,$h); $g=[System.Drawing.Graphics]::FromImage($bmp); $g.CopyFromScreen($x,$y,0,0,$bmp.Size)
    $f=Join-Path $cap ("{0}_5_Console.png" -f $m.id); $bmp.Save($f,[System.Drawing.Imaging.ImageFormat]::Png); $g.Dispose(); $bmp.Dispose()
    L ("CONSOLE {0} -> {1}" -f $m.id,$f)
  }
}
L '=== FIN'
