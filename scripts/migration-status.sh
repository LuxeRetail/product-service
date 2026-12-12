#!/bin/sh
set -eu

if [ "$#" -ne 0 ]; then
    printf 'Usage: sh scripts/migration-status.sh\n' >&2
    exit 2
fi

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

exec java -jar target/app.jar --migrate status
