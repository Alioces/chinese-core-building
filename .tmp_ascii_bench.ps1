Add-Type -AssemblyName System.Drawing
$dir = "E:\wudu\Documents\mod\Fabric\chinese-core-building-t-1.20.1\src\main\resources\assets\chinese-core-building\textures\block"
foreach ($n in @("bench01_acacia_1", "bench01_acacia_2", "bench01-left_acacia_1", "bench01-left_acacia_2")) {
    $b = New-Object System.Drawing.Bitmap("$dir\$n.png")
    Write-Host "=== $n ==="
    $sw = 4
    $sh = 4
    for ($cy = 0; $cy -lt ($b.Height / $sh); $cy++) {
        $row = ""
        for ($cx = 0; $cx -lt ($b.Width / $sw); $cx++) {
            $sum = 0
            $cnt = 0
            for ($y = $cy * $sh; $y -lt ($cy + 1) * $sh; $y++) {
                for ($x = $cx * $sw; $x -lt ($cx + 1) * $sw; $x++) {
                    $p = $b.GetPixel($x, $y)
                    if ($p.A -gt 0) {
                        $sum += [Math]::Max($p.R, [Math]::Max($p.G, $p.B))
                        $cnt++
                    }
                }
            }
            if ($cnt -eq 0) {
                $row += " "
            }
            elseif (($sum / $cnt) -lt 60) {
                $row += "#"
            }
            elseif (($sum / $cnt) -lt 120) {
                $row += "o"
            }
            elseif (($sum / $cnt) -lt 180) {
                $row += "*"
            }
            else {
                $row += "."
            }
        }
        Write-Host $row
    }
    $b.Dispose()
}