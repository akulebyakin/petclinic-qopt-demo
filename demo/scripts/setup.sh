#!/bin/sh
# Runs once per "docker compose up", in the container "setup". Safe to run again.
set -eu

say() { echo ">> $*"; }
qopt_sql() { PGPASSWORD=demo-api psql -h qopt-db -U qopt_api -d qopt -v ON_ERROR_STOP=1 -qtA "$@"; }
petclinic_sql() { PGPASSWORD=petclinic psql -h petclinic-db -U petclinic -d petclinic -v ON_ERROR_STOP=1 -qtA "$@"; }
token() {
  wget -q -O - --post-data 'grant_type=client_credentials&client_id=qopt-scripts&client_secret=demo-scripts-client' \
    http://keycloak:8080/realms/qopt/protocol/openid-connect/token | sed 's/.*"access_token":"\([^"]*\)".*/\1/'
}
api_post() { # api_post <path> <json>
  wget -q -O - --header "Authorization: Bearer $(token)" --header 'Content-Type: application/json' \
    --post-data "$2" "http://qopt-api:8080/api/v1$1"
}

# ---------------------------------------------------------------------------------------------- 1. account
qopt_sql <<'SQL'
UPDATE user_account SET full_name = 'Test User' WHERE lower(email) = 'tester@example.org' AND full_name <> 'Test User';
INSERT INTO user_role (user_id, role_code)
SELECT u.id, r.code FROM user_account u CROSS JOIN role r
 WHERE lower(u.email) = 'tester@example.org' AND r.code IN ('DEVELOPER', 'TECH_LEAD', 'DBA', 'ADMINISTRATOR')
ON CONFLICT DO NOTHING;
SQL
project=$(qopt_sql -c "SELECT id FROM project WHERE name = 'petclinic'")
qopt_sql -c "UPDATE project SET application_url = 'http://localhost:$PETCLINIC_PORT' WHERE id = $project"

# ------------------------------------------------------------------------------ 2. copy of the PetClinic database
if [ ! -f /snapshots/petclinic.dump ]; then
  say "Copying the PetClinic database"
  PGPASSWORD=petclinic pg_dump -h petclinic-db -U petclinic -Fc -Z 1 -f /snapshots/petclinic.tmp petclinic
  chmod 644 /snapshots/petclinic.tmp
  mv /snapshots/petclinic.tmp /snapshots/petclinic.dump
fi
if [ "$(qopt_sql -c "SELECT count(*) FROM database_snapshot WHERE project_id = $project")" = 0 ]; then
  api_post "/projects/$project/snapshots" '{"fileName":"petclinic.dump"}' > /dev/null
fi

# ---------------------------------------------------------------------------------------- 3. use PetClinic a little
say "Opening PetClinic pages"
open() { wget -q -O /dev/null "http://petclinic:8080$1" || say "PetClinic did not answer $1"; }
send() { wget -q -O /dev/null --post-data "$2" "http://petclinic:8080$1" || say "PetClinic did not answer $1"; }
names=$(petclinic_sql -c "SELECT left(last_name, 5) FROM owners WHERE id IN (5000, 12000, 20000, 28000, 36000) ORDER BY id")
phones=$(petclinic_sql -c "SELECT telephone FROM owners WHERE id IN (1234, 15678, 39000) ORDER BY id")
for round in 1 2 3; do
  open "/"
  open "/owners?lastName="
  for p in 2 3 10; do open "/owners?page=$p&lastName="; done
  for n in $names; do open "/owners?lastName=$n"; done
  for o in 1 6 500 10000 25000 39999; do open "/owners/$o"; done
  open "/vets.html?page=$round"
  open "/reports"
  for p in 1 8 300; do open "/reports/pets-per-owner?page=$p"; done
  for t in $phones; do open "/reports/owners-by-phone?telephone=$t"; done
  for n in Davis Franklin Coleman; do open "/reports/owners-by-name?lastName=$n"; done
  open "/reports/pet-types"
  for p in 1 10 2000; do open "/reports/visits?page=$p"; done
  for d in 2025-06-01 2025-06-10 2025-06-15; do open "/reports/visits-after?from=$d"; done
  for v in 3 30000 300000; do open "/reports/invoices?visitId=$v"; done
  for p in 1 2000; do open "/insurance?petId=$p"; done
  send "/reports/visits/import" "petId=$((100 + round))&count=20"
  send "/reports/notes/import" "visitId=$((100 + round))&count=20"
done
sleep 40 # the job that sends reminders runs every 20 seconds, the collector sends every 5

# ----------------------------------------------------------------------------------------------- 4. first analysis
say "Looking for problems"
since=$(qopt_sql -c "SELECT now()")
api_post "/projects/$project/analyses" '{}' > /dev/null
n=0
until [ "$(qopt_sql -c "SELECT count(*) FROM analysis_run WHERE project_id = $project AND started_at >= '$since'")" != 0 ]; do
  n=$((n + 1)); [ "$n" -lt 150 ] || { say "The analysis did not finish: docker compose logs qopt-worker"; exit 1; }
  sleep 2
done

# ------------------------------------------------------------- 5. two finished tests, so that results can be looked at
snapshot=$(qopt_sql -c "SELECT max(id) FROM database_snapshot WHERE project_id = $project")
test_fix() { # test_fix <table> <column> <endpoint>
  id=$(qopt_sql -c "SELECT r.id FROM recommendation r JOIN index_recommendation i ON i.recommendation_id = r.id
    WHERE r.project_id = $project AND i.table_name = '$1' AND i.index_ddl LIKE '%(\"$2\")%' ORDER BY r.id LIMIT 1")
  [ -n "$id" ] || return 0
  [ "$(qopt_sql -c "SELECT count(*) FROM verification_run WHERE recommendation_id = $id")" = 0 ] || return 0
  run=$(api_post "/suggestions/$id/verifications" \
    "{\"snapshotId\":$snapshot,\"workloadId\":\"$3|24h\",\"repetitions\":20}" | sed 's/[^{]*{ *"id" *: *\([0-9]*\).*/\1/')
  n=0
  until [ "$(qopt_sql -c "SELECT count(*) FROM verification_run WHERE id = $run AND finished_at IS NOT NULL")" = 1 ]; do
    n=$((n + 1)); [ "$n" -lt 300 ] || { say "A test is still running, its result will appear with the fix"; return 0; }
    sleep 3
  done
}
say "Testing two suggested fixes, this takes a few minutes"
test_fix owners telephone "GET /reports/owners-by-phone"
test_fix visits visit_date "GET /reports/visits-after"

cat <<TEXT

==========================================================================
 Ready

   PetClinic         http://localhost:$PETCLINIC_PORT
   Query Optimizer   http://localhost:$QOPT_PORT

   Sign in with      tester@example.org
   Password          petclinic-demo
==========================================================================
TEXT
