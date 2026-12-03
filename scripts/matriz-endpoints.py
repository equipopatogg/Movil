"""Inventario Retrofit y trazabilidad explícita. No infiere cobertura de nombres ni de texto libre."""
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ROUTE = re.compile(r'@(GET|POST|PUT|PATCH|DELETE)\("([^"]+)"\)|@HTTP\(method = "(\w+)", path = "([^"]+)"')


def operation(method, path):
    return method.upper(), '/' + re.sub(r'\{[^}]+\}', '{}', path.split('?')[0]).strip('/')


def main():
    declarations = []
    for file in (ROOT / 'app/src/main/java').rglob('*.kt'):
        for a, b, c, d in ROUTE.findall(file.read_text(encoding='utf-8')):
            declarations.append(operation(a or c, b or d))
    mapping = {operation(row['method'], row['path']): row['tests'] for row in
               json.loads((ROOT / 'docs/pruebas/operaciones.json').read_text(encoding='utf-8'))['endpoints']}
    keys = sorted(set(declarations))
    links = {key: {k: [f"{t['class'].split('.')[-1]}.{t['name']}"] for k, t in tests.items()}
             for key, tests in mapping.items()}
    for line in (ROOT / 'docs/pruebas/vinculos-auditoria.tsv').read_text(encoding='utf-8').splitlines():
        if not line or line.startswith('#'):
            continue
        category, case, routes = line.split(';')
        for route in routes.split('|'):
            method, path = route.split()
            key = operation(method, 'api/v1/' + path)
            if key not in keys:
                raise ValueError(route)
            links.setdefault(key, {}).setdefault(category, []).append(case)
    lines = ['# Operaciones HTTP del cliente Android', '',
             f'{len(declarations)} declaraciones Retrofit; {len(keys)} operaciones únicas.', '',
             'Vínculos explícitos de operaciones.json y vinculos-auditoria.tsv. — significa pendiente de evidencia,',
             'no ausencia de prueba. Esta tabla no acredita ejecución ni accesibilidad desde UI.', '',
             '| Método | Ruta normalizada | Unitaria | Integración | Seguridad |', '|---|---|---|---|---|']
    for method, path in keys:
        tests = links.get((method, path), {})
        cells = [', '.join(tests[k]) if k in tests else '—'
                 for k in ('unit', 'integration', 'security')]
        lines.append('| ' + ' | '.join([method, f'`{path}`', *cells]) + ' |')
    (ROOT / 'docs/pruebas/matriz-endpoints.md').write_text('\n'.join(lines) + '\n', encoding='utf-8')


if __name__ == '__main__':
    main()
