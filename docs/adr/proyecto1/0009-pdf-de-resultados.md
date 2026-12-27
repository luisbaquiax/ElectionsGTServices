# ADR 0009: Exportación de resultados a PDF

## Estado

Aceptado.

## Contexto

Los resultados definitivos se consultan en un mismo endpoint, en JSON o en PDF según `Accept`.

## Alternativas

| Biblioteca | A favor | En contra |
|---|---|---|
| OpenPDF | Tablas con encabezados repetidos en cada página; licencia LGPL/MPL | API antigua, heredada de iText 4 |
| Apache PDFBox | Licencia Apache 2.0, muy mantenida | Sin tablas: hay que calcular posiciones y saltos de página |
| iText | La más completa | Licencia AGPL o comercial |

## Decisión

Usar OpenPDF detrás del puerto `IResultadosPdf`.

## Consecuencias

- El PDF aplica los filtros de la consulta, pero no la paginación.
- Los nombres de departamentos y municipios vienen de RENAP. Si falla, el PDF usa los códigos: un
  resultado público no debe depender de un servicio externo.
- Con `*/*`, sin `Accept` o si el cliente prefiere ambos por igual, se responde JSON.
