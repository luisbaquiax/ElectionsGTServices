# ADR 0007: Envío de correo por SMTP

## Estado

Aceptado.

## Contexto

Las revisiones de partidos y candidaturas y los empadronamientos se notifican por correo mediante un
servicio externo al backend. Los mensajes deben poder verificarse en la demostración, cada envío debe
quedar registrado y un fallo no puede revertir el trámite.

## Alternativas

| Alternativa | A favor | En contra |
|---|---|---|
| SMTP de una cuenta real, como Gmail | El correo llega a un buzón real; protocolo estándar | Requiere internet y contraseña de aplicación; tiene límites de envío |
| Mailpit en un contenedor | Funciona sin internet y muestra los mensajes en una página | No entrega a buzones reales |
| Proveedor con API, como SendGrid o Resend | Métricas y reintentos propios | Cuenta y remitente verificados; API específica del proveedor |

## Decisión

Usar el SMTP de una cuenta real. Solo `SmtpCorreoSender` conoce JavaMail. Los datos de conexión son
configuración externa, así que cambiar de servidor SMTP, incluso a Mailpit, no requiere código.

Hay dos políticas de registro:

| Notificaciones | Cuándo se guarda `PENDIENTE` | Si no se puede guardar |
|---|---|---|
| Obligatorias: revisiones y empadronamiento | En la transacción del trámite | Se revierte el trámite |
| Informativas: cuenta registrada y solicitud recibida o corregida | En otro hilo, después de confirmar la operación | Se pierde el aviso |

En ambas, el envío ocurre en otro hilo, sin transacción, y el resultado se guarda en una transacción
nueva.

Se guardan el asunto y los datos (`data`, en JSON), no el HTML. Cada envío o reintento llena una
plantilla Thymeleaf de `templates/correo` y manda HTML con texto plano alternativo.

## Consecuencias

- **Fallos del correo:** el trámite queda confirmado y la notificación, `FALLIDA` con una causa corta.
  El administrador puede reintentarla.
- **Datos guardados:** un reintento informa lo que ocurrió en el trámite, aunque la solicitud haya
  cambiado después. El listado no los muestra y nunca mencionan preferencias de voto.
- **Plantillas:** una con errores deja la notificación `FALLIDA`; al corregirla se puede reintentar. No
  se conserva una copia exacta de lo enviado si la plantilla cambia.
- **Voto:** emitirlo no genera correo. No es obligatorio y así la participación no sale del sistema.
- **Interrupciones:** al arrancar, las `PENDIENTE` pasan a `FALLIDA`. Reintentarlas puede repetir un
  correo que sí salió; es preferible a perderlo. Supone una sola instancia de la aplicación.
- **`ENVIADA`** significa que el servidor aceptó el mensaje. Un rebote posterior no se detecta.
- **Cifrado:** con `MAIL_SMTP_STARTTLS=true` no se envía si el servidor no ofrece STARTTLS.
- **Avisos que se pueden perder:** un informativo no queda registrado si la aplicación se detiene o la
  cola está llena antes de guardarlo. Es preferible a revertir una cuenta o una solicitud.
- **Pruebas:** usan un servidor SMTP local y no leen la cuenta real del `.env`.
