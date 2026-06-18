# Plantilla completa del parcial 2026

Estos archivos corresponden al esqueleto oficial enlazado por
`parcial_lab_2.pdf`. Estan listos para copiar sobre una copia nueva del
esqueleto y conservan `detectEntities`, `formatNERResult` y las estadisticas
originales, ademas de resolver todos los puntos nuevos.

```bash
cp templates/parcial_2026/*.scala RUTA_ESQUELETO/src/main/scala/
cp templates/parcial_2026/data/conferences.txt RUTA_ESQUELETO/data/
cd RUTA_ESQUELETO
sbt clean compile
```

Antes de usar la plantilla en un recuperatorio, comparar firmas, paquetes,
version de Scala y formato esperado: una variacion del examen puede requerir
adaptar nombres o reglas, no reemplazar archivos ciegamente.
