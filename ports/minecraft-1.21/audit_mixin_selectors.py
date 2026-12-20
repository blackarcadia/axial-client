"""Check explicit mixin selectors against the pinned game's/mods' bytecode.
This is a static preflight; it cannot establish successful injection or behaviour.
"""
from pathlib import Path
import concurrent.futures
import json
import re
import subprocess

ROOT = Path(__file__).resolve().parent
GAME = Path.home()/'.gradle/caches/fabric-loom/minecraftMaven/net/minecraft/minecraft-merged/1.21-net.fabricmc.yarn.1_21.1.21+build.9-v2/minecraft-merged-1.21-net.fabricmc.yarn.1_21.1.21+build.9-v2.jar'
CP = Path('/tmp/axial-121-tools/classpath.txt').read_text().strip() + ':' + ':'.join(map(str, [GAME, ROOT/'client/build/classes/java/main', ROOT/'utils/build/classes/java/main', *sorted((ROOT/'dependencies').glob('*.jar')), *sorted((ROOT/'compile-libraries').glob('*.jar'))]))
entries=[]
for source in ROOT.glob('*/src/main/java/**/*.java'):
    text=source.read_text()
    annotation=re.search(r'@Mixin\(([^)]*)\)',text,re.S)
    if not annotation:
        continue
    value=annotation[1]
    imports={v.rsplit('.',1)[-1]:v for v in re.findall(r'import ([\w.]+);',text)}
    targets=[]
    if 'targets' in value:
        targets=re.findall(r'"([\w./$]+)"',value)
    else:
        for name in re.findall(r'([\w.]+)\.class',value):
            parts=name.split('.')
            targets.append(imports[parts[0]]+'$'+parts[1] if len(parts)==2 and parts[0] in imports else imports.get(name,name))
    selectors=[]
    for match in re.finditer(r'\bmethod\s*=\s*("[^"]+"|\{[^}]*\})',text):
        selectors += re.findall(r'"([^"]+)"',match[1])
    invokers=re.findall(r'@Invoker\(\s*"([^"]+)"',text)
    for target in targets:
        entries.append((source,target.replace('/','.'),selectors+invokers))

def inspect(target):
    result=subprocess.run(['javap','-p','-s','-classpath',CP,target],capture_output=True,text=True)
    if result.returncode:
        return target,None
    methods=set();lines=result.stdout.splitlines()
    for i,line in enumerate(lines):
        if '(' not in line or not line.rstrip().endswith(';'):
            continue
        match=re.search(r'([\w$]+)\(',line)
        if not match:
            continue
        name=match[1]
        if name==target.rsplit('.',1)[-1].rsplit('$',1)[-1]:name='<init>'
        descriptor=lines[i+1].strip().removeprefix('descriptor: ') if i+1<len(lines) else ''
        methods.add(name);methods.add(name+descriptor)
    return target,methods

with concurrent.futures.ThreadPoolExecutor(max_workers=4) as pool:
    found=dict(pool.map(inspect,sorted({entry[1] for entry in entries})))
issues=[]
for source,target,selectors in entries:
    methods=found[target]
    if methods is None:
        issues.append({'file':str(source.relative_to(ROOT)),'target':target,'issue':'target class not found'})
        continue
    for selector in selectors:
        if '*' in selector or selector in ['<init>','<clinit>']:
            continue
        if selector not in methods:
            issues.append({'file':str(source.relative_to(ROOT)),'target':target,'selector':selector})
(ROOT/'mixin-selector-audit.json').write_text(json.dumps(issues,indent=2)+'\n')
print('Checked',len(found),'target classes;',len(issues),'selectors need review (including inherited/optional targets).')
for issue in issues:
    print(issue['file'],issue.get('selector',issue.get('issue')))
