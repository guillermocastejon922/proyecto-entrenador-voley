# Script de arranque de VolleyCoach.

$ErrorActionPreference = "Stop"

Set-Location $PSScriptRoot

function Leer-Secreto($mensaje) {
    $secreto = Read-Host $mensaje -AsSecureString

    return [System.Net.NetworkCredential]::new(
        "", $secreto
    ).Password
}

Clear-Host

Write-Host "====================================" -ForegroundColor Cyan
Write-Host "          VOLLEYCOACH"
Write-Host "====================================" -ForegroundColor Cyan

try {

    if (Test-Path ".env.local") {

        Write-Host "Cargando configuracion local..." -ForegroundColor Cyan

        Get-Content ".env.local" | ForEach-Object {

            if ($_ -match '^\s*(DB_URL|DB_USER|DB_PASSWORD|GROQ_API_KEY|BREVO_API_KEY)=(.*)$') {

                $nombre = $Matches[1]
                $valor = $Matches[2]

                [Environment]::SetEnvironmentVariable(
                    $nombre, $valor, "Process"
                )
            }
        }

    } else {

        Write-Host "Configuracion manual..." -ForegroundColor Yellow

        $env:DB_URL = "jdbc:mysql://localhost:3306/volleycoach"

        $usuario = Read-Host "Usuario de MySQL (root por defecto)"

        if ([string]::IsNullOrWhiteSpace($usuario)) {
            $usuario = "root"
        }

        $env:DB_USER = $usuario

        $env:DB_PASSWORD = Leer-Secreto "Contrasena de MySQL"
        $env:GROQ_API_KEY = Leer-Secreto "API Key de Groq"
        $env:BREVO_API_KEY = Leer-Secreto "API Key de Brevo"
    }

    $env:RUN_MYSQL_TESTS = "false"

    Write-Host ""
    Write-Host "Configuracion completada." -ForegroundColor Green
    Write-Host "Iniciando VolleyCoach..." -ForegroundColor Cyan
    Write-Host "Backend: http://localhost:8080"
    Write-Host ""

    .\mvnw.cmd spring-boot:run

} finally {

    Remove-Item Env:DB_PASSWORD -ErrorAction SilentlyContinue
    Remove-Item Env:GROQ_API_KEY -ErrorAction SilentlyContinue
    Remove-Item Env:BREVO_API_KEY -ErrorAction SilentlyContinue
}