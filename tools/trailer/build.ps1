# build.ps1: compiles the driver with plain javac against the game's own libraries and puts it into the recording instance.
# The game has to be closed. The libraries are there once Prism has started any 1.20.1 Forge 47.4.0 instance.
. "$PSScriptRoot\common.ps1"
$jdk = Find-Place 'FI_JDK17' "$env:ProgramFiles\Java\jdk-17*", "$env:ProgramFiles\Eclipse Adoptium\jdk-17*", "$env:ProgramFiles\Microsoft\jdk-17*"
$lib = "$prism\libraries"
$mc = '1.20.1-20230612.114412'
$forge = '1.20.1-47.4.0'
$mods = "$game\mods"
$replay = "$mods\reforgedplaymod-1.20.1-0.3.1.jar"
$cp = @(
    "$lib\net\minecraftforge\forge\$forge\forge-$forge-client.jar"
    "$lib\net\minecraftforge\forge\$forge\forge-$forge-universal.jar"
    "$lib\net\minecraft\client\$mc\client-$mc-srg.jar"
    "$lib\net\minecraftforge\fmlcore\$forge\fmlcore-$forge.jar"
    "$lib\net\minecraftforge\fmlloader\$forge\fmlloader-$forge.jar"
    "$lib\net\minecraftforge\javafmllanguage\$forge\javafmllanguage-$forge.jar"
    "$lib\net\minecraftforge\eventbus\6.0.5\eventbus-6.0.5.jar"
    "$lib\net\minecraftforge\mergetool\1.1.5\mergetool-1.1.5-api.jar"
    "$lib\org\lwjgl\lwjgl\3.3.1\lwjgl-3.3.1.jar"
    "$lib\org\lwjgl\lwjgl-glfw\3.3.1\lwjgl-glfw-3.3.1.jar"
    "$lib\org\lwjgl\lwjgl-opengl\3.3.1\lwjgl-opengl-3.3.1.jar"
    "$lib\com\mojang\datafixerupper\6.0.8\datafixerupper-6.0.8.jar"
    "$lib\com\mojang\brigadier\1.1.8\brigadier-1.1.8.jar"
    "$lib\com\google\code\gson\gson\2.10\gson-2.10.jar"
    "$lib\com\google\guava\guava\31.1-jre\guava-31.1-jre.jar"
    "$lib\org\joml\joml\1.10.5\joml-1.10.5.jar"
    "$lib\io\netty\netty-buffer\4.1.82.Final\netty-buffer-4.1.82.Final.jar"
    "$lib\io\netty\netty-common\4.1.82.Final\netty-common-4.1.82.Final.jar"
    "$lib\io\netty\netty-transport\4.1.82.Final\netty-transport-4.1.82.Final.jar"
    "$lib\org\apache\logging\log4j\log4j-api\2.19.0\log4j-api-2.19.0.jar"
    "$lib\org\spongepowered\mixin\0.8.5\mixin-0.8.5.jar"
    $replay
)
$cp += Get-ChildItem $mods -Filter 'foodindustrial-*.jar' | ForEach-Object FullName
$missing = @($cp | Where-Object { -not (Test-Path $_) })
if ($missing) { throw "Missing: $($missing -join ', ')" }

# libraries nested in the replay mod: needed to compile only
Add-Type -AssemblyName System.IO.Compression.FileSystem
New-Item -ItemType Directory -Force "$work\lib" | Out-Null
$archive = [IO.Compression.ZipFile]::OpenRead($replay)
$archive.Entries | Where-Object FullName -Match '^META-INF/jar(jar|s)/.*\.jar$' | ForEach-Object {
    $to = "$work\lib\$($_.Name)"
    if (-not (Test-Path $to)) { [IO.Compression.ZipFileExtensions]::ExtractToFile($_, $to) }
}
$archive.Dispose()
$cp += Get-ChildItem "$work\lib" -Filter *.jar | ForEach-Object FullName

$classes = "$work\classes"
$jar = "$work\fi-trailer-driver.jar"
if (Test-Path $classes) { Remove-Item -Recurse $classes }
New-Item -ItemType Directory $classes | Out-Null
$sources = Get-ChildItem "$PSScriptRoot\driver\src" -Recurse -Filter *.java | ForEach-Object FullName
$ErrorActionPreference = 'Continue'     # javac writes its notes to the error stream
& "$jdk\bin\javac.exe" -encoding UTF-8 '-J-Duser.language=en' -nowarn -proc:none -d $classes -cp ($cp -join ';') $sources 2>&1 | ForEach-Object { "$_" }
if ($LASTEXITCODE) { 'javac failed'; exit 1 }
& "$jdk\bin\jar.exe" --create --manifest "$PSScriptRoot\driver\manifest.txt" --file $jar -C $classes . -C "$PSScriptRoot\driver\res" .
if ($LASTEXITCODE) { 'jar failed'; exit 1 }
$ErrorActionPreference = 'Stop'
Copy-Item -Force $jar $mods
"driver: $((Get-Item $jar).Length) bytes, installed"
