$ErrorActionPreference = "Stop"
$lines = Get-Content -LiteralPath "manual.md" -Encoding UTF8

# 1. Collect all valid GitHub-slugged heading IDs + Keyword Reference index targets
$seen = @{}
$ids = New-Object "System.Collections.Generic.HashSet[string]"
$kwIndexTargets = New-Object "System.Collections.Generic.HashSet[string]"
$inKwRef = $false

foreach ($line in $lines) {
    if ($line -match '^#\s+(.+)$') {
        $inKwRef = ($Matches[1].Trim() -eq "Keyword Reference")
    }
    if ($line -match '^#{1,6}\s+(.+)$') {
        $s = $Matches[1].Trim().ToLower()
        $s = [regex]::Replace($s, '[^\w\s\-]', '')
        $s = [regex]::Replace($s, '\s+', '-')
        $c = if ($seen.ContainsKey($s)) { $seen[$s] } else { 0 }
        $seen[$s] = $c + 1
        $id = if ($c -gt 0) { "$s-$c" } else { $s }
        [void]$ids.Add($id)
    }
    if ($inKwRef -and $line -match '^\*\s+\[[^\]]+\]\(#([^)]+)\)') {
        [void]$kwIndexTargets.Add($Matches[1])
    }
}

# 2. Classify broken links into real errors vs expected unwritten command stubs
$real = New-Object "System.Collections.Generic.List[string]"
$stubs = New-Object "System.Collections.Generic.List[string]"
$inIndex = $false
$inSeeAlso = $false
$section = ""

for ($i = 0; $i -lt $lines.Count; $i++) {
    $l = $lines[$i]
    if ($l -match '^#\s+(.+)$') {
        $section = $Matches[1].Trim()
        $inIndex = ($section -eq "Keyword Reference")
        $inSeeAlso = $false
    }
    elseif ($l -match '^\*\*See also:\*\*') {
        $inSeeAlso = $true
    }
    elseif ($l -match '^(\*\*|<!---|#)') {
        $inSeeAlso = $false
    }

    foreach ($m in [regex]::Matches($l, '\[([^\]]+)\]\(#([^)]+)\)')) {
        $label = $m.Groups[1].Value
        $target = $m.Groups[2].Value
        if (-not $ids.Contains($target)) {
            $entry = "Line $($i + 1) [$section]: [$label](#$target)"
            $isIndexList = ($inIndex -and ($l -match '^\*\s+\[')) -or ($l -match '^\*\s+\[' -and -not $section.StartsWith("GWI"))
            $isCommandStub = $kwIndexTargets.Contains($target) -or
                             ($target -match '-(statement|function|interrupt|metastatement|commands)(-\d+)?$') -or
                             ($label -cmatch '^[A-Z][A-Z0-9_.*#$]+(\(\))?$')

            if ($inSeeAlso -or $isIndexList -or $isCommandStub) {
                $stubs.Add($entry)
            } else {
                $real.Add($entry)
                Write-Host "  [BROKEN] $entry" -ForegroundColor Yellow
            }
        }
    }
}

$out = New-Object "System.Collections.Generic.List[string]"
$out.Add("=== REAL BROKEN LINKS IN WRITTEN PROSE / EXAMPLES ($($real.Count)) ===")
$out.AddRange($real)
$out.Add("")
$out.Add("=== UNWRITTEN FUTURE COMMAND / INDEX STUBS ($($stubs.Count)) ===")
$out.AddRange($stubs)
[System.IO.File]::WriteAllLines((Join-Path (Get-Location) "build_manual_broken_links.txt"), $out, [System.Text.UTF8Encoding]::new($true))

if ($real.Count -eq 0) {
    Write-Host "  0 real broken links! ($($stubs.Count) future command stubs logged)" -ForegroundColor Green
    exit 0
} else {
    Write-Host "  Found $($real.Count) real broken link(s) + $($stubs.Count) future stubs -> build_manual_broken_links.txt" -ForegroundColor Red
    exit 2
}
