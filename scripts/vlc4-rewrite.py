#!/usr/bin/env python3
"""libVLC 4 build step: points the libVLC 3 calls in Dinbox's player (zu1) and the fixes (smali/dinboxfix)
to dinboxfix.Vlc4 (patch/libvlc4/src/dinboxfix/Vlc4.java), which answers them with the libVLC 4 track API.

Usage: vlc4-rewrite.py <decoded-apk-dir>   (exits 1 if an expected call site is missing or one is left over)
"""
import re, sys, os, glob

src = sys.argv[1]
files = [os.path.join(src, 'smali', 'zu1.smali')] + sorted(glob.glob(os.path.join(src, 'smali', 'dinboxfix', '*.smali')))
MP = 'Lorg/videolan/libvlc/MediaPlayer;'
IM = 'Lorg/videolan/libvlc/interfaces/IMedia;'
V4 = 'Ldinboxfix/Vlc4;'
PLAYER = ['getAudioTracks', 'getSpuTracks', 'getAudioTracksCount', 'getSpuTracksCount', 'getAudioTrack',
          'getSpuTrack', 'setAudioTrack', 'setSpuTrack', 'getCurrentVideoTrack']
MEDIA = ['getTrackCount', 'getTrack']
FIELDS = {  # iget of a field whose type changed -> Vlc4 getter
    'Lorg/videolan/libvlc/interfaces/IMedia$AudioTrack;->id:I': ('trackId', 'Lorg/videolan/libvlc/interfaces/IMedia$Track;'),
    'Lorg/videolan/libvlc/interfaces/IMedia$VideoTrack;->id:I': ('trackId', 'Lorg/videolan/libvlc/interfaces/IMedia$Track;'),
    'Lorg/videolan/libvlc/interfaces/IMedia$Track;->id:I': ('trackId', 'Lorg/videolan/libvlc/interfaces/IMedia$Track;'),
    'Lorg/videolan/libvlc/interfaces/IMedia$Stats;->decodedVideo:I': ('decodedVideo', 'Lorg/videolan/libvlc/interfaces/IMedia$Stats;'),
    'Lorg/videolan/libvlc/interfaces/IMedia$Stats;->displayedPictures:I': ('displayedPictures', 'Lorg/videolan/libvlc/interfaces/IMedia$Stats;'),
}
counts = {}

def bump(k):
    counts[k] = counts.get(k, 0) + 1

for f in files:
    s = open(f, encoding='utf-8').read()
    o = s

    def call(m):
        kind, rng, regs, cls, name, args, ret = m.groups()
        if (cls == MP and name in PLAYER) or (cls == IM and name in MEDIA):
            bump(name)
            return 'invoke-static%s {%s}, %s->%s(%s%s)%s' % (rng or '', regs, V4, name, cls, args, ret)
        return m.group(0)
    s = re.sub(r'invoke-(virtual|interface)(/range)? \{([^}]*)\}, (L[^;]+;)->(\w+)\(([^)]*)\)(\S+)', call, s)

    def field(m):
        ind, dst, obj, ref = m.groups()
        if ref not in FIELDS:
            return m.group(0)
        name, typ = FIELDS[ref]
        bump(name)
        return '%sinvoke-static {%s}, %s->%s(%s)I\n\n%smove-result %s' % (ind, obj, V4, name, typ, ind, dst)
    s = re.sub(r'([ \t]*)iget ([vp]\d+), ([vp]\d+), (\S+)', field, s)

    n = s.count('Lorg/videolan/libvlc/util/AndroidUtil;->isLolliPopOrLater:Z')
    if n:
        s = re.sub(r'sget-boolean ([vp]\d+), Lorg/videolan/libvlc/util/AndroidUtil;->isLolliPopOrLater:Z', r'const/4 \1, 0x1', s)
        counts['isLolliPopOrLater'] = counts.get('isLolliPopOrLater', 0) + n
    if s != o:
        open(f, 'w', encoding='utf-8').write(s)

need = PLAYER + MEDIA + ['trackId', 'decodedVideo', 'displayedPictures', 'isLolliPopOrLater']
missing = [k for k in need if not counts.get(k)]
left = []
for f in files:
    s = open(f, encoding='utf-8').read()
    for k in PLAYER:
        if MP + '->' + k + '(' in s: left.append((f, k))
    for k in MEDIA:
        if IM + '->' + k + '(' in s: left.append((f, k))
    for r in FIELDS:
        if r in s: left.append((f, r))
print('vlc4-rewrite:', ', '.join('%s %d' % (k, counts.get(k, 0)) for k in need))
if missing or left:
    print('vlc4-rewrite: call site not found:', missing, 'left over:', left)
    sys.exit(1)
