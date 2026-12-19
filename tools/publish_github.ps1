# Build a multi-branch git repo from the branch folders and push it to GitHub.
# ASCII-only source: all Chinese text is read from docs/github/*.md (UTF-8).
# Usage: pwsh -File tools/publish_github.ps1 -RemoteUrl <url> [-DryRun]

param(
    [string]$RemoteUrl = '',
    [switch]$DryRun
)

$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
$stage = Join-Path $root 'build\_gitpub'
$utf8 = New-Object System.Text.UTF8Encoding($false)

function Read-Utf8([string]$path) {
    return [System.IO.File]::ReadAllText($path, [System.Text.Encoding]::UTF8)
}

function Write-Utf8([string]$path, [string]$text) {
    $dir = Split-Path $path -Parent
    if (-not (Test-Path $dir)) { New-Item -ItemType Directory -Force $dir | Out-Null }
    [System.IO.File]::WriteAllText($path, $text, $utf8)
}

function Copy-Tree([string]$from, [string]$to, [string[]]$excludeDirs) {
    if (-not (Test-Path $from)) { return }
    Get-ChildItem $from -Force | ForEach-Object {
        if ($excludeDirs -contains $_.Name) { return }
        $target = Join-Path $to $_.Name
        if ($_.PSIsContainer) {
            Copy-Tree $_.FullName $target $excludeDirs
        } else {
            $dir = Split-Path $target -Parent
            if (-not (Test-Path $dir)) { New-Item -ItemType Directory -Force $dir | Out-Null }
            Copy-Item $_.FullName $target -Force
        }
    }
}

# --- branch definitions -------------------------------------------------
$fabricExclude = @('build', '.gradle', 'run', 'backups', '_probe', '_skills_extracted', 'libs')
$neoExclude = @('build', '.gradle', 'run', 'backups', '_probe', '_skills_extracted')
# The root project IS the 26.3-fabric branch, so it also contains the sibling
# branch folders and local-only notes; those must not leak into this branch.
$rootExtraExclude = @('26.4-Fabric', '26.3-NeoForge', '26.4-NeoForge', '1.21.1-NeoForge', '26.4.1-Fabric', '26.4.1-NeoForge', 'docs\github')

$branches = @(
    @{ Name = '26.3-fabric';    Kind = 'fabric';   Src = '.';                  Mc = '26.3';   Api = '0.166.2+26.3'; Java = '25'; ModMenu = '21.0.0'
       LoomNote = 'Loom 1.18.4 + Gradle 9.7.x。' },
    @{ Name = '26.4-fabric';    Kind = 'fabric';   Src = '26.4-Fabric';       Mc = '26.4';   Api = '0.169.2+26.4'; Java = '25'; ModMenu = '21.0.0'
       LoomNote = 'Loom 1.19.7 + Gradle 9.8.x（Loom 1.18.x 解析 26.4 的 LWJGL 版本号会抛 NumberFormatException）。' },
    @{ Name = '26.3-neoforge';  Kind = 'neoforge'; Src = '26.3-NeoForge';     Mc = '26.3';   Neo = '26.3.0.67-beta'; Java = '25'
       BreakEvent = 'net.neoforged.neoforge.event.level.block.BreakBlockEvent' },
    @{ Name = '26.4-neoforge';  Kind = 'neoforge'; Src = '26.4-NeoForge';     Mc = '26.4';   Neo = '26.4.0.0-beta'; Java = '25'
       BreakEvent = 'net.neoforged.neoforge.event.level.block.BreakBlockEvent' },
    @{ Name = '1.21.1-neoforge'; Kind = 'neoforge'; Src = '1.21.1-NeoForge';  Mc = '1.21.1'; Neo = '21.1.266'; Java = '21'
       BreakEvent = 'net.neoforged.neoforge.event.level.BlockEvent.BreakEvent' },
    @{ Name = '26.4.1-fabric'; Kind = 'fabric'; Src = '26.4.1-Fabric'; Mc = '26.4.1'; Api = '0.170.0+26.4.1'; Java = '25'; ModMenu = '21.0.0'
       LoomNote = 'Loom 1.20.1 + Gradle 9.9.x（fabric-api 0.170.0 要求 Loom 1.20.1；loom 1.18.x 解析 26.4 的 LWJGL 版本号会抛 NumberFormatException）。' },
    @{ Name = '26.4.1-neoforge'; Kind = 'neoforge'; Src = '26.4.1-NeoForge'; Mc = '26.4.1'; Neo = '26.4.1.3-beta'; Java = '25'
       BreakEvent = 'net.neoforged.neoforge.event.level.BlockEvent.BreakEvent' }
)

$readmeMain = Read-Utf8 (Join-Path $root 'docs\github\README_main.md')
$readmeFabric = Read-Utf8 (Join-Path $root 'docs\github\README_fabric.md')
$readmeNeo = Read-Utf8 (Join-Path $root 'docs\github\README_neoforge.md')
$gitignore = Read-Utf8 (Join-Path $root 'docs\github\gitignore.txt')
$license = Read-Utf8 (Join-Path $root 'LICENSE')

# --- prepare staging repo ----------------------------------------------
if (Test-Path $stage) { Remove-Item $stage -Recurse -Force }
New-Item -ItemType Directory -Force $stage | Out-Null

Push-Location $stage
try {
    git init -q -b main | Out-Null
    git config core.autocrlf false
    git config user.name 'heiheids'
    git config user.email 'heishan1098@gmail.com'

    # --- main branch: README + LICENSE + docs ---------------------------
    Write-Utf8 (Join-Path $stage 'README.md') $readmeMain
    Write-Utf8 (Join-Path $stage 'LICENSE') $license
    Write-Utf8 (Join-Path $stage '.gitignore') $gitignore
    Copy-Tree (Join-Path $root 'docs') (Join-Path $stage 'docs') @('github')
    Get-ChildItem (Join-Path $stage 'docs') -File | ForEach-Object { }  # docs root files only
    git add -A | Out-Null
    git commit -q -m 'docs: repository index, user guides and technical notes (MIT)'
    Write-Output "committed: main"

    # --- version branches ----------------------------------------------
    foreach ($b in $branches) {
        $srcPath = if ($b.Src -eq '.') { $root } else { Join-Path $root $b.Src }
        if (-not (Test-Path $srcPath)) { Write-Output "skip (missing): $($b.Name)"; continue }

        # orphan branch with a clean tree
        git checkout -q --orphan $b.Name
        git rm -rq --cached . 2>$null | Out-Null
        Get-ChildItem $stage -Force | Where-Object { $_.Name -ne '.git' } | Remove-Item -Recurse -Force

        $exclude = if ($b.Kind -eq 'fabric') { $fabricExclude } else { $neoExclude }
        Copy-Tree $srcPath $stage $exclude

        # root project: drop sibling branches and the internal readme templates
        if ($b.Src -eq '.') {
            foreach ($d in $rootExtraExclude) {
                $p = Join-Path $stage $d
                if (Test-Path $p) { Remove-Item $p -Recurse -Force }
            }
        }

        # drop local-only files
        foreach ($junk in @('工程备份日志.txt', '约定.md', '更好的竹子与甘蔗收割工程备份.txt')) {
            $p = Join-Path $stage $junk
            if (Test-Path $p) { Remove-Item $p -Force }
        }
        Get-ChildItem $stage -Filter '_*.txt' -File | Remove-Item -Force

        # README for this branch (PowerShell cannot chain .Replace across lines)
        $readme = $null
        if ($b.Kind -eq 'fabric') {
            $readme = $readmeFabric
            $readme = $readme.Replace('__MC_VERSION__', $b.Mc)
            $readme = $readme.Replace('__FABRIC_API__', $b.Api)
            $readme = $readme.Replace('__MODMENU_VERSION__', $b.ModMenu)
            $readme = $readme.Replace('__MOD_VERSION__', '0.1.0')
            $readme = $readme.Replace('__JAVA_VERSION__', $b.Java)
            $readme = $readme.Replace('__LOOM_NOTE__', $b.LoomNote)
        } else {
            $readme = $readmeNeo
            $readme = $readme.Replace('__MC_VERSION__', $b.Mc)
            $readme = $readme.Replace('__NEO_VERSION__', $b.Neo)
            $readme = $readme.Replace('__MOD_VERSION__', '0.1.0')
            $readme = $readme.Replace('__JAVA_VERSION__', $b.Java)
            $readme = $readme.Replace('__BREAK_EVENT__', $b.BreakEvent)
        }
        Write-Utf8 (Join-Path $stage 'README.md') $readme
        Write-Utf8 (Join-Path $stage '.gitignore') $gitignore
        Write-Utf8 (Join-Path $stage 'LICENSE') $license

        git add -A | Out-Null
        git commit -q -m "feat: betterbamboocane for Minecraft $($b.Mc) ($($b.Kind))"
        $count = (git ls-tree -r --name-only HEAD | Measure-Object).Count
        Write-Output "committed: $($b.Name) ($count files)"
    }

    git checkout -q main
    Write-Output '--- branches ---'
    git branch --list
    Write-Output '--- main tree ---'
    git ls-tree -r --name-only main
}
finally {
    Pop-Location
}

if (-not $DryRun -and $RemoteUrl -ne '') {
    Push-Location $stage
    try {
        git remote remove origin 2>$null | Out-Null
        git remote add origin $RemoteUrl
        git push -u origin main
        foreach ($b in $branches) { git push origin $b.Name }
        Write-Output "pushed to $RemoteUrl"
    }
    finally {
        Pop-Location
    }
}
