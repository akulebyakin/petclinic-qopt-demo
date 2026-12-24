CREATE SEQUENCE visit_note_seq INCREMENT BY 1;

CREATE TABLE visit_notes (
  id       BIGINT PRIMARY KEY,
  visit_id INT,
  note     TEXT
);
