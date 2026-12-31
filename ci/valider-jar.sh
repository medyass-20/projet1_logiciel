#!/bin/sh
set -eu
port=${1:-18081}
case "$port" in ''|*[!0-9]*) echo "Port invalide" >&2; exit 2;; esac
[ "$port" -ge 1024 ] && [ "$port" -le 65535 ] || exit 2
jar=target/reservations-1.0.0.jar
sha256sum -c "$jar.sha256"
tmp=$(mktemp -d)
pid=
nettoyer() {
    if [ -n "$pid" ]; then
        kill "$pid" 2>/dev/null || :
        wait "$pid" 2>/dev/null || :
        echo "Processus $pid arrêté."
    fi
    rm -rf "$tmp"
}
trap nettoyer EXIT
trap 'exit 1' HUP INT TERM
java -jar "$jar" "$port" >"$tmp/serveur" 2>&1 &
pid=$!
echo "Lancement du JAR validé, PID $pid, port $port"
printf 'ok\n' >"$tmp/attendu"
i=0
while [ "$i" -lt 20 ]; do
    i=$((i+1))
    if ! kill -0 "$pid" 2>/dev/null; then
        cat "$tmp/serveur" >&2
        exit 1
    fi
    # Le message est émis après la prise du port par notre propre serveur.
    if grep -Fxq "Code 212 : http://127.0.0.1:$port" "$tmp/serveur"; then
        code=$(curl --noproxy '*' -sS --max-time 2 -o "$tmp/corps" -w '%{http_code}' \
            "http://127.0.0.1:$port/health") || code=000
        if [ "$code" = 200 ] && cmp -s "$tmp/attendu" "$tmp/corps"; then
            echo "GET /health : HTTP $code, corps ok (essai $i)"
            exit 0
        fi
    fi
    sleep 1
done
cat "$tmp/serveur" >&2
echo "Échec du contrôle de santé après $i essais" >&2
exit 1
