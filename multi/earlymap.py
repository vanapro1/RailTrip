import zipfile,subprocess,shutil,sys,concurrent.futures as cf
from pathlib import Path as P
import gen
sys.argv.append("remap")
def run(v):
 d=P(v)
 def cmd(*args):
  with open(d/'log2','a') as f:subprocess.run(['java','-jar','../../tr.jar',*args,'--ignoreConflicts'],stdout=f,stderr=f,check=True,cwd=d)
 if v in ['1.14','1.14.1','1.14.2','1.14.3','1.16.2']:
  with zipfile.ZipFile(d/'inter.jar') as z:(d/'inter.tiny').write_bytes(z.read('mappings/mappings.tiny'))
  shutil.copyfile('1.16.3/all.tiny' if v=='1.16.2' else '1.14.4/all.tiny',d/'all.tiny')
  cmd('client.jar','i.jar','inter.tiny','official','intermediary')
  cmd('i.jar','named.jar','all.tiny','intermediary','named')
 else:
  subprocess.run(['java','-cp','..;../../tr.jar','MapGen'],cwd=d,check=True)
  cmd('client.jar','named.jar','all.tiny','official','named')
 gen.make(v)
with cf.ThreadPoolExecutor(2) as ex:list(ex.map(run,sys.argv[1:-1]))
