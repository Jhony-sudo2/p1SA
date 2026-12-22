-- Privacidad del voto (seccion 8 del enunciado): la papeleta emitida usa un identificador aleatorio.
-- Con BIGSERIAL el orden de ballot.id / ballot_selection.id coincidia con el de voter_participation.id
-- (las papeletas se aceptan en serie), por lo que ordenar ambas tablas permitia reconstruir
-- la relacion ciudadano-selecciones. Se reemplaza el valor por defecto por 63 bits aleatorios.

CREATE OR REPLACE FUNCTION votaciones.random_bigint_id() RETURNS BIGINT
    LANGUAGE sql VOLATILE AS
$$
SELECT (('x' || replace(gen_random_uuid()::text, '-', ''))::bit(63))::bigint
$$;

ALTER TABLE votaciones.ballot
    ALTER COLUMN id SET DEFAULT votaciones.random_bigint_id();

ALTER TABLE votaciones.ballot_selection
    ALTER COLUMN id SET DEFAULT votaciones.random_bigint_id();

-- La marca de tiempo exacta tambien ordena las papeletas; se conserva solo la fecha.
ALTER TABLE votaciones.ballot
    ALTER COLUMN created_at SET DEFAULT date_trunc('day', CURRENT_TIMESTAMP);
