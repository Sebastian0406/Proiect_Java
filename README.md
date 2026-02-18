# ContrastApp - Sistem de Procesare și Analiză Digitală a Imaginilor

## Descriere Generală
**ContrastApp** este o aplicație desktop dezvoltată în limbajul Java (Swing/AWT) dedicată prelucrării imaginilor prin manipularea gamei dinamice. Proiectul implementează algoritmi de îmbunătățire a contrastului prin metode punctuale (transformări neliniare) și metode globale (egalizarea histogramei), oferind în același timp instrumente de analiză statistică în timp real.

---

## Funcționalități Cheie
* **Procesare Multi-bit**: Aplicația lucrează nativ cu imagini pe **8 biți** (tonuri de gri) și **24 biți** (RGB), gestionând canalele de culoare în mod independent.
* **Algoritmi de Contrast Nelinari**:
    * **Compandarea domeniului**: Utilizarea unei curbe logaritmice pentru a destinde zonele cu intensitate scăzută (subexpuse).
    * **Expandarea domeniului**: O transformare exponențială care comprimă zonele întunecate și extinde zonele luminoase.
* **Analiză Statistică Avansată**:
    * **Histograme Comparate**: Vizualizarea distribuției pixelilor înainte și după procesare.
    * **Vizualizare LUT (Look-Up Table)**: Afișarea grafică a funcției de transfer matematice în timp real.
* **Egalizare Automată**: Implementarea unui algoritm bazat pe funcția de distribuție cumulativă (CDF) pentru optimizarea automată a contrastului.
* **Export Versatil**: Suport pentru salvarea rezultatelor în format **JPG** (imagine) și **PDF** (document).

---

## Fundamentare Matematică

### 1. Transformarea Logaritmică (Compandare)
Această funcție extinde valorile pixelilor închiși conform formulei:
$$s = \frac{\ln(1 + a \cdot r)}{\ln(1 + a)}$$
Unde $r$ este intensitatea de intrare, $s$ este cea de ieșire, iar $a$ este parametrul de control.



### 2. Transformarea Exponențială (Expandare)
Este transformarea inversă, având rolul de a crește contrastul global:
$$s = \frac{e^{a \cdot r} - 1}{e^a - 1}$$
.

### 3. Egalizarea Histogramei
Se bazează pe normalizarea distribuției intensităților utilizând CDF (Cumulative Distribution Function):
$$h(v) = \text{round} \left( \frac{cdf(v) - cdf_{min}}{(M \times N) - cdf_{min}} \times 255 \right)$$
.



---

## 🛠️ Detalii de Implementare
* **Tehnologii**: Java Swing, AWT, ImageIO.
* **Arhitectură**:
    * `processImage()`: Metodă principală pentru procesarea pixel cu pixel.
    * `HistogramPanel`: Componentă personalizată pentru reprezentarea statistică a datelor.
    * `saveAsPDF()`: Modul de export ce utilizează `PrinterJob` pentru generarea documentelor.

---

## 📋 Mod de Utilizare
1. **Încărcare**: Se folosește butonul "Încarcă Imagine" pentru a importa un fișier.
2. **Setări**: Se selectează metoda de contrast dorită și se ajustează parametrul $a$ din slider.
3. **Analiză**: Se observă modificările în graficul LUT și în histogramele generate.
4. **Salvare**: Se exportă rezultatul final prin butonul "Salvează".