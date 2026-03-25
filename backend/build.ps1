# JDK 21을 찾아 JAVA_HOME 설정 후 Maven 실행 (JRE만 있을 때 "No compiler" 방지)
$ErrorActionPreference = "Stop"

$candidates = New-Object System.Collections.Generic.List[string]
if ($env:JAVA_HOME) { [void]$candidates.Add($env:JAVA_HOME.TrimEnd('\')) }
# Oracle JDK 21 (버전 폴더명은 설치마다 다를 수 있음 — javapath 는 JRE shim일 수 있어 JDK 경로를 직접 둠)
$javaHomeRoot = "C:\Program Files\Java"
if (Test-Path $javaHomeRoot) {
    Get-ChildItem $javaHomeRoot -Directory -ErrorAction SilentlyContinue |
        Where-Object { $_.Name -match '^jdk-21' } |
        Sort-Object Name -Descending |
        ForEach-Object { [void]$candidates.Add($_.FullName) }
}
[void]$candidates.Add("C:\Program Files\Java\jdk-21")
[void]$candidates.Add("D:\tools\jdk-21")
$adoptiumRoot = "C:\Program Files\Eclipse Adoptium"
if (Test-Path $adoptiumRoot) {
    Get-ChildItem $adoptiumRoot -Directory -ErrorAction SilentlyContinue |
        Where-Object { $_.Name -match '^jdk-21' } |
        ForEach-Object { [void]$candidates.Add($_.FullName) }
}

$jdk = $null
foreach ($root in $candidates) {
    if ([string]::IsNullOrWhiteSpace($root)) { continue }
    $javac = Join-Path $root "bin\javac.exe"
    if (Test-Path $javac) {
        $jdk = $root
        break
    }
}

if (-not $jdk) {
    Write-Error "JDK 21을 찾지 못했습니다. JDK 설치 경로에 bin\javac.exe가 있어야 합니다. 사용자 환경 변수 JAVA_HOME을 JDK 루트로 설정하세요."
    exit 1
}

$env:JAVA_HOME = $jdk
$env:Path = "$(Join-Path $jdk 'bin');$env:Path"

$mvnCmd = $null
if (Get-Command mvn -ErrorAction SilentlyContinue) {
    $mvnCmd = "mvn"
} elseif (Test-Path "D:\tools\apache-maven-3.9.14\bin\mvn.cmd") {
    $mvnCmd = "D:\tools\apache-maven-3.9.14\bin\mvn.cmd"
}

if (-not $mvnCmd) {
    Write-Error "mvn을 찾지 못했습니다. Maven bin을 PATH에 추가하거나 backend\mvnw.cmd 를 사용하세요."
    exit 1
}

Set-Location $PSScriptRoot
Write-Host "JAVA_HOME=$jdk"
Write-Host "Maven=$mvnCmd $($args -join ' ')"
if ($mvnCmd -eq "mvn") {
    & mvn @args
} else {
    & $mvnCmd @args
}
exit $LASTEXITCODE
