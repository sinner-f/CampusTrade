#!/usr/bin/env sh
set -eu
echo "Start backend services one by one for local development:"
echo "  cd backend"
echo "  mvn -pl api-gateway spring-boot:run -Dspring-boot.run.profiles=dev"

