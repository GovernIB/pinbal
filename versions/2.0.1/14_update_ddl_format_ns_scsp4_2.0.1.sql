-- =====================================================================================
-- PINBAL 2.0.1 - Configuració per servei del format de namespaces de les peticions SCSP
-- =====================================================================================

ALTER TABLE PBL_SERVEI_CONFIG ADD FORMAT_NS_SCSP4 NUMBER(1,0) DEFAULT 0 NOT NULL;
