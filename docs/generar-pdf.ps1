# Genera los PDF de los manuales a partir de las secciones "Manual de instalación"
# y "Manual de usuario" del README. Necesita Google Chrome (o Edge) instalado.
# Uso, desde la raíz del proyecto:  powershell -ExecutionPolicy Bypass -File docs\generar-pdf.ps1

$raiz = Split-Path -Parent $PSScriptRoot
$readme = Join-Path $raiz 'README.md'
Add-Type -AssemblyName System.Drawing

$navegador = @(
    'C:\Program Files\Google\Chrome\Application\chrome.exe',
    'C:\Program Files (x86)\Google\Chrome\Application\chrome.exe',
    "$env:LOCALAPPDATA\Google\Chrome\Application\chrome.exe",
    'C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe',
    'C:\Program Files\Microsoft\Edge\Application\msedge.exe'
) | Where-Object { Test-Path $_ } | Select-Object -First 1
if (-not $navegador) { throw 'No encuentro Chrome ni Edge.' }

# Devuelve las líneas de una sección "## título" del README, sin la cabecera.
function Seccion([string]$titulo) {
    $lineas = [System.IO.File]::ReadAllLines($readme, [System.Text.Encoding]::UTF8)
    $dentro = $false
    $salida = @()
    foreach ($l in $lineas) {
        if ($l -match '^## ') {
            if ($dentro) { break }
            if ($l -eq "## $titulo") { $dentro = $true; continue }
        }
        if ($dentro) { $salida += $l }
    }
    return $salida
}

# Las capturas de móvil (más altas que anchas) salen pequeñas y las anchas, a toda la página.
function Imagen([string]$alt, [string]$src) {
    $ruta = Join-Path $raiz ($src -replace '/', '\')
    $clase = 'movil'
    if (Test-Path $ruta) {
        $img = [System.Drawing.Image]::FromFile($ruta)
        if ($img.Width -gt $img.Height) { $clase = 'ancha' }
        $img.Dispose()
    }
    return "<img src=""$src"" alt=""$alt"" class=""$clase"">"
}

# Convierte el formato dentro de una línea: código, imágenes, enlaces y negritas.
function EnLinea([string]$texto) {
    $resultado = ''
    foreach ($parte in [regex]::Split($texto, '(`[^`]+`)')) {
        if ($parte -match '^`([^`]+)`$') {
            $resultado += '<code>' + [System.Net.WebUtility]::HtmlEncode($Matches[1]) + '</code>'
        } else {
            $x = [System.Net.WebUtility]::HtmlEncode($parte)
            $evaluador = [System.Text.RegularExpressions.MatchEvaluator]{ param($m) Imagen $m.Groups[1].Value $m.Groups[2].Value }
            $x = [regex]::Replace($x, '!\[([^\]]*)\]\(([^)]+)\)', $evaluador)
            $x = [regex]::Replace($x, '\[([^\]]+)\]\(([^)]+)\)', '<a href="$2">$1</a>')
            $x = [regex]::Replace($x, '\*\*([^*]+)\*\*', '<strong>$1</strong>')
            $resultado += $x
        }
    }
    return $resultado
}

# Convierte líneas de Markdown en bloques HTML: párrafos, listas, tablas y bloques de código.
# Cada bloque es una tabla hash con el tipo ('imagenes' u 'otro') y su html.
function Bloques([string[]]$lineas) {
    $bloques = @()
    $i = 0
    while ($i -lt $lineas.Count) {
        $l = $lineas[$i]
        if ($l -match '^```') {
            $i++
            $codigo = @()
            while ($i -lt $lineas.Count -and $lineas[$i] -notmatch '^```') { $codigo += $lineas[$i]; $i++ }
            $i++
            $bloques += @{ tipo = 'otro'; ancha = $false; html = '<pre><code>' + [System.Net.WebUtility]::HtmlEncode($codigo -join "`n") + '</code></pre>' }
        } elseif ($l -match '^\|') {
            $filas = @()
            while ($i -lt $lineas.Count -and $lineas[$i] -match '^\|') { $filas += $lineas[$i]; $i++ }
            $tabla = '<table>'
            for ($f = 0; $f -lt $filas.Count; $f++) {
                if ($f -eq 1) { continue }   # fila de separación |---|---|
                $celdas = $filas[$f].Trim().Trim('|').Split('|') | ForEach-Object { $_.Trim() }
                $etiqueta = if ($f -eq 0) { 'th' } else { 'td' }
                $tabla += '<tr>' + (($celdas | ForEach-Object { "<$etiqueta>" + (EnLinea $_) + "</$etiqueta>" }) -join '') + '</tr>'
            }
            $bloques += @{ tipo = 'otro'; ancha = $false; html = $tabla + '</table>' }
        } elseif ($l -match '^\d+\. ') {
            $lista = '<ol>'
            while ($i -lt $lineas.Count -and $lineas[$i] -match '^\d+\. (.+)$') {
                $lista += '<li>' + (EnLinea $Matches[1]) + '</li>'
                $i++
            }
            $bloques += @{ tipo = 'otro'; ancha = $false; html = $lista + '</ol>' }
        } elseif ($l -match '^- ') {
            $lista = '<ul>'
            while ($i -lt $lineas.Count -and $lineas[$i] -match '^- (.+)$') {
                $lista += '<li>' + (EnLinea $Matches[1]) + '</li>'
                $i++
            }
            $bloques += @{ tipo = 'otro'; ancha = $false; html = $lista + '</ul>' }
        } elseif ($l -match '^\s*$') {
            $i++
        } else {
            $parrafo = @()
            while ($i -lt $lineas.Count -and $lineas[$i] -notmatch '^\s*$' -and $lineas[$i] -notmatch '^(```|\||- |\d+\. )') {
                $parrafo += $lineas[$i]
                $i++
            }
            $texto = $parrafo -join ' '
            $html = EnLinea $texto
            if ($texto -match '^(!\[[^\]]*\]\([^)]+\)\s*)+$') {
                $bloques += @{ tipo = 'imagenes'; ancha = ($html -match 'class="ancha"'); html = "<p class=""imagenes"">$html</p>" }
            } else {
                $bloques += @{ tipo = 'otro'; ancha = $false; html = "<p>$html</p>" }
            }
        }
    }
    return ,$bloques
}

# Reparte el contenido en apartados (títulos ###). Si un apartado solo tiene capturas de móvil,
# las coloca al lado del texto para aprovechar la página; si no, mantiene el orden original.
function Pagina([string[]]$lineas) {
    $secciones = @()
    $actual = @{ titulo = $null; lineas = @() }
    foreach ($l in $lineas) {
        if ($l -match '^### (.+)$') {
            $secciones += $actual
            $actual = @{ titulo = $Matches[1]; lineas = @() }
        } else {
            $actual.lineas += $l
        }
    }
    $secciones += $actual

    $html = ''
    foreach ($s in $secciones) {
        $bloques = Bloques $s.lineas
        $titulo = ''
        if ($s.titulo) { $titulo = '<h2>' + (EnLinea $s.titulo) + '</h2>' }
        $imagenes = @($bloques | Where-Object { $_.tipo -eq 'imagenes' })
        if ($imagenes.Count -eq 1 -and -not $imagenes[0].ancha) {
            $texto = (@($bloques | Where-Object { $_.tipo -ne 'imagenes' } | ForEach-Object { $_.html })) -join ''
            $html += "<section class=""lado"">$titulo<div class=""texto"">$texto</div><div class=""capturas"">$($imagenes[0].html)</div></section>"
        } else {
            $html += "<section>$titulo" + ((@($bloques | ForEach-Object { $_.html })) -join '') + '</section>'
        }
    }
    return $html
}

$estilos = @'
@page { size: A4; margin: 16mm 16mm; }
body { font-family: "Segoe UI", Arial, sans-serif; font-size: 10.5pt; line-height: 1.45; color: #231a14; }
h1 { color: #b3541e; font-size: 20pt; margin: 0 0 2mm; border-bottom: 2px solid #b3541e; padding-bottom: 2mm; }
.subtitulo { color: #53443b; margin: 0 0 4mm; }
h2 { color: #b3541e; font-size: 14pt; margin: 5mm 0 2mm; break-after: avoid; }
p { margin: 2mm 0; }
ul, ol { margin: 2mm 0; padding-left: 7mm; }
li { margin: 1mm 0; }
code { background: #f3ebe5; padding: 0 1mm; border-radius: 1mm; font-family: Consolas, monospace; font-size: 9.5pt; }
pre { background: #f3ebe5; padding: 3mm; border-radius: 2mm; break-inside: avoid; }
pre code { background: none; padding: 0; }
table { border-collapse: collapse; width: 100%; margin: 3mm 0; break-inside: avoid; }
th, td { border: 1px solid #d8c2b8; padding: 2mm; text-align: left; vertical-align: top; }
th { background: #f4e2a7; }
p.imagenes { break-inside: avoid; }
img.movil { width: 4.8cm; border: 1px solid #d8c2b8; border-radius: 3mm; margin: 1mm 2mm 1mm 0; }
img.ancha { width: 100%; border: 1px solid #d8c2b8; margin: 2mm 0; }
section.lado { display: flex; flex-wrap: wrap; align-items: flex-start; column-gap: 6mm; break-inside: avoid; }
section.lado h2 { flex: 0 0 100%; }
section.lado .texto { flex: 1 1 6.5cm; }
section.lado .capturas { flex: 0 0 auto; }
section.lado .capturas p { margin: 0; }
'@

function GenerarPdf([string]$seccion, [string]$archivo) {
    $cuerpo = Pagina (Seccion $seccion)
    $html = "<!DOCTYPE html><html lang=""es""><head><meta charset=""utf-8""><title>$seccion</title><style>$estilos</style></head><body>" +
        "<h1>$seccion</h1><p class=""subtitulo"">Rutas Gastronómicas · Proyecto interdisciplinar de 2º DAM</p>$cuerpo</body></html>"
    $temporal = Join-Path $raiz '_manual_temporal.html'
    [System.IO.File]::WriteAllText($temporal, $html, (New-Object System.Text.UTF8Encoding $false))
    $pdf = Join-Path $PSScriptRoot $archivo
    $perfil = Join-Path $env:TEMP 'perfil-chrome-pdf'
    $argumentos = @('--headless=new', '--disable-gpu', '--no-pdf-header-footer',
        "--user-data-dir=""$perfil""", "--print-to-pdf=""$pdf""", ('"file:///' + ($temporal -replace '\\', '/') + '"'))
    Start-Process -FilePath $navegador -ArgumentList $argumentos -Wait -NoNewWindow
    Remove-Item $temporal -Force
    "Generado: $pdf"
}

GenerarPdf 'Manual de instalación' 'manual-instalacion.pdf'
GenerarPdf 'Manual de usuario' 'manual-usuario.pdf'
