#!/usr/bin/env bash
# Deletes a complaint (and its activity history) from the H2 database.
# Usage:  ./delete-complaint.sh            -> lists all complaints
#         ./delete-complaint.sh <id>       -> shows that complaint, asks, then deletes it
set -e
cd "$(dirname "$0")"

H2_JAR=$(ls "$HOME"/.m2/repository/com/h2database/h2/*/h2-*.jar 2>/dev/null | sort -V | tail -1)
if [ -z "$H2_JAR" ]; then
  echo "H2 jar not found. Run ./mvnw spring-boot:run once first." >&2
  exit 1
fi
URL="jdbc:h2:file:./data/hosteldb;AUTO_SERVER=TRUE"
sql() { java -cp "$H2_JAR" org.h2.tools.Shell -url "$URL" -user sa -password "" -sql "$1"; }

LIST="SELECT c.id, u.name AS raised_by, c.title, c.status FROM complaints c JOIN users u ON u.id = c.created_by ORDER BY c.id"

if [ -z "$1" ]; then
  sql "$LIST"
  echo "To delete one:  ./delete-complaint.sh <id>"
  exit 0
fi

ID="$1"
if ! [[ "$ID" =~ ^[0-9]+$ ]]; then
  echo "Complaint id must be a number." >&2
  exit 1
fi

OUT=$(sql "SELECT c.id, u.name AS raised_by, c.title, c.status FROM complaints c JOIN users u ON u.id = c.created_by WHERE c.id = $ID")
if echo "$OUT" | grep -q "(0 rows"; then
  echo "No complaint with id $ID."
  exit 1
fi
echo "$OUT"
read -r -p "Delete this complaint and its history? [y/N] " ans
if [ "$ans" != "y" ] && [ "$ans" != "Y" ]; then
  echo "Cancelled."
  exit 0
fi

sql "DELETE FROM complaint_updates WHERE complaint_id = $ID; DELETE FROM complaints WHERE id = $ID"
echo "Deleted complaint #$ID. Remaining complaints:"
sql "$LIST"
