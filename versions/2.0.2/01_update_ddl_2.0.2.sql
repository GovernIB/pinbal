-- =====================================================================================
-- PINBAL 2.0.2 - Actualització d'esquema (DDL)
--
-- Prerequisit: base de dades a la versió 2.0.1, inclosos els scripts
--   versions/2.0.1/12_update_ddl_justificant_client_2.0.1.sql  (PBL_USUARI.APP_GUARDA_JUST_ARX)
--   versions/2.0.1/14_update_ddl_format_ns_scsp4_2.0.1.sql      (PBL_SERVEI_CONFIG.FORMAT_NS_SCSP4)
--
-- S'ha d'executar AMB L'USUARI PROPIETARI DE L'ESQUEMA i ABANS de desplegar la versió 2.0.2.
-- Després d'aquest script s'ha d'executar 02_update_dml_2.0.2.sql.
-- Rollback: 03_rollback_2.0.2.sql
-- =====================================================================================

-- #292 Permetre especificar una adreça de correu electrònic alternativa
ALTER TABLE pbl_usuari ADD email_alternatiu VARCHAR2(200 CHAR);

-- #344 Afegir límits de peticions de consultes per recobriment
CREATE TABLE pbl_limit_consulta_recobriment (
	id            NUMBER(19)          NOT NULL,
	usuari_codi   VARCHAR2(64 CHAR)   NOT NULL,
	descripcio    VARCHAR2(255 CHAR)  NOT NULL,
	lim_min_lab   NUMBER,
	lim_min_nolab NUMBER,
	lim_dia_lab   NUMBER,
	lim_dia_nolab NUMBER,
	CONSTRAINT pbl_limit_recobriment_pk PRIMARY KEY (id),
	CONSTRAINT pbl_limit_recobriment_usu_uk UNIQUE (usuari_codi)
);

GRANT SELECT, UPDATE, INSERT, DELETE ON pbl_limit_consulta_recobriment TO www_pinbal;

-- #368 Registrar les aplicacions client que es connecten a pinbal per recobriment
CREATE TABLE pbl_aplicacio_client (
	id                NUMBER(19)          NOT NULL,
	usuari_codi       VARCHAR2(64 CHAR)   NOT NULL,
	api               VARCHAR2(16 CHAR)   NOT NULL,
	client            VARCHAR2(255 CHAR)  NOT NULL,
	darrera_ip        VARCHAR2(64 CHAR),
	data_primera      TIMESTAMP           NOT NULL,
	data_darrera      TIMESTAMP           NOT NULL,
	data_darrer_error TIMESTAMP,
	num_peticions     NUMBER(19)          NOT NULL,
	num_errors        NUMBER(19)          NOT NULL,
	CONSTRAINT pbl_aplicacio_client_pk PRIMARY KEY (id),
	CONSTRAINT pbl_aplicacio_client_uk UNIQUE (usuari_codi, api, client)
);

GRANT SELECT, UPDATE, INSERT, DELETE ON pbl_aplicacio_client TO www_pinbal;
