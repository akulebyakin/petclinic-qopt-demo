-- One note for every hundredth visit, about 3,600
INSERT INTO visit_notes (id, visit_id, note)
SELECT nextval('visit_note_seq'), v.id, 'Note ' || v.id
FROM visits v
WHERE v.id % 100 = 0
ORDER BY v.id;

ANALYZE visit_notes;
