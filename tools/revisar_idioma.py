#!/usr/bin/env python3
"""Avisa de textos nuevos que un movil en otro idioma podria ver en espanol.

Uso (desde la carpeta del proyecto):
  python3 tools/revisar_idioma.py            lista lo nuevo, sin revisar
  python3 tools/revisar_idioma.py --aceptar  apunta lo listado como ya revisado

Un texto esta resuelto si va en pareja: s("es", "en"), t("es", "en"), T.t("es") con su ingles en T.java,
o "en ? ingles : espanol". Las pantallas (Activity) se traducen solas si el texto esta en Lang.java; lo que
se dibuja en un widget, los avisos y los cuadros de dialogo NO: necesitan una de las formas de arriba."""
import os, re, sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.join(HERE, '..', 'app', 'src', 'main', 'java', 'com', 'blackbearblan', 'widgets')
SEEN = os.path.join(HERE, 'idioma_revisado.txt')
STR = r'"(?:[^"\\\n]|\\.)*"'
CAT = STR + r'(?:\s*\+\s*' + STR + r')*'
# parece texto para personas: acentos, dos palabras, o una palabra que empieza en mayuscula
HUMAN = re.compile(r'[áéíóúñ¿¡]|^\W*[A-ZÁÉÍÓÚÑ][A-Za-zÁÉÍÓÚáéíóúñÑ]{2,}|[A-Za-záéíóúñ]{2,} [A-Za-záéíóúñ]{2,}')
FIXED = re.compile(r'language=es|hl=es|lang=es|Language=es|espinof\.com/index')

def value(expr):
    text = ''.join(m[1:-1] for m in re.findall(STR, expr))
    text = re.sub(r'\\u([0-9a-fA-F]{4})', lambda g: chr(int(g.group(1), 16)), text)
    return text.replace('\\"', '"').replace('\\n', ' ')

def blank(match):
    return re.sub(r'[^\n]', ' ', match.group(0))

found = {}
for folder, _, names in os.walk(ROOT):
    for file in names:
        if not file.endswith(('.java', '.kt')) or file in ('Lang.java', 'T.java', 'Guia.java', 'Medios.java', 'Rss.java'):
            continue
        path = os.path.join(folder, file)
        name = os.path.relpath(path, ROOT)
        src = open(path, encoding='utf-8').read()
        src = re.sub(r'/\*.*?\*/|^\s*//[^\n]*', blank, src, flags=re.S | re.M)
        src = re.sub(r'\b(?:\w+\.)*(?:s|t)\(\s*' + CAT + r'(?:\s*,\s*' + CAT + r')?\s*\)', blank, src)
        src = re.sub(r'new String\[\]\s*\{[^{}]*\}\s*:\s*new String\[\]\s*\{[^{}]*\}', blank, src)
        src = re.sub(r'(?:\ben\b|\ben\(\)|english\([^()]*\))\s*\?\s*[^;:?]*?' + STR + r'[^;:?]*:\s*(?:' + CAT + r')', blank, src)
        for m in re.finditer(CAT, src):
            text = value(m.group(0))
            url = text.startswith(('http', '&', 'v1/'))
            if not (FIXED.search(text) or (not url and HUMAN.search(text))):
                continue
            before = src[max(0, m.start() - 40):m.start()]
            if re.search(r'(getString|putString|getInt|putInt|getBoolean|putBoolean|getSharedPreferences|Log\.\w|equals|'
                         r'startsWith|endsWith|contains|replace\w*|split|matches|compile|getExtra|putExtra)\s*\(\s*$', before):
                continue
            found.setdefault(name + '|' + text, src.count('\n', 0, m.start()) + 1)

seen = set(open(SEEN, encoding='utf-8').read().splitlines()) if os.path.exists(SEEN) else set()
new = sorted(k for k in found if k not in seen)
if '--aceptar' in sys.argv:
    open(SEEN, 'w', encoding='utf-8').write('\n'.join(sorted(found)) + '\n')
    print('Apuntados como revisados: %d' % len(found))
else:
    for key in new:
        name, text = key.split('|', 1)
        print('%s:%d  %s' % (name, found[key], text[:70]))
    print('Textos nuevos por revisar: %d' % len(new))
