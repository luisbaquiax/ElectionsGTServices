-- Datos ficticios: correos ya enviados y uno FALLIDO, para mostrar el reintento.
-- Solo se carga con el perfil "demo-datos". Los ids son fijos y coinciden con los de los demás servicios:
-- cuenta del ciudadano n = n + 3; mesa, partido y candidatura con el mismo número en todas las bases.

-- Todas las fechas parten del mismo instante: DEMO_FECHA_BASE o el inicio del día en Guatemala.
CREATE TEMP TABLE demo_base ON COMMIT DROP AS
SELECT coalesce(nullif('${demo_fecha_base}', '')::timestamptz,
                date_trunc('day', now(), 'America/Guatemala')) AS dia;

INSERT INTO notifications.notification
    (event_id, recipient_email, procedure_type, reference_id, procedure_status, subject, data,
     send_status, attempts, last_attempt_at, next_attempt_at, created_at, sent_at)
SELECT ('00000000-0000-4000-8001-' || lpad(n::text, 12, '0'))::uuid, 'ciudadano' || lpad(n::text, 2, '0') || '@example.com',
       'CUENTA', n + 3, 'REGISTRADO', 'Cuenta registrada',
       jsonb_build_object('fecha', to_char((b.dia - interval '80 days') AT TIME ZONE 'America/Guatemala', 'DD/MM/YYYY HH24:MI') || ' (hora de Guatemala)'),
       'ENVIADA', 1, b.dia - interval '80 days', NULL, b.dia - interval '80 days', b.dia - interval '80 days'
FROM demo_base b CROSS JOIN generate_series(1, 50) AS n;

-- Resultado de las revisiones, para el representante de cada partido.
INSERT INTO notifications.notification
    (event_id, recipient_cui, recipient_email, procedure_type, reference_id, procedure_status, reason,
     subject, data, send_status, attempts, last_attempt_at, next_attempt_at, last_error, created_at, sent_at)
SELECT ('00000000-0000-4000-8002-' || lpad(r.id::text, 12, '0'))::uuid, r.representante, r.correo,
       r.tramite, r.id, r.estado, r.motivo, 'Solicitud de ' || lower(r.tramite) || ': ' || r.estado,
       jsonb_build_object('tramite', lower(r.tramite), 'nombre', r.nombre, 'fecha',
                          to_char((b.dia - make_interval(days => r.hace)) AT TIME ZONE 'America/Guatemala', 'DD/MM/YYYY HH24:MI') || ' (hora de Guatemala)'),
       CASE WHEN r.enviada THEN 'ENVIADA' ELSE 'FALLIDA' END,
       CASE WHEN r.enviada THEN 1 ELSE 5 END,
       b.dia - make_interval(days => r.hace), NULL,
       CASE WHEN NOT r.enviada THEN 'El servidor de correo no respondió.' END,
       b.dia - make_interval(days => r.hace),
       CASE WHEN r.enviada THEN b.dia - make_interval(days => r.hace) END
FROM demo_base b
CROSS JOIN (VALUES
    (1, 'PARTIDO', '2884964280101', 'Alianza Ciudadana', 'APROBADO', NULL, 50, TRUE, 'ciudadano01@example.com'),
    (2, 'PARTIDO', '3808273800108', 'Frente Progreso Nacional', 'APROBADO', NULL, 50, TRUE, 'ciudadano10@example.com'),
    (3, 'PARTIDO', '4039101180114', 'Unidad por Guatemala', 'APROBADO', NULL, 50, TRUE, 'ciudadano19@example.com'),
    (5, 'PARTIDO', '2769550590908', 'Nueva Ruta', 'OBSERVADO', 'La documentación legal no incluye la firma del representante.', 50, TRUE, 'ciudadano37@example.com'),
    (6, 'PARTIDO', '2192482140917', 'Alianza Popular', 'RECHAZADO', 'La documentación no corresponde a la organización solicitante.', 50, TRUE, 'ciudadano46@example.com'),
    (77, 'CANDIDATURA', '2884964280101', 'Lucía Victoria Ramos Alvarado', 'OBSERVADO', 'La fotografía no permite identificar a la persona.', 35, FALSE, 'ciudadano01@example.com')
) AS r (id, tramite, representante, nombre, estado, motivo, hace, enviada, correo);
