import zipfile,stat,os
for name in ['python','ffmpeg']:
 z=zipfile.ZipFile('assets/lib'+name+'.zip.so')
 with open('assets/'+name+'.links','w') as out:
  for i in z.infolist():
   if stat.S_ISLNK(i.external_attr>>16):
    target=z.read(i).decode()
    assert not target.startswith('/') and '..' not in target,(i,target)
    print(i.filename,target,file=out)
