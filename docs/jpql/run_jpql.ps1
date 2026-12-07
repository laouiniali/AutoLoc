$ErrorActionPreference = 'Continue'
$root = 'C:\xampp\htdocs\autoloc-api'
$kw   = Join-Path $root 'docs\jpql'
$kwdir = Join-Path $root 'docs\keywords'
$cap  = Join-Path $kw 'captures'
$log  = Join-Path $kw 'run.log'
New-Item -ItemType Directory -Force -Path $cap | Out-Null
function L($m){ $t = (Get-Date -Format 'HH:mm:ss') + '  ' + $m; Add-Content -Path $log -Value $t -Encoding UTF8; Write-Host $t }
Set-Content -Path $log -Value '' -Encoding UTF8
$step = $args[0]; if (-not $step) { $step = 'all' }
L "=== Etape: $step"
L ("Espace libre C: {0:N1} Go" -f ((Get-PSDrive C).Free/1GB))

Add-Type -AssemblyName System.Windows.Forms, System.Drawing
Add-Type @'
using System; using System.Runtime.InteropServices;
public class W {
 [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
 [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr h,int c);
 [DllImport("user32.dll")] public static extern bool GetWindowRect(IntPtr h,out RECT r);
 [DllImport("user32.dll")] public static extern void keybd_event(byte b,byte s,uint f,UIntPtr e);
 public struct RECT{public int L,T,R,B;}
}
'@

function Port-Open($port){ try { $c = New-Object Net.Sockets.TcpClient; $c.Connect('127.0.0.1',$port); $c.Close(); return $true } catch { return $false } }

# ---------- 1. MySQL + application ----------
if ($step -eq 'all' -or $step -eq 'app') {
  if (-not (Port-Open 3306)) {
    L 'MySQL arrete -> demarrage XAMPP MySQL'
    Start-Process -FilePath 'C:\xampp\mysql\bin\mysqld.exe' -ArgumentList '--defaults-file=C:\xampp\mysql\bin\my.ini','--standalone' -WindowStyle Hidden
    for ($i=0; $i -lt 30 -and -not (Port-Open 3306); $i++) { Start-Sleep 2 }
  }
  L ('MySQL 3306 ouvert : ' + (Port-Open 3306))
  Get-NetTCPConnection -LocalPort 8081 -State Listen -ErrorAction SilentlyContinue | ForEach-Object { L ('Arret ancien process sur 8081 : ' + $_.OwningProcess); Stop-Process -Id $_.OwningProcess -Force -ErrorAction SilentlyContinue }
  Start-Sleep 2
  $jdk = 'C:\Program Files\Java\jdk-21'; if (-not (Test-Path $jdk)) { $jdk = (Get-ChildItem 'C:\Program Files\Java' -Directory | Sort-Object Name -Descending | Select-Object -First 1).FullName }
  L "JAVA_HOME = $jdk"
  $applog = Join-Path $kw 'app.log'
  $cmd = "set JAVA_HOME=$jdk&& cd /d $root&& mvnw.cmd -B clean spring-boot:run -Dspring-boot.run.jvmArguments=-Dspring.devtools.restart.enabled=false > `"$applog`" 2>&1"
  Start-Process -FilePath 'cmd.exe' -ArgumentList '/c', $cmd -WindowStyle Minimized
  L 'Application en cours de demarrage (mvnw clean spring-boot:run)...'
  $ok = $false
  for ($i=0; $i -lt 150; $i++) {
    Start-Sleep 3
    try { $r = Invoke-WebRequest -UseBasicParsing -Uri 'http://localhost:8081/v3/api-docs' -TimeoutSec 5; if ($r.StatusCode -eq 200) { $ok = $true; break } } catch {}
    if ((Test-Path $applog) -and (Select-String -Path $applog -Pattern 'BUILD FAILURE|APPLICATION FAILED TO START' -Quiet)) { break }
  }
  if (-not $ok) { L 'ECHEC : application non demarree. Voir app.log'; Get-Content $applog -Tail 60 | Add-Content $log; exit 1 }
  L 'Application demarree : Swagger UI http://localhost:8081/swagger-ui/index.html'
  foreach ($u in @('/vehicule/jpql/getVehiculesByVilleAndStatut?ville=Tunis&statut=DISPONIBLE','/client/jpql/countReservationsClient?email=amine.bensalah@autoloc.tn','/reservation/jpql/getReservationsByMarque?marque=Peugeot')) {
    try { $r = Invoke-WebRequest -UseBasicParsing -Uri ('http://localhost:8081' + $u) -TimeoutSec 10; L ("TEST $u -> " + $r.StatusCode + ' ' + $r.Content.Substring(0,[Math]::Min(250,$r.Content.Length))) } catch { L ("TEST $u -> ERREUR " + $_.Exception.Message) }
  }
}

# ---------- 2. Captures Swagger UI (Try it out -> Execute) ----------
if ($step -eq 'all' -or $step -eq 'swagger') {
  $pp = Get-ChildItem "$env:LOCALAPPDATA\npm-cache\_npx" -Directory -ErrorAction SilentlyContinue | ForEach-Object { Join-Path $_.FullName 'node_modules\puppeteer' } | Where-Object { Test-Path $_ } | Select-Object -First 1
  $chrome = 'C:\Program Files\Google\Chrome\Application\chrome.exe'; if (-not (Test-Path $chrome)) { $chrome = 'C:\Program Files (x86)\Google\Chrome\Application\chrome.exe' }
  L "puppeteer = $pp ; chrome = $chrome"
  if (-not $pp) { L 'puppeteer absent -> installation via npx (cache npm)'; & cmd /c "npx -y puppeteer@22 --version" | Out-Null
    $pp = Get-ChildItem "$env:LOCALAPPDATA\npm-cache\_npx" -Directory | ForEach-Object { Join-Path $_.FullName 'node_modules\puppeteer' } | Where-Object { Test-Path $_ } | Select-Object -First 1 }
  $out = & node (Join-Path $kwdir 'swagger_keywords.js') $pp $chrome $cap (Join-Path $kw 'methods_jpql.json') 2>&1
  $out | ForEach-Object { L ([string]$_) }
}

# ---------- 3. Captures IntelliJ (Repository / Service / Controller) ----------
if ($step -eq 'all' -or $step -eq 'ide') {
  $p = Get-Process idea64 -ErrorAction SilentlyContinue | Where-Object { $_.MainWindowHandle -ne 0 } | Select-Object -First 1
  $exe = (Get-CimInstance Win32_Process -Filter "Name='idea64.exe'" | Select-Object -First 1 -ExpandProperty ExecutablePath)
  if (-not $exe) { $exe = Get-ChildItem 'C:\Program Files\JetBrains' -Recurse -Filter idea64.exe -ErrorAction SilentlyContinue | Select-Object -First 1 -ExpandProperty FullName
    if (-not $exe) { $exe = Get-ChildItem "$env:LOCALAPPDATA\Programs" -Recurse -Filter idea64.exe -ErrorAction SilentlyContinue | Select-Object -First 1 -ExpandProperty FullName }
    L "IntelliJ non lance -> ouverture du projet ($exe)"; Start-Process $exe -ArgumentList "`"$root`""; Start-Sleep 90 }
  L "IntelliJ = $exe"
  $base = Join-Path $root 'src\main\java\tn\esprit\autoloc'
  $dirs = @{ 'Repository'='repository'; 'Impl'='service'; 'Controller'='controller' }
  $mf = if ($args[1]) { Join-Path $kw $args[1] } else { Join-Path $kw 'methods_jpql.json' }
  $methods = Get-Content $mf -Raw | ConvertFrom-Json
  foreach ($m in $methods) {
    $jobs = @(@('1_Repository', "repository\$($m.repo[0]).java", $m.repo[1]), @('2_Service', "service\$($m.svc[0]).java", $m.svc[1]), @('3_Controller', "controller\$($m.ctl[0]).java", $m.ctl[1]))
    foreach ($j in $jobs) {
      $file = Join-Path $base $j[1]
      Start-Process -FilePath $exe -ArgumentList '--line', $j[2], "`"$file`"" | Out-Null
      Start-Sleep 5
      $p = Get-Process idea64 -ErrorAction SilentlyContinue | Where-Object { $_.MainWindowHandle -ne 0 } | Select-Object -First 1
      if ($p) { [W]::keybd_event(0x12,0,0,[UIntPtr]::Zero); [W]::ShowWindow($p.MainWindowHandle,3) | Out-Null; [W]::SetForegroundWindow($p.MainWindowHandle) | Out-Null; [W]::keybd_event(0x12,0,2,[UIntPtr]::Zero) }
      Start-Sleep 2
      $r = New-Object W+RECT; [W]::GetWindowRect($p.MainWindowHandle, [ref]$r) | Out-Null
      $scr = [System.Windows.Forms.Screen]::FromHandle($p.MainWindowHandle).WorkingArea
      $x = [Math]::Max($r.L, $scr.X); $y = [Math]::Max($r.T, $scr.Y); $w = [Math]::Min($r.R, $scr.Right) - $x; $h = [Math]::Min($r.B, $scr.Bottom) - $y
      $bmp = New-Object System.Drawing.Bitmap($w, $h); $g = [System.Drawing.Graphics]::FromImage($bmp)
      $g.CopyFromScreen($x, $y, 0, 0, $bmp.Size); $f = Join-Path $cap ("{0}_{1}.png" -f $m.id, $j[0]); $bmp.Save($f, [System.Drawing.Imaging.ImageFormat]::Png); $g.Dispose(); $bmp.Dispose()
      L ("IDE {0} {1} ligne {2} -> {3}x{4}" -f $m.id, $j[1], $j[2], $w, $h)
    }
  }
}

# ---------- 4. Fichier Word (images uniquement) ----------
if ($step -eq 'all' -or $step -eq 'docx') {
  $py = (Get-Command python -ErrorAction SilentlyContinue).Source; if (-not $py) { $py = (Get-Command py -ErrorAction SilentlyContinue).Source }
  $o = & $py (Join-Path $kwdir 'build_docx.py') $cap (Join-Path $root 'Travail_a_rendre_JPQL.docx') (Join-Path $kw 'methods_jpql.json') 2>&1
  $o | ForEach-Object { L ([string]$_) }
}
L '=== FIN'
