-- Laboratorul 7: tabela cererilor de prietenie
-- Se ruleaza in pgAdmin pe baza socialnetwork (Query Tool, F5), dupa socialnetwork.sql.
-- Scriptul nu sterge nimic si poate fi rulat de mai multe ori.

CREATE TABLE IF NOT EXISTS friend_requests (
                                               id      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,         -- id generat de baza de date
                                               from_id BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE, -- cine trimite
    to_id   BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE, -- cine primeste
    status  VARCHAR(10) NOT NULL
    CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    date    TIMESTAMP NOT NULL,
    CHECK (from_id <> to_id)                                         -- nu iti trimiti cerere tie
    );

SELECT * FROM friend_requests ORDER BY id;