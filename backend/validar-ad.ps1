param(
    [string]$ReferenciaBackend = 'origin/guille',
    [string]$ComandoMaven = 'mvn.cmd'
)

# Validación provisional hasta que main incorpore el backend del equipo.
# Requiere JAVA_HOME (Java 21), Git, tar y Maven. No modifica ninguna rama.
$ErrorActionPreference = 'Stop'
$raizProyecto = Split-Path -Parent $PSScriptRoot
$directorioValidacion = Join-Path $PSScriptRoot ('target/validacion-ad-' + [guid]::NewGuid())
New-Item -ItemType Directory -Path $directorioValidacion -Force | Out-Null

Push-Location $raizProyecto
try {
    $revision = git rev-parse --verify $ReferenciaBackend
    if ($LASTEXITCODE -ne 0) { throw 'No se encuentra la referencia del backend.' }
    Write-Output "Backend utilizado: $revision"
    $archivoTar = Join-Path $directorioValidacion 'backend.tar'
    git archive --format=tar "--output=$archivoTar" $revision -- backend
    if ($LASTEXITCODE -ne 0) { throw 'No se pudo exportar el backend.' }
    tar -xf $archivoTar -C $directorioValidacion
    if ($LASTEXITCODE -ne 0) { throw 'No se pudo extraer el backend.' }

    $backendTemporal = Join-Path $directorioValidacion 'backend'
    $modeloTemporal = Join-Path $backendTemporal 'src/main/java/com/volleycoach/modelo'
    if (!(Test-Path (Join-Path $modeloTemporal 'beans/Ejercicio.java'))) {
        throw 'La referencia elegida todavía no contiene los beans del backend.'
    }
    Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'src/main/java/com/volleycoach/modelo/beans/Entrenador.java') -Destination (Join-Path $modeloTemporal 'beans/Entrenador.java')
    Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'src/main/java/com/volleycoach/modelo/dao') -Destination $modeloTemporal -Recurse -Force
    $pruebasTemporales = Join-Path $backendTemporal 'src/test/java/com/volleycoach/modelo/dao'
    New-Item -ItemType Directory -Path $pruebasTemporales -Force | Out-Null
    Copy-Item -Path (Join-Path $PSScriptRoot 'src/test/java/com/volleycoach/modelo/dao/*.java') -Destination $pruebasTemporales

    # Añade el driver solo al POM temporal, conservando la versión del parent.
    $rutaPom = Join-Path $backendTemporal 'pom.xml'
    [xml]$pom = Get-Content -Raw -Encoding UTF8 -LiteralPath $rutaPom
    $espacio = 'http://maven.apache.org/POM/4.0.0'
    $nombres = [System.Xml.XmlNamespaceManager]::new($pom.NameTable)
    $nombres.AddNamespace('m', $espacio)
    $dependencias = $pom.SelectSingleNode('/m:project/m:dependencies', $nombres)
    $driver = $pom.SelectSingleNode('/m:project/m:dependencies/m:dependency[m:groupId="com.mysql" and m:artifactId="mysql-connector-j"]', $nombres)
    if ($null -eq $driver) {
        $driver = $pom.CreateElement('dependency', $espacio)
        foreach ($campo in @(@('groupId', 'com.mysql'), @('artifactId', 'mysql-connector-j'), @('scope', 'runtime'))) {
            $elemento = $pom.CreateElement($campo[0], $espacio)
            $elemento.InnerText = $campo[1]
            [void]$driver.AppendChild($elemento)
        }
        [void]$dependencias.AppendChild($driver)
        $pom.Save($rutaPom)
    }

    Push-Location $backendTemporal
    try {
        & $ComandoMaven "-Dmaven.repo.local=$env:USERPROFILE/.m2/repository" --no-transfer-progress test
        if ($LASTEXITCODE -ne 0) { throw 'La compilación o las pruebas han fallado.' }
    } finally {
        Pop-Location
    }
    Write-Output "Informes: $backendTemporal/target/surefire-reports"
} finally {
    Pop-Location
}
