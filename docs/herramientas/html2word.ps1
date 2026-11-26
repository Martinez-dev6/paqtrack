param([string]$Html, [string]$Docx, [string]$Pdf)
# Abre el HTML con Microsoft Word y lo guarda como .docx (16) y .pdf (17).
$word = New-Object -ComObject Word.Application
$word.Visible = $false
$word.DisplayAlerts = 0
try {
    $doc = $word.Documents.Open($Html, $false, $true)
    $doc.SaveAs2([ref]$Docx, [ref]16)
    $doc.Close([ref]0)
    $doc = $word.Documents.Open($Docx)
    # Numero de pagina centrado al pie, como en el ejemplo APA
    $footer = $doc.Sections.Item(1).Footers.Item(1)
    $null = $footer.PageNumbers.Add(1, $true)
    $footer.Range.Font.Name = "Arial"
    $footer.Range.Font.Size = 12
    $doc.Styles.Item(-1).Font.Name = "Arial"   # estilo Normal

    # --- Paginacion: que nada quede "colgando" ---
    # 1) Ningun parrafo deja una linea sola arriba o abajo de la pagina (lineas viudas y huerfanas).
    # 2) Titulos y rotulos en negrita ("Reglas de negocio", "Requisitos EARS"...) van en la misma
    #    pagina que lo que sigue. Lo mismo para la linea que presenta una tabla o lista (termina en ":"
    #    o es una nota corta antes de una tabla).
    foreach ($p in $doc.Paragraphs) {
        $p.WidowControl = -1
        $r = $p.Range
        if ($r.Information(12)) { continue }          # dentro de una tabla: se trata abajo
        $t = $r.Text.Trim()
        if ($t.Length -eq 0) { continue }
        $p.KeepTogether = -1                          # el parrafo no se parte entre dos paginas
        $esTitulo = $p.OutlineLevel -lt 10
        $esRotulo = ($r.Font.Bold -eq -1) -and $t.Length -lt 90
        # La historia "Como... quiero... para..." y la linea de prioridad van con sus reglas.
        $presenta = $t.EndsWith(":") -or $t.StartsWith("Prioridad:") -or $t.StartsWith("Historia.")
        # Las listas cortas (reglas de negocio, aclaraciones) y las referencias no se parten.
        $siguiente = $p.Next(1)
        $enLista = $p.Range.ListFormat.ListType -ne 0 -and $siguiente -ne $null -and $siguiente.Range.ListFormat.ListType -ne 0
        $enReferencias = $p.FirstLineIndent -lt 0 -and $siguiente -ne $null -and $siguiente.FirstLineIndent -lt 0
        if ($esTitulo -or $esRotulo -or $presenta -or $enLista -or $enReferencias) { $p.KeepWithNext = -1 }
    }
    # 3) Tablas: ninguna fila se parte entre dos paginas. Las tablas de hasta 12 filas van completas
    #    en una sola pagina. Los recuadros Given/When/Then (una sola celda) se mantienen enteros si
    #    caben en media pagina; si son mas largos, pueden continuar en la siguiente.
    #    Despues de cada tabla se deja un espacio antes del siguiente parrafo.
    foreach ($tbl in $doc.Tables) {
        $filas = $tbl.Rows.Count
        if ($filas -eq 1) {
            $lineas = $tbl.Range.Paragraphs.Count
            $tbl.Rows.AllowBreakAcrossPages = [int]($lineas -gt 30) * -1
        } else {
            $tbl.Rows.AllowBreakAcrossPages = 0
            # La fila de encabezado se repite si la tabla continua en otra pagina.
            $tbl.Rows.Item(1).HeadingFormat = -1
            # Solo las tablas cortas (poco texto) van enteras; las altas empiezan bajo su titulo y
            # continuan en la pagina siguiente con el encabezado repetido.
            if ($filas -le 12 -and $tbl.Range.Text.Length -lt 1300) {
                for ($i = 1; $i -lt $filas; $i++) {
                    $tbl.Rows.Item($i).Range.ParagraphFormat.KeepWithNext = -1
                }
            } else {
                $tbl.Rows.Item(1).Range.ParagraphFormat.KeepWithNext = -1
            }
        }
        # El parrafo que presenta la tabla (justo antes) va en la misma pagina que ella.
        $antes = $tbl.Range.Previous(4, 1)                # 4 = wdParagraph
        if ($antes -ne $null -and -not $antes.Information(12)) { $antes.ParagraphFormat.KeepWithNext = -1 }
        $siguiente = $tbl.Range
        $null = $siguiente.Collapse(0)                    # fin de la tabla
        $espacio = if ($filas -eq 1) { 6 } else { 10 }
        $siguiente.ParagraphFormat.SpaceBefore = [Math]::Max($siguiente.ParagraphFormat.SpaceBefore, $espacio)
    }
    $doc.Save()
    $doc.SaveAs2([ref]$Pdf, [ref]17)
    "Paginas: " + $doc.ComputeStatistics(2)
    $doc.Close([ref]0)
} finally {
    $word.Quit()
    [System.Runtime.InteropServices.Marshal]::ReleaseComObject($word) | Out-Null
}
