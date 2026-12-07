import re,os,json,sys
R='/tmp/claude-0/-home-claude/e2e2a1ea-2802-5c5f-8206-9605d72f9e6a/scratchpad/gtnlrepo/repo'
def src(cls):
    for root,_,fs in os.walk(R+'/src/main/java/com/science/gtnl/common/machine/multiblock'):
        if cls+'.java' in fs: return open(os.path.join(root,cls+'.java')).read()
def bal(s,i):
    d=0
    for j in range(i,len(s)):
        if s[j]=='(':d+=1
        elif s[j]==')':
            d-=1
            if d==0:return j
def elements(cls):
    s=src(cls); out={}
    for m in re.finditer(r"\.addElement\(\s*'(.)',",s):
        e=bal(s,m.start()+len('.addElement'))
        out[m.group(1)]=re.sub(r'\s+',' ',s[m.end():e]).strip()
    return out
def hatch_info(expr):
    """(abilities list, chained casing expr) for a hatch adder element"""
    al=re.search(r'atLeast\((.*?)\)\s*\.(casingIndex|hint|dot|build)',expr)
    hs=re.findall(r'HatchElement\.(\w+)|\b(ParallelCon|InputHatch|OutputHatch)\b', al.group(1)) if al else []
    names=[a or b for a,b in hs]
    if al and 'ParallelCon' in al.group(1): names.append('ParallelCon')
    ch=re.search(r'buildAndChain\((.*)\)\s*$',expr)
    chain=ch.group(1) if ch else ''
    m=re.search(r'onElementPass\([^,]*,\s*(.*)\)\s*$',chain)
    if m: chain=m.group(1)
    return sorted(set(names)), chain.strip()
if __name__=='__main__':
    for c in sys.argv[1:]:
        print('==',c)
        for k,v in elements(c).items():
            if 'buildHatchAdder' in v: print(' ',k,'HATCH',hatch_info(v))
            else: print(' ',k,v[:160])
