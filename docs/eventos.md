# Catálogo de eventos

Eventos implementados. Viajan por el exchange `electionsgt.eventos` de RabbitMQ, desde el outbox del productor
(ADR 0015). La entrega es al menos una vez: todo consumidor ignora un `idEvento` repetido.

## Sobre común

```json
{
  "idEvento": "7d0f3a52-5c0e-4a53-9d0c-0f4f0f3f7b11",
  "tipoEvento": "EleccionAbierta",
  "versionEvento": 1,
  "ocurridoEn": "2027-06-27T13:00:00Z",
  "servicioProductor": "adminelectoral",
  "idAgregado": "1",
  "traceId": "4bf92f3577b34da6a3ce929d0e0e4736",
  "datos": { "eleccionId": 1, "abiertaEn": "2027-06-27T13:00:00Z" }
}
```

## Resumen

Todos están en la versión 1.

| Evento | Llave | Productor | Consumidores |
|---|---|---|---|
| `CuentaRegistrada` | `users.cuenta.registrada` | Users | Notification |
| `PartidoEnviado` | `adminelectoral.partido.enviado` | AdminElectoral | Notification |
| `CandidaturaEnviada` | `adminelectoral.candidatura.enviada` | AdminElectoral | Notification |
| `RevisionResuelta` | `adminelectoral.revision.resuelta` | AdminElectoral | Notification |
| `EmpadronamientoConfirmado` | `padron.empadronamiento.confirmado` | Padron | Notification, Voting |
| `EleccionProgramada` | `adminelectoral.eleccion.programada` | AdminElectoral | Padron, Voting |
| `EleccionAbierta` | `adminelectoral.eleccion.abierta` | AdminElectoral | Voting |
| `EleccionCerrada` | `adminelectoral.eleccion.cerrada` | AdminElectoral | Voting |
| `ResultadosDefinitivosPublicados` | `voting.resultados.publicados` | Voting | AdminElectoral |

`AdminElectoralService` consume `ResultadosDefinitivosPublicados` por `adminelectoral.voting.q` y solo usa `eleccionId`.
`NotificationService` consume los cinco que le corresponden, por las colas
`notifications.users.q`, `notifications.adminelectoral.q` y `notifications.padron.q`.
`PadronService` consume `EleccionProgramada` por `padron.adminelectoral.q`. `VotingService` consume los cuatro suyos por
`voting.adminelectoral.q` y `voting.padron.q`.

Un evento sin ninguna cola que lo reciba queda pendiente en el outbox y se reintenta, y los posteriores del
mismo servicio esperan detrás de él.

## Datos de cada evento

**CuentaRegistrada**

```json
{ "usuarioId": 7, "correo": "ana@example.com", "registradaEn": "2027-01-10T15:00:00Z" }
```

**PartidoEnviado.** `anterior` es nulo si la solicitud es nueva; al corregir, `OBSERVADO`.

```json
{
  "partidoId": 5, "nombre": "Alianza", "siglas": "ALI", "representante": "1000000000101",
  "anterior": null, "enviadoEn": "2027-01-15T18:00:00Z"
}
```

**CandidaturaEnviada.** `municipio` es nulo para `PRESIDENCIA`.

```json
{
  "candidaturaId": 9, "nombre": "Ana Pérez", "cargo": "ALCALDIA", "municipio": "0101",
  "representante": "1000000000101", "anterior": null, "enviadaEn": "2027-02-10T18:00:00Z"
}
```

**RevisionResuelta.** `tramite` es `PARTIDO` o `CANDIDATURA`; `estado`, `APROBADO`, `OBSERVADO` o `RECHAZADO`.

```json
{
  "tramite": "PARTIDO", "solicitudId": 5, "nombre": "Alianza", "representante": "1000000000101",
  "estado": "OBSERVADO", "motivo": "Logotipo ilegible", "revisadaEn": "2027-01-16T18:00:00Z"
}
```

**EmpadronamientoConfirmado.** `NotificationService` no usa `eleccionId`, `municipio` ni `mesaId`; son para
`VotingService`.

```json
{
  "empadronamientoId": 3, "eleccionId": 1, "eleccion": "Elecciones 2027",
  "ciudadano": "1000000000101", "municipio": "0101", "mesaId": 8, "mesa": "M-2",
  "centro": "Escuela Central", "direccion": "Zona 1", "registradoEn": "2027-03-01T18:00:00Z"
}
```

**EleccionProgramada.** Solo lleva candidaturas aprobadas y municipios con centros.

```json
{
  "eleccionId": 1, "codigo": "EG-2027", "nombre": "Elecciones 2027",
  "limiteEmpadronamiento": "2027-05-01T06:00:00Z",
  "inicioJornada": "2027-06-27T13:00:00Z", "cierreJornada": "2027-06-28T00:00:00Z",
  "candidaturas": [
    {
      "id": 9, "cargo": "ALCALDIA", "municipio": "0101", "nombre": "Ana Pérez",
      "partido": "Alianza", "siglas": "ALI", "fotografiaId": 30
    }
  ],
  "municipios": [
    {
      "codigo": "0101", "nombre": "Guatemala", "departamento": "01",
      "nombreDepartamento": "Guatemala"
    }
  ]
}
```

**EleccionAbierta**

```json
{ "eleccionId": 1, "abiertaEn": "2027-06-27T13:00:00Z" }
```

**EleccionCerrada**

```json
{ "eleccionId": 1, "cerradaEn": "2027-06-28T00:00:00Z" }
```

**ResultadosDefinitivosPublicados.** Sin votos ni totales: se consultan en `VotingService`.

```json
{ "eleccionId": 1, "publicadosEn": "2027-06-28T01:00:00Z" }
```

## Datos personales

Los avisos llevan el CUI del representante, porque `NotificationService` lo necesita para pedir su correo a
`Users`. `EmpadronamientoConfirmado` lleva el del ciudadano. Emitir un voto no publica nada, y ningún evento relaciona a una persona con sus votos.
