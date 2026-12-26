"""Prepara la página para la app: python3 web.py origen.html bajo-real.js"""
import shutil, sys
h = open(sys.argv[1], encoding='utf-8').read()
def cambia(a, b):
    global h
    assert h.count(a) == 1, (h.count(a), a)
    h = h.replace(a, b)
cambia('</style>', '.rec .how,.rec .how+.btn{display:none}\n</style>')
cambia('Si estás en el navegador, da permiso al micrófono para claude.ai y vuelve a pulsar. En la app de Claude, graba con el móvil.',
       'Actívalo en Ajustes, Aplicaciones, Aprende bajo, Permisos, y vuelve a pulsar.')
open('app/src/main/assets/www/index.html', 'w', encoding='utf-8').write(h)
shutil.copy(sys.argv[2], 'app/src/main/assets/www/bajo-real.js')
