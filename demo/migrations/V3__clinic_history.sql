-- A clinic that has been open for years: 200 vets, 40,000 owners, about 120,000 pets and 360,000 visits.
-- Always the same data (fixed seed). "0 * id" makes random() run once per row instead of once per statement.
SELECT setseed(0.42);

CREATE FUNCTION pick(words TEXT[], r DOUBLE PRECISION) RETURNS TEXT LANGUAGE sql IMMUTABLE AS
  'SELECT words[1 + floor(r * array_length(words, 1))::int]';

CREATE FUNCTION first_name(r DOUBLE PRECISION) RETURNS TEXT LANGUAGE sql IMMUTABLE AS $$
  SELECT pick(ARRAY['Anna','Boris','Clara','Daniel','Elena','Felix','Grace','Henry','Irina','Jacob','Karen','Leo',
    'Maria','Nikita','Olga','Peter','Quentin','Rosa','Simon','Tanya','Ursula','Victor','Wendy','Yuri','Zoe'], r)
$$;

CREATE FUNCTION last_name(a DOUBLE PRECISION, b DOUBLE PRECISION, c DOUBLE PRECISION) RETURNS TEXT
  LANGUAGE sql IMMUTABLE AS $$
  SELECT pick(ARRAY['Ab','Al','Bar','Bel','Bor','Cal','Car','Dal','Der','Dor','El','Fal','Fer','Gal','Gor','Hal','Har',
      'Is','Jan','Kal','Kor','Lan','Lor','Mal','Mar','Mor','Nal','Nor','Ol','Pal','Per','Ral','Ros','Sal','Sor','Tal',
      'Tor','Val','Vor','Zar'], a)
    || pick(ARRAY['a','be','da','de','di','do','ga','go','ka','ke','ko','la','le','li','lo','ma','me','mi','na','ne',
      'ni','no','ra','re','ri','ro','sa','se','ta','te','ti','to','va','ve','vi','za'], b)
    || pick(ARRAY['burg','dale','ev','ford','ker','land','ler','man','ner','nov','rick','sen','ski','son','ston','ton',
      'vich','ville','well','wood'], c)
$$;

INSERT INTO vets (first_name, last_name)
SELECT first_name(random()), last_name(random(), random(), random())
FROM generate_series(1, 200);

INSERT INTO vet_specialties (vet_id, specialty_id)
SELECT v.id, s.id
FROM vets v CROSS JOIN specialties s
WHERE v.id > 6 AND random() < 0.6
ORDER BY v.id, s.id;

INSERT INTO owners (first_name, last_name, address, city, telephone)
SELECT first_name(random()),
       last_name(random(), random(), random()),
       (1 + g % 990) || ' ' || pick(ARRAY['Oak','Maple','Cedar','Lake','Hill','Park','River','Garden'], random())
         || ' St.',
       pick(ARRAY['Madison','Sun Prairie','McFarland','Windsor','Monona','Waunakee','Verona','Fitchburg','Middleton',
         'Stoughton'], random()),
       '7' || lpad(g::text, 9, '0')
FROM generate_series(1, 40000) AS g
ORDER BY g;

INSERT INTO pets (name, birth_date, type_id, owner_id)
SELECT pick(ARRAY['Bella','Charlie','Daisy','Ginger','Luna','Milo','Oscar','Pepper','Rocky','Simba','Toby','Zorro'],
         random()) || ' ' || p,
       DATE '2015-01-01' + floor(random() * 3650)::int,
       1 + floor(random() * 6)::int,
       o.id
FROM owners o
CROSS JOIN LATERAL generate_series(1, 2 + floor(random() * 3 + 0 * o.id)::int) AS p
WHERE o.id > 10
ORDER BY o.id, p;

INSERT INTO visits (pet_id, visit_date, description)
SELECT pe.id,
       DATE '2020-01-01' + floor(random() * 2000)::int,
       pick(ARRAY['annual check','rabies shot','dental cleaning','vaccination','surgery follow-up','nail trim'],
         random())
FROM pets pe
CROSS JOIN LATERAL generate_series(1, floor(random() * 7 + 0 * pe.id)::int) AS v
WHERE pe.id > 13
ORDER BY pe.id, v;

DROP FUNCTION last_name(DOUBLE PRECISION, DOUBLE PRECISION, DOUBLE PRECISION);
DROP FUNCTION first_name(DOUBLE PRECISION);
DROP FUNCTION pick(TEXT[], DOUBLE PRECISION);
