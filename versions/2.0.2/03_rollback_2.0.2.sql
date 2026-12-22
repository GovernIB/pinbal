-- =====================================================================================
-- PINBAL 2.0.2 - Rollback a la versió 2.0.1
--
-- Desfà 01_update_ddl_2.0.2.sql i 02_update_dml_2.0.2.sql. S'ha d'executar AMB L'USUARI
-- PROPIETARI DE L'ESQUEMA i DESPRÉS d'haver tornat a desplegar la versió 2.0.1.
-- ATENCIÓ: es perden els correus alternatius dels usuaris, els límits per aplicació configurats
-- i el registre d'aplicacions client.
-- =====================================================================================

-- #344 i #367: propietats i grups de configuració
DELETE FROM pbl_config WHERE group_code IN ('GENERAL_LIMIT_CONSULTA_RECOBRIMENT', 'LOGS_PLUGIN', 'LOGS_SERVEI');
DELETE FROM pbl_config_group WHERE code IN ('GENERAL_LIMIT_CONSULTA_RECOBRIMENT', 'LOGS_PLUGIN', 'LOGS_SERVEI');
-- Límit de dies del sondeig de peticions asíncrones
DELETE FROM core_parametro_configuracion WHERE nombre = 'task.polling.dies.maxim';
COMMIT;

-- #368 Registre d'aplicacions client
DROP TABLE pbl_aplicacio_client;

-- #344 Taula de límits per aplicació
DROP TABLE pbl_limit_consulta_recobriment;

-- #292 Correu alternatiu
ALTER TABLE pbl_usuari DROP COLUMN email_alternatiu;
