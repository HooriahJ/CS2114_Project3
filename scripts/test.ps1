# run all tests with a jdk and the course support jars.
param(
    [string]$Support = $env:CS2_SUPPORT,
    [string]$Jdk = $env:JAVA_HOME
)

$ErrorActionPreference = 'Stop'
if (-not $Support -or -not (Test-Path -LiteralPath (Join-Path $Support 'student.jar'))) {
    throw 'set CS2_SUPPORT to the folder containing student.jar and the junit jars'
}
$repo = Split-Path $PSScriptRoot -Parent
$compiler = if ($Jdk) { Join-Path $Jdk 'bin/javac.exe' } else { 'javac' }
$runtime = if ($Jdk) { Join-Path $Jdk 'bin/java.exe' } else { 'java' }
$tempRoot = [IO.Path]::GetFullPath([IO.Path]::GetTempPath())
$build = Join-Path $tempRoot ('ziplineria-tests-' + [guid]::NewGuid())
New-Item -ItemType Directory -Path $build | Out-Null
try {
    $sources = Get-ChildItem -Path (Join-Path $repo 'src/*/*.java')
    & $compiler -Xlint:all -cp "$Support/*" -d $build $sources.FullName
    if ($LASTEXITCODE -ne 0) { throw 'test compilation failed' }
    $tests = Get-ChildItem -Path (Join-Path $repo 'src/test/*Test.java') |
        ForEach-Object { 'test.' + $_.BaseName }
    & $runtime -cp "$build;$Support/*" org.junit.runner.JUnitCore $tests
    if ($LASTEXITCODE -ne 0) { throw 'tests failed' }
}
finally {
    $resolvedBuild = [IO.Path]::GetFullPath($build)
    if ($resolvedBuild.StartsWith($tempRoot, [StringComparison]::OrdinalIgnoreCase) -and
        (Split-Path $resolvedBuild -Leaf).StartsWith('ziplineria-tests-')) {
        Remove-Item -LiteralPath $resolvedBuild -Recurse -Force
    }
}
