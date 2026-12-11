@echo off
setlocal
set "GRADLE_VERSION=8.13"
set "GRADLE_SHA256=20f1b1176237254a6fc204d8434196fa11a4cfb387567519c61556e8710aed78"
set "GRADLE_BASE=%USERPROFILE%\.gradle\gaspar-bootstrap"
set "GRADLE_HOME=%GRADLE_BASE%\gradle-%GRADLE_VERSION%"

if not exist "%GRADLE_HOME%\bin\gradle.bat" (
    echo Preparando Gradle %GRADLE_VERSION% na primeira execucao...
    powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; [Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; $v='%GRADLE_VERSION%'; $sha='%GRADLE_SHA256%'; $base='%GRADLE_BASE%'; New-Item -ItemType Directory -Force -Path $base | Out-Null; $zip=Join-Path $base ('gradle-'+$v+'-bin.zip'); Invoke-WebRequest -UseBasicParsing -Uri ('https://services.gradle.org/distributions/gradle-'+$v+'-bin.zip') -OutFile $zip; $actual=(Get-FileHash -Algorithm SHA256 -Path $zip).Hash.ToLower(); if ($actual -ne $sha) { Remove-Item $zip -Force; throw 'A verificacao SHA-256 da distribuicao Gradle falhou.' }; Expand-Archive -Path $zip -DestinationPath $base -Force; Remove-Item $zip -Force; $gradleExe=Join-Path $base ('gradle-'+$v+'\bin\gradle.bat'); if (-not (Test-Path -LiteralPath $gradleExe)) { throw 'A distribuicao Gradle foi extraida, mas o executavel nao foi encontrado.' }"
    if errorlevel 1 (
        echo.
        echo Nao foi possivel preparar o Gradle. Verifique sua conexao com a internet e tente novamente.
        exit /b 1
    )
)

call "%GRADLE_HOME%\bin\gradle.bat" %*
exit /b %ERRORLEVEL%
