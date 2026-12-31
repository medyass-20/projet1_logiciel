#!/bin/sh
# Crée dans un dossier neuf la version pédagogique choisie, sans toucher au projet.
set -eu
cd "$(dirname "$0")/.."
cas=${1:-}
case "$cas" in
    tp1-erreur) variante=tp1 ;;
    tp2-erreur) variante=tp2-base ;;
    tp1|tp2-base|tp2-avant|tp2-apres|tp4-base|tp4-refus|tp4-accord) variante=$cas ;;
    *) echo "Choix : tp1, tp1-erreur, tp2-erreur, tp2-base, tp2-avant, tp2-apres, tp4-base, tp4-refus, tp4-accord" >&2; exit 2 ;;
esac
d=$(mktemp -d)
cp -R src Jenkinsfile pom.xml .gitignore "$d/"
git -C "$d" apply --no-index "$PWD/ci/etapes/$variante.patch"
case "$cas" in
    *-erreur)
        f=$d/src/main/java/ma/uca/code212/Reservation.java
        sed 's/debut.isBefore(autre.fin())/!debut.isAfter(autre.fin())/' "$f" >"$f.tmp"
        mv "$f.tmp" "$f" ;;
esac
printf '%s\n' "$d"
