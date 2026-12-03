#!/usr/bin/env bash
# Carga las 2 bases de datos en un MySQL ya instalado (Linux / macOS).
set -e
cd "$(dirname "$0")"
read -r -s -p "Contraseña de root de MySQL (Enter = colegio123): " PASS; echo
PASS=${PASS:-colegio123}
mysql -u root -p"$PASS" --default-character-set=utf8mb4 < database/01_academico.sql
mysql -u root -p"$PASS" --default-character-set=utf8mb4 < database/02_recintos.sql
echo "LISTO: se crearon colegio_academico y colegio_recintos."
