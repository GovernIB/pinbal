-- ============================================================================
-- PINBAL 2.0.1 -- Neteja de duplicats de CORE_REQ_CESIONARIOS_SERVICIOS (#352)
--
-- Executar DESPRÉS de desplegar la versió amb la correcció de PinbalDao
-- (saveOrUpdate): amb la versió anterior es tornarien a crear duplicats.
--
-- Abast: files actives (bloqueado = 0 i sense fechabaja vigent) d'organismes
-- que són entitats de PINBAL i de serveis que l'entitat té assignats.
--
-- 1) Esborra les files sobrants de cada organisme+servei (conserva la de
--    menor ID).
-- 2) Assigna a cada fila la clau correcta: la clau per entitat més recent si
--    el servei té USE_CERT_ENTITAT = 1 i l'entitat en té; si no, la clau de
--    firma del servei (CORE_SERVICIO.CLAVEFIRMA).
-- ============================================================================

-- 1) Esborrar duplicats
DELETE FROM core_req_cesionarios_servicios
WHERE id IN (
    SELECT id
    FROM (
        SELECT r.id,
               ROW_NUMBER() OVER (PARTITION BY r.organismo, r.servicio ORDER BY r.id) AS rn
        FROM core_req_cesionarios_servicios r
        JOIN core_organismo_cesionario o ON o.id = r.organismo
        JOIN pbl_entitat e ON e.cif = o.cif
        JOIN core_servicio s ON s.id = r.servicio
        JOIN pbl_entitat_servei es ON es.entitat_id = e.id AND es.servei_id = s.codcertificado
        WHERE r.bloqueado = 0
          AND (r.fechabaja IS NULL OR r.fechabaja > SYSDATE)
    )
    WHERE rn > 1);

-- 2) Assignar la clau correcta
MERGE INTO core_req_cesionarios_servicios t
USING (
    SELECT r.id,
           CASE
               WHEN sc.use_cert_entitat = 1 AND ce.clau_entitat IS NOT NULL THEN ce.clau_entitat
               ELSE s.clavefirma
           END AS clau_correcta
    FROM core_req_cesionarios_servicios r
    JOIN core_organismo_cesionario o ON o.id = r.organismo
    JOIN pbl_entitat e ON e.cif = o.cif
    JOIN core_servicio s ON s.id = r.servicio
    JOIN pbl_entitat_servei es ON es.entitat_id = e.id AND es.servei_id = s.codcertificado
    LEFT JOIN pbl_servei_config sc ON sc.servei_id = s.codcertificado
    LEFT JOIN (
        SELECT k.organismo,
               MAX(k.id) KEEP (DENSE_RANK LAST ORDER BY k.fechaalta) AS clau_entitat
        FROM core_clave_privada k
        WHERE k.per_entitat = 1
        GROUP BY k.organismo
    ) ce ON ce.organismo = o.id
    WHERE r.bloqueado = 0
      AND (r.fechabaja IS NULL OR r.fechabaja > SYSDATE)
) c
ON (t.id = c.id)
WHEN MATCHED THEN UPDATE SET t.claveprivada = c.clau_correcta
    WHERE c.clau_correcta IS NOT NULL
      AND (t.claveprivada IS NULL OR t.claveprivada <> c.clau_correcta);

COMMIT;
