import re, sys
pid = sys.argv[1]
pat = re.compile(rb'https?://[\x21-\x7e]{10,600}')
vid = re.compile(r'm3u8|\.mp4|\.mpd|\.flv|\.ts\b')
bad = re.compile(r'applovin|applvn|google|gstatic|doubleclick')
skip = ('.so', '.apk', '.odex', '.vdex', '.art', '.oat')
seen = set()
mem = open('/proc/%s/mem' % pid, 'rb', 0)
for l in open('/proc/%s/maps' % pid).read().splitlines():
    p = l.split()
    if 'r' not in p[1]:
        continue
    if len(p) > 5 and (p[5].endswith(skip) or p[5].startswith(('/system', '/apex', '/vendor'))):
        continue
    a, b = [int(x, 16) for x in p[0].split('-')]
    if b - a > 300 * 1024 * 1024:
        continue
    try:
        mem.seek(a)
        d = mem.read(b - a)
    except Exception:
        continue
    for m in pat.finditer(d):
        u = m.group().decode('ascii', 'ignore')
        if vid.search(u) and not bad.search(u):
            seen.add(u)
for u in sorted(seen):
    print(u[:150])
print('count:', len(seen))
