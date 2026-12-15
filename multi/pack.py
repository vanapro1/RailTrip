import zipfile,json,pathlib
P=pathlib.Path
with zipfile.ZipFile('RailTrip-1.7.0-Universal-Fabric.jar','w',zipfile.ZIP_DEFLATED) as out:
 versions=[]
 out.write('shared/railtrip/Selector.class','railtrip/Selector.class')
 for p in sorted(P().glob('[12]*')):
  if not p.is_dir():continue
  if p.name.startswith('1'):
   if not (p/'mod.jar').exists():continue
   with zipfile.ZipFile(p/'mod.jar') as jar:
    for name in jar.namelist():
     if name.endswith('.class'):out.writestr(name,jar.read(name))
  else:
   if not (p/'classes').exists():continue
   for f in (p/'classes').rglob('*.class'):out.write(f,f.relative_to(p/'classes').as_posix())
  versions.append(p.name)
 meta=dict(schemaVersion=1,id='railtrip',version='1.7.0',name='RailTrip 1.7.0',description='Build a powered railway while riding with a compass.',environment='*',mixins=['railtrip.mixins.json'],depends=dict(fabricloader='>=0.16.0',minecraft=['='+v for v in versions],java='>=16'))
 out.writestr('fabric.mod.json',json.dumps(meta))
 out.writestr('railtrip.mixins.json',json.dumps(dict(required=True,package='railtrip.inject',compatibilityLevel='JAVA_16',plugin='railtrip.Selector',injectors=dict(defaultRequire=1))))
 print(len(versions),versions)
