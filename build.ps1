param([Parameter(Mandatory)][string]$MinecraftJar,[Parameter(Mandatory)][string]$Libraries)
$ErrorActionPreference='Stop'
$mc=(Resolve-Path -LiteralPath $MinecraftJar).Path
$libs=Get-ChildItem -LiteralPath $Libraries -Recurse -Filter *.jar | Where-Object Name -Match '0.17.5|datafixerupper-10|brigadier-1.3.11|guava-33.6|fastutil|slf4j|jspecify|joml'
$cp=$mc+';'+($libs.FullName -join ';')
Push-Location $PSScriptRoot
try{
 $dir='build-'+[guid]::NewGuid().ToString('N')
 New-Item -ItemType Directory $dir|Out-Null
 $sources=(Get-ChildItem src -Filter *.java).FullName
 javac -encoding UTF-8 -proc:none --release 25 -cp $cp -d $dir $sources
 if($LASTEXITCODE){throw 'Compilation failed'}
 java -cp $dir Check.java
 if($LASTEXITCODE){throw 'Tests failed'}
 Copy-Item src/*.json $dir
 jar cf RailTrip-1.6.1-local.jar -C $dir .
 if($LASTEXITCODE){throw 'Packaging failed'}
}finally{Pop-Location}
