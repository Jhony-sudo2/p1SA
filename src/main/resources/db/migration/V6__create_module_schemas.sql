-- =====================================================
-- CREACION DE ESQUEMAS POR MODULO
-- =====================================================

CREATE SCHEMA IF NOT EXISTS elections;
CREATE SCHEMA IF NOT EXISTS votaciones;
CREATE SCHEMA IF NOT EXISTS users;
CREATE SCHEMA IF NOT EXISTS territories;
CREATE SCHEMA IF NOT EXISTS notifications;


-- =====================================================
-- MODULO ELECTIONS (7 TABLAS)
-- =====================================================

ALTER TABLE public.elections
    SET SCHEMA elections;

ALTER TABLE public.election_change
    SET SCHEMA elections;

ALTER TABLE public.political_party
    SET SCHEMA elections;

ALTER TABLE public.candidacy
    SET SCHEMA elections;

ALTER TABLE public.review_history
    SET SCHEMA elections;

ALTER TABLE public.polling_station
    SET SCHEMA elections;

ALTER TABLE public.electoral_table
    SET SCHEMA elections;


-- =====================================================
-- MODULO VOTACIONES (6 TABLAS)
-- =====================================================

ALTER TABLE public.electoral_registration
    SET SCHEMA votaciones;

ALTER TABLE public.voter_participation
    SET SCHEMA votaciones;

ALTER TABLE public.ballot
    SET SCHEMA votaciones;

ALTER TABLE public.ballot_selection
    SET SCHEMA votaciones;

ALTER TABLE public.election_result
    SET SCHEMA votaciones;

ALTER TABLE public.election_result_detail
    SET SCHEMA votaciones;


-- =====================================================
-- MODULO USERS (1 TABLA)
-- =====================================================

ALTER TABLE public.users
    SET SCHEMA users;


-- =====================================================
-- MODULO TERRITORIES (2 TABLAS)
-- =====================================================

ALTER TABLE public.department
    SET SCHEMA territories;

ALTER TABLE public.municipality
    SET SCHEMA territories;


-- =====================================================
-- MODULO NOTIFICATIONS (1 TABLA)
-- =====================================================

ALTER TABLE public.notification
    SET SCHEMA notifications;


-- =====================================================
-- VERIFICACION DE TABLAS
-- =====================================================

DO $$
DECLARE
    remaining_tables TEXT;
BEGIN
    SELECT string_agg(tablename, ', ' ORDER BY tablename)
      INTO remaining_tables
      FROM pg_tables
     WHERE schemaname = 'public'
       AND tablename IN (
           'elections',
           'election_change',
           'political_party',
           'candidacy',
           'review_history',
           'polling_station',
           'electoral_table',
           'electoral_registration',
           'voter_participation',
           'ballot',
           'ballot_selection',
           'election_result',
           'election_result_detail',
           'users',
           'department',
           'municipality',
           'notification'
       );

    IF remaining_tables IS NOT NULL THEN
        RAISE EXCEPTION
            'Quedaron tablas del sistema electoral en public: %',
            remaining_tables;
    END IF;
END $$;