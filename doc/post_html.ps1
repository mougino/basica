$ErrorActionPreference = "Stop"
$html = Get-Content -LiteralPath "manual.htm" -Raw -Encoding UTF8

# 1. Inject favicon right before closing </head> (using LastIndexOf so CSS data-URIs are untouched)
$headIdx = $html.LastIndexOf("</head>", [System.StringComparison]::OrdinalIgnoreCase)
if ($headIdx -ge 0) {
    $faviconTag = '  <link rel="icon" type="image/png" href="images/basica_icon.png" />' + "`r`n"
    $html = $html.Insert($headIdx, $faviconTag)
}

# 2. Add class="markdown-body" to <body>
$html = $html -replace '(?i)<body\b([^>]*)>', '<body class="markdown-body"$1>'

[System.IO.File]::WriteAllText((Join-Path (Get-Location) "manual.htm"), $html, [System.Text.UTF8Encoding]::new($false))
