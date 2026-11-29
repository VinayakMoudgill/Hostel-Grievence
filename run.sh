#!/usr/bin/env bash
# Starts the Hostel Grievance Portal at http://localhost:8080
cd "/home/vinayak-moudgil/Documents/Projects/Java Project/Java Project/hostel-grievance" || exit 1
chmod +x mvnw

info() {
  echo ""
  echo "=================================================================="
  echo "  Hostel Grievance Portal is running"
  echo "  Link: http://localhost:8080"
  echo ""
  echo "  Role       Email                     Password"
  echo "  Warden     warden@hostel.com         warden123"
  echo "  Staff      electrician@hostel.com    staff123"
  echo "  Staff      plumber@hostel.com        staff123"
  echo "  Staff      network@hostel.com        staff123"
  echo "  Student    student@hostel.com        student123   (Vinayak Moudgil)"
  echo "  Student    shrey@hostel.com          student123   (Shrey Kumra)"
  echo ""
  echo "  Database:  http://localhost:8080/h2-console"
  echo "             JDBC URL jdbc:h2:file:./data/hosteldb  user sa  (no password)"
  echo ""
  echo "  Press Ctrl+C to stop"
  echo "=================================================================="
  echo ""
}

if curl -s -o /dev/null http://localhost:8080; then
  echo "Port 8080 is already in use. Stop the other app first:  fuser -k 8080/tcp" >&2
  exit 1
fi

./mvnw spring-boot:run &
APP_PID=$!
trap 'kill $APP_PID 2>/dev/null; wait $APP_PID 2>/dev/null; exit 0' INT TERM

# wait until the app answers, then show the link and logins
until curl -s -o /dev/null http://localhost:8080/login; do
  if ! kill -0 $APP_PID 2>/dev/null; then
    echo "The app failed to start. See the messages above." >&2
    exit 1
  fi
  sleep 1
done
info

wait $APP_PID
