INSERT INTO pbl_config_GROUP (parent_code, code, description_key, position) VALUES ('LOGS', 'LOGS_PLUGIN', 'propietat.grup.logs.plugin', 6);

INSERT INTO pbl_config (key, value, description_key, group_code, position, source_property, type_code) VALUES ('es.caib.pinbal.log.plugin.ARXIU', 'false', 'propietat.log.plugin.ARXIU', 'LOGS_PLUGIN', 0, 'DATABASE', 'BOOL');
INSERT INTO pbl_config (key, value, description_key, group_code, position, source_property, type_code) VALUES ('es.caib.pinbal.log.plugin.FIRMASERV', 'false', 'propietat.log.plugin.FIRMASERV', 'LOGS_PLUGIN', 1, 'DATABASE', 'BOOL');
INSERT INTO pbl_config (key, value, description_key, group_code, position, source_property, type_code) VALUES ('es.caib.pinbal.log.plugin.USUARIS', 'false', 'propietat.log.plugin.USUARIS', 'LOGS_PLUGIN', 2, 'DATABASE', 'BOOL');
INSERT INTO pbl_config (key, value, description_key, group_code, position, source_property, type_code) VALUES ('es.caib.pinbal.log.plugin.DADES_COMUNS', 'false', 'propietat.log.plugin.DADES_COMUNS', 'LOGS_PLUGIN', 3, 'DATABASE', 'BOOL');

INSERT INTO pbl_config_GROUP (parent_code, code, description_key, position) VALUES ('LOGS', 'LOGS_SERVEI', 'propietat.grup.logs.servei', 7);

INSERT INTO pbl_config (key, value, description_key, group_code, position, source_property, type_code)
SELECT concat('es.caib.pinbal.log.servei.', CODCERTIFICADO), 'false', 'propietat.log.servei', 'LOGS_SERVEI',0,'DATABASE', 'BOOL'
FROM CORE_SERVICIO;

-- DELETE FROM pbl_config where group_code = 'LOGS_SERVEI';
