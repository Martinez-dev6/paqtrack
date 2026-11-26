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
    $doc.Save()
    $doc.SaveAs2([ref]$Pdf, [ref]17)
    "Paginas: " + $doc.ComputeStatistics(2)
    $doc.Close([ref]0)
} finally {
    $word.Quit()
    [System.Runtime.InteropServices.Marshal]::ReleaseComObject($word) | Out-Null
}
