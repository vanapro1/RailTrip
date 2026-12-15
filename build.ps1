$ErrorActionPreference='Stop'
Push-Location "$PSScriptRoot/multi"
try {
  $cp=(Get-Content cp.txt -Raw).Trim()
  $metadata=Get-Content ../src/fabric.mod.json -Raw|ConvertFrom-Json
  $versions=@($metadata.depends.minecraft|ForEach-Object {$_.TrimStart('=')})
  foreach($v in $versions){
    $game=if($v.StartsWith('1.')){'named.jar'}else{'client.jar'}
    if(!(Test-Path "$v/$game")){throw "Missing $v/$game. See BUILD.md."}
    if((Test-Path "$v/classes") -or (Test-Path "$v/mod.jar")){throw "Use a clean build directory for $v"}
  }
  javac -proc:none --release 16 -cp $cp -d shared Selector.java
  if($LASTEXITCODE){throw 'Selector compilation failed'}
  python gen.py remap @versions
  if($LASTEXITCODE){throw 'Adapter generation failed'}
  foreach($v in $versions){
    $target=if($v.StartsWith('1.')){'mod.jar'}else{'classes'}
    if(!(Test-Path "$v/$target")){throw "Missing adapter for $v"}
  }
  python pack.py
  if($LASTEXITCODE){throw 'Packaging failed'}
}finally{Pop-Location}
