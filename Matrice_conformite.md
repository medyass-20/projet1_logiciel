# Matrice de conformité des six TP Jenkins

Cette matrice reprend toutes les validations de l'énoncé ENSA Marrakech et suit les preuves présentes dans `preuves/`.

| Référence | Contrôle | Preuve / état |
|---|---|---|
| Initialisation | Projet Java 17, huit tests JUnit, routes `/health`, `/materiels`, `/reservations` | Sources et preuves présentes dans le projet Downloads |
| TP1 | Pipeline SCM, builds vert/rouge/vert, diagnostic de la borne adjacente | `01-initial.log`, `02-regression.log`, `03-correction.log` |
| TP2 | Publication JUnit en échec, JaCoCo, filtre matériel, seuil | `04-junit.log`, `05-reference.log`, `06-avant.log`, `07-apres.log`, rapports XML |
| TP3 | Multibranch, PR rouge puis verte, mode de déclenchement | `pr-1` à `pr-3` et journaux d'indexation |
| TP4 | SonarQube, Quality Gate refusé puis accepté | `sq-refus.json`, `sq-accord.json`, journaux correspondants |
| TP5 | JDK 17 et 21, exécution parallèle et séquentielle | Répertoires `preuves/jdk17`, `preuves/jdk21`, `main-2.log`, `main-3.log` |
| TP6 | Archive fingerprintée, SHA-256, approbation main, PR ignorée, refus | `preuves/controles-jar.log`, `livraison/target` |
| Livraison | README, rapport PDF, preuves et archive finale | À compléter après validation de la campagne GitHub |

Les journaux existants correspondent à une instance Jenkins temporaire. Les prochains builds du job Jenkins local devront être ajoutés avec leur SHA propre au dépôt GitHub `medyass-20/projet1_logiciel`.
