param(
    [switch]$Sample,
    [switch]$Force
)

$ErrorActionPreference = 'Stop'
$previousGeminiKey = $env:GEMINI_API_KEY
$geminiSecret = $null
$resultCode = 0

try {
    if (-not (Get-Command node -ErrorAction SilentlyContinue)) {
        throw 'Node.js is required. Install Node.js, then run this script again.'
    }

    if ([string]::IsNullOrWhiteSpace($env:GEMINI_API_KEY)) {
        $geminiSecret = Read-Host 'Paste your Gemini API key (input is hidden)' -AsSecureString
        $env:GEMINI_API_KEY = [System.Net.NetworkCredential]::new('', $geminiSecret).Password.Trim()
    }
    if ([string]::IsNullOrWhiteSpace($env:GEMINI_API_KEY)) {
        throw 'No API key was entered.'
    }

    $generatorArgs = @()
    if ($Sample) { $generatorArgs += 'exit' }
    if ($Force) { $generatorArgs += '--force' }

    Write-Host 'Downloading Gemini WAV recordings. Generation may incur API charges.'
    & node (Join-Path $PSScriptRoot 'generate-gemini-audio.mjs') @generatorArgs
    if ($LASTEXITCODE -ne 0) {
        throw 'Audio generation failed. Check API key, model access, billing and quota. Run again to resume completed downloads.'
    }

    Write-Host 'Done. Reload SignSwipe and select Gemini Flash to listen.'
    Write-Host ('Audio folder: ' + (Join-Path $PSScriptRoot 'assets\audio\gemini'))
}
catch {
    Write-Host $_.Exception.Message -ForegroundColor Red
    $resultCode = 1
}
finally {
    if ($null -eq $previousGeminiKey) {
        Remove-Item Env:GEMINI_API_KEY -ErrorAction SilentlyContinue
    }
    else {
        $env:GEMINI_API_KEY = $previousGeminiKey
    }
    if ($null -ne $geminiSecret) { $geminiSecret.Dispose() }
    Remove-Variable geminiSecret -ErrorAction SilentlyContinue
}

exit $resultCode
