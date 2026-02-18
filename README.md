# ContrastApp - Procesare Digitală de Imagini

## Descriere
Aplicație Java pentru îmbunătățirea contrastului prin metode neliniare și statistice.

## Funcționalități
* Prelucrare imagini 8 biți și 24 biți.
* Compandare (Log) și Expandare (Exp).
* Egalizare automată a histogramei (perfect contrast).
* Salvare în format JPG și PDF.

## Formule utilizate
1. Log: s = ln(1 + a*r) / ln(1 + a)
2. Exp: s = (exp(a*r) - 1) / (exp(a) - 1)