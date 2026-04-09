Add-Type -AssemblyName PresentationCore
Add-Type -AssemblyName PresentationFramework
Add-Type -AssemblyName WindowsBase

$ErrorActionPreference = "Stop"

$repoRoot = Split-Path -Parent $PSScriptRoot
$outputDir = Join-Path $repoRoot "assets\readme"
$outputPath = Join-Path $outputDir "fitsync-demo.gif"

if (-not (Test-Path $outputDir)) {
    New-Item -ItemType Directory -Path $outputDir | Out-Null
}

function New-Brush([string]$hex) {
    return [System.Windows.Media.BrushConverter]::new().ConvertFromString($hex)
}

function New-Text(
    [string]$text,
    [double]$fontSize,
    [string]$fontFamily,
    [System.Windows.Media.Brush]$brush,
    [System.Windows.FontWeight]$fontWeight
) {
    $typeface = [System.Windows.Media.Typeface]::new(
        [System.Windows.Media.FontFamily]::new($fontFamily),
        [System.Windows.FontStyles]::Normal,
        $fontWeight,
        [System.Windows.FontStretches]::Normal
    )
    $formatted = New-Object System.Windows.Media.FormattedText(
        $text,
        [System.Globalization.CultureInfo]::InvariantCulture,
        [System.Windows.FlowDirection]::LeftToRight,
        $typeface,
        $fontSize,
        $brush
    )
    $formatted.TextAlignment = [System.Windows.TextAlignment]::Left
    return $formatted
}

function New-Frame(
    [string]$tag,
    [string]$headline,
    [string]$subline,
    [string[]]$chips,
    [string]$accentHex
) {
    $width = 960
    $height = 540

    $bg = New-Brush "#0B0B0B"
    $card = New-Brush "#171717"
    $cardAlt = New-Brush "#1E1E1E"
    $muted = New-Brush "#B8B8B8"
    $white = New-Brush "#F5F5F5"
    $accent = New-Brush $accentHex
    $accentSoft = New-Brush "$accentHex" + "22"

    $visual = New-Object System.Windows.Media.DrawingVisual
    $ctx = $visual.RenderOpen()

    $ctx.DrawRectangle($bg, $null, [System.Windows.Rect]::new(0, 0, $width, $height))
    $ctx.DrawRoundedRectangle($card, $null, [System.Windows.Rect]::new(52, 58, 856, 424), 28, 28)
    $ctx.DrawRoundedRectangle($cardAlt, $null, [System.Windows.Rect]::new(560, 130, 292, 240), 22, 22)
    $ctx.DrawRoundedRectangle($accentSoft, $null, [System.Windows.Rect]::new(86, 94, 160, 36), 18, 18)

    $ctx.DrawText((New-Text $tag 18 "Segoe UI Semibold" $accent ([System.Windows.FontWeights]::SemiBold)), [System.Windows.Point]::new(112, 100))
    $ctx.DrawText((New-Text "FitSync" 52 "Segoe UI Bold" $white ([System.Windows.FontWeights]::Bold)), [System.Windows.Point]::new(84, 156))
    $ctx.DrawText((New-Text $headline 30 "Segoe UI Semibold" $white ([System.Windows.FontWeights]::SemiBold)), [System.Windows.Point]::new(84, 238))
    $ctx.DrawText((New-Text $subline 20 "Segoe UI" $muted ([System.Windows.FontWeights]::Normal)), [System.Windows.Point]::new(84, 292))

    $chipX = 84
    foreach ($chip in $chips) {
        $chipWidth = 118 + ($chip.Length * 4)
        $ctx.DrawRoundedRectangle($cardAlt, $null, [System.Windows.Rect]::new($chipX, 360, $chipWidth, 42), 21, 21)
        $ctx.DrawText((New-Text $chip 18 "Segoe UI Semibold" $white ([System.Windows.FontWeights]::SemiBold)), [System.Windows.Point]::new($chipX + 20, 370))
        $chipX += ($chipWidth + 14)
    }

    $ctx.DrawRoundedRectangle($accent, $null, [System.Windows.Rect]::new(604, 176, 202, 18), 9, 9)
    $ctx.DrawRoundedRectangle($white, $null, [System.Windows.Rect]::new(604, 220, 148, 18), 9, 9)
    $ctx.DrawRoundedRectangle($accent, $null, [System.Windows.Rect]::new(604, 264, 232, 18), 9, 9)
    $ctx.DrawRoundedRectangle($white, $null, [System.Windows.Rect]::new(604, 308, 172, 18), 9, 9)

    $ctx.DrawEllipse($accent, $null, [System.Windows.Point]::new(668, 428), 52, 52)
    $ctx.DrawEllipse($bg, $null, [System.Windows.Point]::new(668, 428), 22, 22)
    $ctx.DrawRoundedRectangle($accentSoft, $null, [System.Windows.Rect]::new(724, 398, 110, 58), 18, 18)
    $ctx.DrawText((New-Text "BLE" 22 "Segoe UI Bold" $accent ([System.Windows.FontWeights]::Bold)), [System.Windows.Point]::new(756, 412))

    $ctx.Close()

    $bitmap = New-Object System.Windows.Media.Imaging.RenderTargetBitmap(
        $width,
        $height,
        96,
        96,
        [System.Windows.Media.PixelFormats]::Pbgra32
    )
    $bitmap.Render($visual)

    $metadata = New-Object System.Windows.Media.Imaging.BitmapMetadata("gif")
    $metadata.SetQuery("/grctlext/Delay", [uint16]90)
    $metadata.SetQuery("/grctlext/Disposal", [byte]2)

    return [System.Windows.Media.Imaging.BitmapFrame]::Create($bitmap, $null, $metadata, $null)
}

$frames = @(
    (New-Frame "Corpo + Treino" "Peso, alimentacao e meta calorica" "Base Android nativa para acompanhar o dia e evolucao semanal." @("Corpo", "Calorias", "Peso") "#00D26A"),
    (New-Frame "Execucao de treino" "Timer, series e exercicios guiados" "Tela pronta para foco no treino, com descanso e dicas de execucao." @("Treino", "Timer", "Dicas") "#47B8FF"),
    (New-Frame "Bluetooth pronto" "Balanca BLE e relogio generico" "Scan, services, manufacturer data e payload bruto centralizados no app." @("BLE", "Balanca", "Relogio") "#00D26A")
)

$encoder = New-Object System.Windows.Media.Imaging.GifBitmapEncoder

foreach ($frame in $frames) {
    $encoder.Frames.Add($frame)
}

$fileStream = [System.IO.File]::Open($outputPath, [System.IO.FileMode]::Create)
try {
    $encoder.Save($fileStream)
} finally {
    $fileStream.Dispose()
}

Write-Host "GIF gerado em $outputPath"
