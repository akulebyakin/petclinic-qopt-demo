-- The project of Query Optimizer that PetClinic reports to; only the digest of the access key is stored.
\getenv key PROJECT_KEY
INSERT INTO project (name, token_sha256, token_hint)
VALUES ('petclinic', sha256(convert_to(:'key', 'UTF8')), right(:'key', 4))
ON CONFLICT DO NOTHING;
