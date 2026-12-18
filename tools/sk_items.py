import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from px import *
STEEL={'k':(54,58,72,255),'s':(104,112,128,255),'t':(162,172,190,255),'u':(226,232,242,255)}
SLED=[
"................",
"................",
"................",
"................",
"............kkk.",
"...........ku.tk",
"...........k..tk",
"oooooooooooo..tk",
"ohlhlhlhlhlho.tk",
"omDmDmDmDmDmo.tk",
"oDdDdDdDdDdDo.tk",
".oooooooooooo.tk",
"..ks....ks...kt.",
"kuuuuuuuuuuuut..",
".kssssssssssk...",
"................",
]
CHEST=[
"................",
"................",
"..nnnnnnnn......",
"..nyCCCCCgn.....",
"..nCCCCCCCn.kkk.",
"..nnnyynnnnku.tk",
"..ncCgycCCnk..tk",
]
def sled(wood,chest=False):
    d,D,M,L,H=wood
    p=dict(STEEL); p.update({'o':tuple(max(0,int(c*0.5)) for c in d[:3])+(255,),'d':d,'D':D,'m':M,'l':L,'h':H,
       'c':(92,60,28,255),'C':(138,92,42,255),'g':(196,150,70,255),'y':(240,210,110,255),'n':(60,38,20,255)})
    rows=list(SLED)
    if chest: rows=CHEST+rows[7:]
    return sprite(rows,p)
SKATE_P={'o':(58,34,24,255),'B':(92,54,34,255),'m':(128,78,46,255),'l':(160,104,62,255),'h':(196,140,86,255),
   'w':(232,226,212,255),'W':(190,182,166,255)}; SKATE_P.update(STEEL)
SKATE=[
"................",
"....oooooo......",
"...ohllmmBo.....",
"...ohwWwWmo.....",
"...ohlmmmBo.....",
"...ohwWwWmo.....",
"...ohlmmmmBo....",
"...ohwWwWmmBoo..",
"...ohlmmmmmmmBo.",
"...ohlmmmmmmmlBo",
"...oBBmmmmmmmhBo",
"...ooBBBBBBBBBBo",
"....ooooooooooo.",
".....ks....sk..k",
".kkkkuuuuuuuuuuk",
"..kssssssssssskk",
]
def skate(): return sprite(SKATE,SKATE_P)
WOODS=['oak','spruce','birch','dark_oak','cherry','pale_oak','jungle','acacia','mangrove','poplar','bamboo','crimson','warped']
def wood_ramp(w): return ramp_from(f'block/{w}_planks.png')
