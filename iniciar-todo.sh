#!/usr/bin/env bash
# Compila y arranca los 4 servicios (Linux / macOS). Requiere MySQL ya iniciado (docker compose up -d).
set -e
cd "$(dirname "$0")"
mvn -q clean package -DskipTests
mkdir -p logs
for s in academico-service recintos-service asistente-service portal-web; do
  nohup java -jar $s/target/$s-1.0.0.jar > logs/$s.log 2>&1 &
  echo "Iniciado $s (log: logs/$s.log)"
done
echo "Listo en ~20 segundos -> http://localhost:8080"
