param(
    [ValidateSet("client", "server")]
    [string]$Side = "client",

    [string]$TargetModsFolder = ""
)

$ErrorActionPreference = "Stop"
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12

if ([string]::IsNullOrWhiteSpace($TargetModsFolder)) {
    if ($Side -eq "server") {
        throw "Для сервера укажи папку mods: .\Install-ManiacAddons.ps1 -Side server -TargetModsFolder 'D:\MinecraftServer\mods'"
    }
    $TargetModsFolder = Join-Path $env:APPDATA ".minecraft\mods"
}

New-Item -ItemType Directory -Force -Path $TargetModsFolder | Out-Null

$addons = @(
    @{ Name = "Simple Voice Chat"; VersionId = "S11m0QIb"; Sides = @("client", "server") },
    @{ Name = "AmbientSounds"; VersionId = "YOYpWGZg"; Sides = @("client") },
    @{ Name = "Sound Physics Remastered"; VersionId = "qeWNOzYk"; Sides = @("client", "server") },
    @{ Name = "Embeddium"; VersionId = "UTbfe5d1"; Sides = @("client") },
    @{ Name = "Oculus"; VersionId = "iQ1SwGc3"; Sides = @("client") }
)

foreach ($addon in $addons) {
    if ($addon.Sides -notcontains $Side) {
        Write-Host "Пропуск $($addon.Name): не нужен на стороне $Side"
        continue
    }

    $api = "https://api.modrinth.com/v2/version/$($addon.VersionId)"
    Write-Host "Получаю информацию: $($addon.Name)"
    $versionInfo = Invoke-RestMethod -Uri $api -Method Get
    $file = $versionInfo.files | Where-Object { $_.primary } | Select-Object -First 1
    if ($null -eq $file) {
        $file = $versionInfo.files | Select-Object -First 1
    }
    if ($null -eq $file -or [string]::IsNullOrWhiteSpace($file.url)) {
        throw "Modrinth не вернул файл для $($addon.Name)"
    }

    $destination = Join-Path $TargetModsFolder $file.filename
    Write-Host "Скачиваю $($file.filename)"
    Invoke-WebRequest -Uri $file.url -OutFile $destination -UseBasicParsing

    $actualHash = (Get-FileHash -Path $destination -Algorithm SHA1).Hash.ToLowerInvariant()
    $expectedHash = $file.hashes.sha1.ToLowerInvariant()
    if ($actualHash -ne $expectedHash) {
        Remove-Item -Force $destination
        throw "Проверка SHA-1 не прошла для $($addon.Name); скачанный файл удалён."
    }
    Write-Host "Готово: $destination" -ForegroundColor Green
}

Write-Host ""
Write-Host "Дополнения для Maniac установлены на стороне: $Side" -ForegroundColor Green
if ($Side -eq "server") {
    Write-Host "Не забудь перезапустить сервер после установки."
} else {
    Write-Host "Перезапусти Minecraft после установки."
}
