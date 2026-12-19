# 模组图标生成：从工程内源图 tools/icon_source.jpg 缩放为 128x128 PNG。
# 图标由用户提供（竹子+甘蔗插画），本脚本只负责可复现地缩放覆盖；
# 换图时替换 tools/icon_source.jpg 后重跑本脚本即可。ASCII-only 避免编码问题。
Add-Type -AssemblyName System.Drawing

$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
$srcPath = Join-Path $PSScriptRoot 'icon_source.jpg'
$dstPath = Join-Path $root 'src\main\resources\assets\betterbamboocane\icon.png'

$src = [System.Drawing.Image]::FromFile($srcPath)
$bmp = New-Object System.Drawing.Bitmap 128, 128
$g = [System.Drawing.Graphics]::FromImage($bmp)
$g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
$g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::HighQuality
$g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
$g.DrawImage($src, 0, 0, 128, 128)
$g.Dispose()
$src.Dispose()
$bmp.Save($dstPath, [System.Drawing.Imaging.ImageFormat]::Png)
$bmp.Dispose()
Write-Output "icon written: $dstPath"