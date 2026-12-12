#!/bin/sh
set -eu

if [ "$#" -gt 1 ]; then
    printf 'Usage: sh scripts/add-migration.sh [Name]\n' >&2
    exit 2
fi
if [ "$#" -eq 0 ]; then
    printf 'Migration name (for example AddCategoryIndex): '
    if ! IFS= read -r name; then
        printf '\nNo migration name was provided.\n' >&2
        exit 2
    fi
    name=$(printf '%s' "$name" | tr -d '\r')
    set -- "$name"
fi
case "$1" in
    [A-Z]*) ;;
    *) printf 'Use a PascalCase migration name.\n' >&2; exit 2 ;;
esac
case "$1" in
    *[!A-Za-z0-9]*) printf 'Use letters and digits only.\n' >&2; exit 2 ;;
esac

root=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$root"
command -v java >/dev/null 2>&1 || {
    printf 'Java 17 must be available on PATH.\n' >&2
    exit 1
}
if [ -f ./mvnw ]; then
    sh ./mvnw -q clean package
else
    command -v mvn >/dev/null 2>&1 || {
        printf 'Maven must be available on PATH.\n' >&2
        exit 1
    }
    mvn -q clean package
fi

printf 'Building Product Service before generating the migration...\n'
exec java -jar target/app.jar --migrate new "$1"
