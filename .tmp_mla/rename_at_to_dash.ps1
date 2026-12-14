# ============================================================
# 轻量级替换脚本：
#   1. 将 "-（制作中）设施 街道" 目录树中所有文件名里的 @ 替换为 -
#   2. 将该目录树中所有 JSON 文件 "textures" 对象内每个键值对的
#      值中的 @ 替换为 -（保持与重命名后的 PNG 纹理一致）
#
# 说明：
#   - 仅处理文件名，不含目录名
#   - 只修改 textures 对象的"值"，不触碰 elements 里的 "#xxx" 引用
#   - 使用 UTF-8（无 BOM）读写，并保留原始换行符（LF/CRLF）
# 用法：powershell -NoProfile -ExecutionPolicy Bypass -File rename_at_to_dash.ps1
# ============================================================

$ErrorActionPreference = 'Stop'

# 目标目录（项目根目录下的素材目录）
$rootDir = 'E:\wudu\Documents\mod\Fabric\chinese-core-building-t-1.20.1\-（制作中）设施 街道'
# UTF-8 无 BOM 编码器，写入时避免破坏 Minecraft JSON 解析
$utf8NoBom = New-Object System.Text.UTF8Encoding($false)

Write-Host "===== 第 1 步：重命名包含 @ 的文件 ====="
Get-ChildItem -Path $rootDir -Recurse -File | Where-Object { $_.Name -like '*@*' } | ForEach-Object {
    $newName = $_.Name.Replace('@', '-')
    $newPath = Join-Path $_.DirectoryName $newName
    if (Test-Path -LiteralPath $newPath) {
        throw "目标文件已存在，中止: $newPath"
    }
    Rename-Item -LiteralPath $_.FullName -NewName $newName
    Write-Host "  [重命名] $($_.Name)  ->  $newName"
}

Write-Host ""
Write-Host "===== 第 2 步：更新 JSON 文件 textures 的值 ====="
Get-ChildItem -Path $rootDir -Recurse -File -Filter *.json | ForEach-Object {
    $path = $_.FullName
    # 读取全文并按捕获组拆分，保留换行符原样
    $content = [System.IO.File]::ReadAllText($path, [System.Text.Encoding]::UTF8)
    $parts = [regex]::Split($content, "(`r`n|`n)")

    $inTextures = $false
    $newParts = foreach ($part in $parts) {
        # 换行符原样透传
        if ($part -eq "`r`n" -or $part -eq "`n") {
            $part
        }
        elseif ($inTextures) {
            # 遇到 textures 对象的结束行（如 "	},"），先判定退出再透传
            if ($part -match '^\s*\}\s*,?\s*$') {
                $inTextures = $false
                $part
            }
            else {
                # 仅替换 ": "xxx" 形式的值部分中的 @
                [regex]::Replace($part, '(":\s*")([^"]*)(")',
                    { param($m) $m.Groups[1].Value + $m.Groups[2].Value.Replace('@', '-') + $m.Groups[3].Value })
            }
        }
        elseif ($part -match '^\s*"textures"\s*:\s*\{') {
            # 进入 textures 对象
            $inTextures = $true
            $part
        }
        else {
            $part
        }
    }

    $newText = -join $newParts
    if ($newText -ne $content) {
        [System.IO.File]::WriteAllText($path, $newText, $utf8NoBom)
        Write-Host "  [已更新] $($_.FullName)"
    }
    else {
        Write-Host "  [未变]  $($_.FullName)"
    }
}

Write-Host ""
Write-Host "===== 替换完成 ====="