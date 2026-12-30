"""Run with Python 3. No Android device or external packages needed."""
from pathlib import Path
import json, struct, sys, zipfile

folder = Path(__file__).resolve().parents[1] / 'app/src/main/assets/models'
expected = {'Bulb':6,'Lungs':5,'Microscope':12,'Fiagena':7,'solarsystem':9}
assert {p.stem for p in folder.glob('*.glb')} == set(expected)
for name, labels in expected.items():
    b = (folder / (name+'.glb')).read_bytes()
    if len(sys.argv)>1:
        with zipfile.ZipFile(sys.argv[1]) as apk:
            assert apk.read('assets/models/'+name+'.glb') == b
    magic, version, length, size, kind = struct.unpack_from('<4sIII4s', b)
    assert (magic,version,length,kind)==(b'glTF',2,len(b),b'JSON')
    doc = json.loads(b[20:20+size])
    assert b[24+size:28+size]==b'BIN\0'
    active = []
    def walk(i):
        node = doc['nodes'][i]
        active.append(node)
        for child in node.get('children',[]): walk(child)
    for i in doc['scenes'][doc.get('scene',0)]['nodes']: walk(i)
    props = [n['extras']['prop'] for n in active if 'prop' in n.get('extras',{})]
    assert len(props)==labels and all(isinstance(s,str) and s.strip() for s in props)
    triangles = 0
    for node in active:
        if 'mesh' not in node: continue
        for p in doc['meshes'][node['mesh']]['primitives']:
            assert p.get('mode',4)==4
            idx = doc['accessors'][p['indices']]
            assert idx['componentType']==5123 and idx['count']%3==0
            triangles += idx['count']//3
            for key in ('POSITION','NORMAL','TEXCOORD_0'):
                a = doc['accessors'][p['attributes'][key]]
                assert a['componentType']==5126 and 'byteStride' not in doc['bufferViews'][a['bufferView']]
    print(name, triangles, 'triangles,',len(props),'labels',props)
