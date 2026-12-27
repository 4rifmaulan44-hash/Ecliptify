"""Store APK entries and pad local extra fields to four-byte data alignment."""
import sys,zipfile,struct
source,dex,out=sys.argv[1:]
with zipfile.ZipFile(source) as src, zipfile.ZipFile(out,'w',compression=zipfile.ZIP_STORED) as dst:
 entries=[(n,src.read(n)) for n in src.namelist() if not n.endswith('/')]
 entries.append(('classes.dex',open(dex,'rb').read()))
 for name,data in entries:
  zi=zipfile.ZipInfo(name,(2026,1,1,0,0,0)); zi.compress_type=zipfile.ZIP_STORED
  offset=dst.fp.tell()+30+len(name.encode('utf-8'))
  pad=(-offset)%4
  if pad: zi.extra=struct.pack('<HH',0xd935,pad)+bytes(pad)
  dst.writestr(zi,data)
