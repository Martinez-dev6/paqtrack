// Convierte los documentos de entrega (Markdown con marcas de pandoc) a HTML con estilo APA,
// para que Microsoft Word los abra y los guarde como .docx y .pdf. Sin dependencias.
const fs = require('fs');

const [, , entrada, salida] = process.argv;
const lineas = fs.readFileSync(entrada, 'utf8').replace(/\r/g, '').split('\n');

const esc = s => s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');

function inline(texto) {
  let t = texto.replace(/\\</g, '\u0001').replace(/\\>/g, '\u0002');
  const codigos = [];
  t = t.replace(/`([^`]+)`/g, (_, c) => { codigos.push(c); return `\u0003${codigos.length - 1}\u0003`; });
  t = esc(t);
  t = t.replace(/\*\*([^*]+)\*\*/g, '<b>$1</b>');
  t = t.replace(/(^|[^*])\*([^*\s][^*]*?)\*/g, '$1<i>$2</i>');
  t = t.replace(/\[([^\]]+)\]\(([^)]+)\)/g, '$1');
  t = t.replace(/\u0003(\d+)\u0003/g, (_, i) => `<span class="code">${esc(codigos[+i])}</span>`);
  return t.replace(/\u0001/g, '&lt;').replace(/\u0002/g, '&gt;');
}

const html = [];
let i = 0;
let parrafo = [];
const cerrarParrafo = () => {
  if (parrafo.length) { html.push(`<p>${inline(parrafo.join(' '))}</p>`); parrafo = []; }
};

while (i < lineas.length) {
  const l = lineas[i];
  if (l.startsWith('::: {custom-style="Cover"}')) {
    cerrarParrafo();
    const bloque = [];
    i++;
    while (!lineas[i].startsWith(':::')) { if (lineas[i].trim()) bloque.push(lineas[i].trim()); i++; }
    html.push('<div class="portada">');
    bloque.forEach((b, n) => html.push(`<p class="${n === 0 ? 'titulo' : 'linea'}">${inline(b)}</p>`));
    html.push('</div><br clear="all" style="page-break-before:always">');
    i++; continue;
  }
  if (l.startsWith('::: {custom-style="Bibliography"}')) {
    cerrarParrafo();
    i++;
    while (!lineas[i].startsWith(':::')) { if (lineas[i].trim()) html.push(`<p class="ref">${inline(lineas[i].trim())}</p>`); i++; }
    i++; continue;
  }
  if (l.startsWith('```{=openxml}')) { i++; while (!lineas[i].startsWith('```')) i++; i++; continue; }
  if (l.startsWith('```')) {
    cerrarParrafo();
    // Un recuadro por escenario: asi cada uno queda entero en una pagina.
    const escenarios = [];
    i++;
    while (!lineas[i].startsWith('```')) {
      if (/^Scenario/.test(lineas[i]) || escenarios.length === 0) escenarios.push([]);
      escenarios[escenarios.length - 1].push(lineas[i]);
      i++;
    }
    escenarios.forEach(esc0 => {
      while (esc0.length && !esc0[esc0.length - 1].trim()) esc0.pop();
      const ps = esc0.map(linea => {
        const texto = esc(linea).replace(/ {2,}/g, m => '&nbsp;'.repeat(m.length)).replace(/^ /, '&nbsp;');
        return `<p class="g">${texto || '&nbsp;'}</p>`;
      });
      html.push(`<table class="gherkin"><tr><td>${ps.join('')}</td></tr></table>`);
    });
    i++; continue;
  }
  if (l.startsWith('|')) {
    cerrarParrafo();
    const filas = [];
    while (i < lineas.length && lineas[i].startsWith('|')) { filas.push(lineas[i]); i++; }
    const celdas = f => f.trim().replace(/^\|/, '').replace(/\|$/, '').split(/(?<!\\)\|/).map(c => c.trim());
    const cab = celdas(filas[0]);
    html.push('<table><tr>' + cab.map(c => `<th><p class="c">${inline(c)}</p></th>`).join('') + '</tr>');
    filas.slice(2).forEach(f => html.push('<tr>' + celdas(f).map(c => `<td><p class="c">${inline(c)}</p></td>`).join('') + '</tr>'));
    html.push('</table>');
    continue;
  }
  const h = l.match(/^(#{1,3}) (.*)$/);
  if (h) { cerrarParrafo(); html.push(`<h${h[1].length}>${inline(h[2])}</h${h[1].length}>`); i++; continue; }
  if (l.startsWith('- ')) {
    cerrarParrafo();
    html.push('<ul>');
    while (i < lineas.length && lineas[i].startsWith('- ')) { html.push(`<li>${inline(lineas[i].slice(2))}</li>`); i++; }
    html.push('</ul>');
    continue;
  }
  if (/^\d+\. /.test(l)) {
    cerrarParrafo();
    html.push('<ol>');
    while (i < lineas.length && /^\d+\. /.test(lineas[i])) {
      let item = lineas[i].replace(/^\d+\. /, '');
      i++;
      // Lineas siguientes con sangria pertenecen al mismo punto.
      while (i < lineas.length && /^ {2,}\S/.test(lineas[i])) { item += ' ' + lineas[i].trim(); i++; }
      html.push(`<li>${inline(item)}</li>`);
    }
    html.push('</ol>');
    continue;
  }
  if (!l.trim()) { cerrarParrafo(); i++; continue; }
  parrafo.push(l.trim());
  i++;
}
cerrarParrafo();

const css = `
@page Section1 { size: 8.5in 11in; margin: 1in 1in 1in 1in; mso-header-margin: .5in; mso-footer-margin: .5in; }
div.Section1 { page: Section1; }
body { font-family: Arial; font-size: 12pt; }
p { margin: 0 0 8pt 0; line-height: 150%; text-align: left; }
.portada { text-align: center; padding-top: 2.5in; }
.portada p { text-align: center; line-height: 200%; margin: 0 0 12pt 0; }
.portada p.titulo { font-weight: bold; margin-bottom: 24pt; }
h1 { font-family: Arial; font-size: 12pt; font-weight: bold; text-align: center; margin: 18pt 0 10pt 0; page-break-after: avoid; }
h2 { font-family: Arial; font-size: 12pt; font-weight: bold; margin: 16pt 0 8pt 0; page-break-after: avoid; }
h3 { font-family: Arial; font-size: 12pt; font-weight: bold; font-style: italic; margin: 12pt 0 6pt 0; page-break-after: avoid; }
table { border-collapse: collapse; width: 100%; margin: 4pt 0 12pt 0; }
th, td { border: 1px solid #000000; padding: 3pt 5pt; font-size: 10pt; vertical-align: top; line-height: 115%; }
th { background: #E7E6E6; font-weight: bold; text-align: left; }
ul { margin: 0 0 8pt 0; }
li { margin-bottom: 4pt; line-height: 140%; }
table.gherkin { margin: 0 0 6pt 0; }
table.gherkin td { background: #F7F7F7; border: 1px solid #A6A6A6; padding: 5pt 6pt; }
p.c { margin: 0; line-height: 115%; font-size: 10pt; }
p.g { font-family: Consolas; font-size: 8pt; margin: 0; line-height: 120%; }
.code { font-family: Consolas; font-size: 10pt; }
p.ref { margin-left: .5in; text-indent: -.5in; line-height: 200%; }
`;

const titulo = (lineas.find(x => x.startsWith('**')) || 'Documento').replace(/\*/g, '');
fs.writeFileSync(salida, `<!DOCTYPE html>
<html lang="es"><head><meta charset="utf-8"><title>${esc(titulo)}</title><style>${css}</style></head>
<body><div class="Section1">
${html.join('\n')}
</div></body></html>`, 'utf8');
console.log('HTML generado:', salida, `(${html.length} bloques)`);
