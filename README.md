# Réservations de matériel | Centre Code 212

Les fichiers à versionner se trouvent à la racine, avec le Jenkinsfile final. Le rapport PDF et les résultats des essais sont livrés à côté du projet. Le service conserve les données en mémoire. Les réservations et annulations passent par la couche Java. Les trois routes HTTP sont en lecture seule.

## Vérifier en local

Prérequis pour une machine Linux ou WSL avec Git, un JDK 17 ou 21, Maven 3.9+, curl et les utilitaires Unix usuels. Le premier build télécharge les dépendances Maven. La compilation cible Java 17.

```sh
mvn -B clean verify
java -jar target/reservations-1.0.0.jar 8080
```

Dans un autre terminal, exécuter les trois commandes puis arrêter le serveur avec Ctrl+C.

```sh
curl -fsS http://127.0.0.1:8080/health
curl -fsS http://127.0.0.1:8080/materiels
curl -fsS http://127.0.0.1:8080/reservations
```

Le résultat attendu comporte « ok », trois matériels puis une réservation de démonstration. Le rapport HTML JaCoCo se trouve dans `target/site/jacoco/index.html`. Les tests HTTP utilisent un port éphémère. Pour essayer le seuil bloquant, exécuter `mvn -B -Dcouverture.lignes=1.00 clean verify`, puis revenir à `mvn -B clean verify`.

## Utiliser le JAR du build approuvé

Le répertoire `livraison/target` contient la copie exacte de l’archive Jenkins du build main nº 2, avec son empreinte. Le script vérifie cette empreinte, démarre le serveur, contrôle la réponse HTTP et arrête le processus. Choisir un port libre attribué au binôme.

```sh
(cd livraison && sh ../ci/valider-jar.sh 18081)
```

## Rejouer chaque étape

Un script fabrique une copie temporaire autonome de la variante demandée. Il affiche son chemin et laisse les sources de travail intactes. Chaque appel repart du projet final livré, sans utiliser l’historique Git. Pour rejouer le build volontairement défaillant du TP 1, utiliser par exemple les commandes suivantes.

```sh
d=$(sh ci/etape.sh tp1-erreur)
(cd "$d" && mvn -B clean verify)
```

| Nom à passer au script | Scénario |
|---|---|
| tp1, tp1-erreur, tp1 | Huit tests de départ, borne inclusive, correction |
| tp2-erreur, tp2-base | Publication JUnit en échec, puis référence JaCoCo |
| tp2-avant, tp2-apres | Filtre sans puis avec ses deux tests |
| tp4-base, tp4-refus, tp4-accord | Référence 1.0.0, ajout de Planning en 1.1.0, puis ajout des sept tests correspondants |

Les variantes contiennent leur propre Jenkinsfile. Pour le TP 3, partir de tp2-apres et remplacer dans Reservation.java la condition `debut.isBefore(autre.fin())` par `!debut.isAfter(autre.fin())` sur la branche de PR. Rétablir la comparaison stricte dans cette même branche. Pour la version finale des TP 5 et 6, garder les sources et le Jenkinsfile à la racine.

## Configurer Jenkins

### Démarrer l'environnement depuis le terminal Ubuntu d'IntelliJ

Depuis la racine `Rendu_TP_Jenkins_Code212` ouverte dans IntelliJ, exécuter dans le terminal Ubuntu :

```sh
export SONAR_DB_PASSWORD='choisir-un-secret-local'
export JENKINS_ADMIN_PASSWORD='choisir-un-mot-de-passe-local'
bash infra/compose.sh config --quiet
bash infra/compose.sh up -d --build
bash infra/compose.sh ps
```

Les interfaces locales sont Jenkins sur `http://localhost:18080` et SonarQube sur `http://localhost:19000`. Les volumes `jenkins`, `postgres`, `sonar`, `extensions` et `logs` sont persistants. Le script vérifie que le moteur utilisé est bien Docker Engine Community de l'Ubuntu WSL, puis délègue à `docker compose`.

1. Installer Pipeline, Git, Pipeline Stage View, JUnit, Coverage, Pipeline Multibranch, GitHub Branch Source, Docker Pipeline, SonarQube Scanner et Pipeline Input Step. Sur l’agent Linux, rendre Git, Java 17+, Maven, curl et sha256sum accessibles par le PATH.
2. TP 1 et 2. Utiliser le job Pipeline `reservations-ci`, « Pipeline script from SCM », Git, branche `*/main`, chemin `Jenkinsfile`. Pour chaque essai, placer le contenu de la variante au niveau racine de la révision à construire.
3. TP 3. Créer le job Multibranch `reservations`. Sur GitHub, sélectionner le dépôt du TP, une identité autorisée à publier les statuts, la découverte des branches hors PR et la découverte des PR d’origine avec leur révision de tête. Configurer le webhook vers `https://<jenkins>/github-webhook/` si le serveur est joignable. À défaut, utiliser « Scan Multibranch Pipeline Now » après chaque mise à jour. Le dépôt de test local employait Gitea Branch Source et une indexation manuelle.
4. TP 4. Configurer une installation `SonarQube-TP` avec le jeton conservé dans Jenkins. Le job d’exercice `reservations-qualite` utilise le projet `reservations-code212`, une référence « version précédente » et une condition de couverture du nouveau code de 80 %. Déclarer dans SonarQube le webhook `https://<jenkins>/sonarqube-webhook/` avec le slash final. Exécuter dans l’ordre les trois variantes du TP 4 sur des révisions distinctes du même dépôt. Adapter le nom de l’installation, la clé du projet et la version du scanner si le laboratoire fournit d’autres valeurs.
5. TP 5. Définir sur l’agent `IMAGE_MAVEN_17` et `IMAGE_MAVEN_21` avec les deux références versionnées autorisées par le laboratoire. Les images ont priorité. Pour exécuter sans Docker, laisser ces variables vides et renseigner `JDK17_HOME` et `JDK21_HOME` avec les deux répertoires des JDK. Maven doit alors être dans le PATH. Cocher SEQUENTIEL pour la mesure de référence. Les deux branches comparent la révision à celle du checkout initial et interrompent le build en cas d’écart.
6. TP 6. Sur le job Multibranch final, définir `SONAR_INSTALLATION` avec le nom du serveur pour activer l’analyse et la barrière sur main. Si cette variable est absente, les deux étapes sont ignorées. Le TP 4 possède un pipeline dédié avec barrière obligatoire. Définir PORT_TP, puis approuver ou refuser dans les cinq minutes sur main. Une PR ne reçoit ni approbation ni lancement. Aucune cible distante n’est utilisée.

## Vérifier les preuves

Ouvrir `preuves/index.csv` pour associer chaque nom de job à un numéro, un SHA complet, un résultat et une console. Les URL locales dans les journaux désignent une instance de test temporaire. Les fichiers *-wfapi.json proviennent de l’API Pipeline utilisée pour afficher les étapes. Les répertoires jdk17 et jdk21 contiennent les XML du passage séquentiel. Les propriétés système de Surefire ont été retirées et les chemins de travail ont été abrégés. Les SHA enregistrés correspondent aux révisions du dépôt de test. Un import dans un autre dépôt créera de nouveaux SHA.

Le rapport de couverture consultable hors ligne est dans `preuves/jacoco/index.html`. L'indicateur SonarQube `caycStatus` décrit la conformité de la configuration de la barrière au modèle complet Clean as You Code. La barrière pédagogique isole la couverture. Le verdict de l'analyse se lit dans `projectStatus.status`. Le passage de bout en bout avec SonarQube activé est le build main nº 4.

Les dossiers `preuves` et `livraison`, ainsi que le PDF, sont des pièces du compte rendu. Pour l'import dans un nouveau dépôt de travail, les fichiers nécessaires sont `pom.xml`, `Jenkinsfile`, `src`, `ci`, `.gitignore` et `README.md`.
