-- =====================================================================================
-- PINBAL 2.0.2 - Actualització de dades (DML)
--
-- S'ha d'executar després de 01_update_ddl_2.0.2.sql i ABANS de desplegar la versió 2.0.2.
-- Rollback: 03_rollback_2.0.2.sql
-- =====================================================================================

-- #344 Afegir límits de peticions de consultes per recobriment
-- Propietats de tipus FILE: no es poden editar des de l'aplicació. El valor efectiu és el del
-- fitxer de propietats (pinbal.properties); si no hi és, s'aplica el valor per defecte del codi.
INSERT INTO pbl_config_group (code, parent_code, position, description_key)
	VALUES ('GENERAL_LIMIT_CONSULTA_RECOBRIMENT', 'GENERAL', 6, 'propietat.grup.limit');

INSERT INTO pbl_config (key, value, description_key, group_code, position, source_property, type_code)
	VALUES ('es.caib.pinbal.horari.laboral', '* * 7-15 * * MON-FRI', 'propietat.horari.laboral', 'GENERAL_LIMIT_CONSULTA_RECOBRIMENT', 1, 'FILE', 'CRON');
INSERT INTO pbl_config (key, value, description_key, group_code, position, source_property, type_code)
	VALUES ('es.caib.pinbal.limit.minut.laboral', '4', 'propietat.limit.minut.laboral', 'GENERAL_LIMIT_CONSULTA_RECOBRIMENT', 2, 'FILE', 'INT');
INSERT INTO pbl_config (key, value, description_key, group_code, position, source_property, type_code)
	VALUES ('es.caib.pinbal.limit.minut.no.laboral', '8', 'propietat.limit.minut.no.laboral', 'GENERAL_LIMIT_CONSULTA_RECOBRIMENT', 3, 'FILE', 'INT');
INSERT INTO pbl_config (key, value, description_key, group_code, position, source_property, type_code)
	VALUES ('es.caib.pinbal.limit.dia.laboral', '8000', 'propietat.limit.dia.laboral', 'GENERAL_LIMIT_CONSULTA_RECOBRIMENT', 4, 'FILE', 'INT');
INSERT INTO pbl_config (key, value, description_key, group_code, position, source_property, type_code)
	VALUES ('es.caib.pinbal.limit.dia.no.laboral', '10000', 'propietat.limit.dia.no.laboral', 'GENERAL_LIMIT_CONSULTA_RECOBRIMENT', 5, 'FILE', 'INT');

-- #367 Optimitzar el fitxer de log: activar/desactivar logs de plugins i serveis des de l'aplicació
INSERT INTO pbl_config_group (parent_code, code, description_key, position)
	VALUES ('LOGS', 'LOGS_PLUGIN', 'propietat.grup.logs.plugin', 6);

INSERT INTO pbl_config (key, value, description_key, group_code, position, source_property, type_code)
	VALUES ('es.caib.pinbal.log.plugin.ARXIU', 'false', 'propietat.log.plugin.ARXIU', 'LOGS_PLUGIN', 0, 'DATABASE', 'BOOL');
INSERT INTO pbl_config (key, value, description_key, group_code, position, source_property, type_code)
	VALUES ('es.caib.pinbal.log.plugin.FIRMASERV', 'false', 'propietat.log.plugin.FIRMASERV', 'LOGS_PLUGIN', 1, 'DATABASE', 'BOOL');
INSERT INTO pbl_config (key, value, description_key, group_code, position, source_property, type_code)
	VALUES ('es.caib.pinbal.log.plugin.USUARIS', 'false', 'propietat.log.plugin.USUARIS', 'LOGS_PLUGIN', 2, 'DATABASE', 'BOOL');
INSERT INTO pbl_config (key, value, description_key, group_code, position, source_property, type_code)
	VALUES ('es.caib.pinbal.log.plugin.DADES_COMUNS', 'false', 'propietat.log.plugin.DADES_COMUNS', 'LOGS_PLUGIN', 3, 'DATABASE', 'BOOL');
INSERT INTO pbl_config (key, value, description_key, group_code, position, source_property, type_code)
	VALUES ('es.caib.pinbal.log.plugin.ORGANS', 'false', 'propietat.log.plugin.ORGANS', 'LOGS_PLUGIN', 4, 'DATABASE', 'BOOL');

INSERT INTO pbl_config_group (parent_code, code, description_key, position)
	VALUES ('LOGS', 'LOGS_SERVEI', 'propietat.grup.logs.servei', 7);

-- Una propietat per servei SCSP existent (els serveis nous la creen en donar-los d'alta)
INSERT INTO pbl_config (key, value, description_key, group_code, position, source_property, type_code)
	SELECT 'es.caib.pinbal.log.servei.' || codcertificado, 'false', 'propietat.log.servei', 'LOGS_SERVEI', 0, 'DATABASE', 'BOOL'
	  FROM core_servicio
	 WHERE NOT EXISTS (SELECT 1 FROM pbl_config c WHERE c.key = 'es.caib.pinbal.log.servei.' || core_servicio.codcertificado);


-- Límit de dies per tornar a consultar les peticions asíncrones que fallen en el sondeig. Passat aquest
-- temps des de la petició, si el sondeig torna a fallar, la petició passa a error (0502). Es pot
-- modificar des de la pantalla de paràmetres SCSP. Si no existeix, s'apliquen 3 dies.
INSERT INTO core_parametro_configuracion (nombre, valor, descripcion)
	SELECT 'task.polling.dies.maxim', '3', 'Dias desde la peticion a partir de los cuales una peticion asincrona cuyo sondeo falla pasa a error (0502) y no se vuelve a consultar'
	  FROM dual
	 WHERE NOT EXISTS (SELECT 1 FROM core_parametro_configuracion WHERE nombre = 'task.polling.dies.maxim');

COMMIT;
