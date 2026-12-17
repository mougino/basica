@echo off
cd /d "%~dp0"

if not exist "manual.md" (
    echo ERROR: manual.md not found in %~dp0
    pause
    exit /b 1
)

echo Checking internal anchor links in manual.md...
powershell -NoProfile -ExecutionPolicy Bypass -File "check_links.ps1"
set LINK_ERR=%errorlevel%

echo Building manual.htm from manual.md...
pandoc "manual.md" -f gfm -t html5 --standalone --embed-resources --css=github.css --lua-filter=github-anchors.lua --metadata pagetitle="basica Manual" -o "manual.htm"

if errorlevel 1 (
    echo Build failed!
    pause
    exit /b 1
)

powershell -NoProfile -ExecutionPolicy Bypass -File "post_html.ps1"

if "%LINK_ERR%"=="2" (
    echo.
    echo Review section 1 of build_manual_broken_links.txt for real broken links.
    pause
)

echo Done! "manual.htm" generated
