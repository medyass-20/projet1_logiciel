package ma.uca.code212;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Calcule les intervalles libres dans une fenêtre [début, fin[. */
public final class Planning {
    private Planning() {}

    public record Creneau(LocalDateTime debut, LocalDateTime fin) {
        public Creneau {
            if (!debut.isBefore(fin)) {
                throw new IllegalArgumentException("Intervalle vide ou inversé");
            }
        }

        public Duration duree() {
            return Duration.between(debut, fin);
        }
    }

    public static List<Creneau> disponibilites(ServiceReservations service, String code,
                                              Creneau fenetre, Duration minimum) {
        Objects.requireNonNull(fenetre, "Fenêtre obligatoire");
        if (minimum.isNegative() || minimum.isZero()) {
            throw new IllegalArgumentException("Durée minimale strictement positive");
        }
        if (code == null || !service.catalogue().containsKey(code)) {
            throw new IllegalArgumentException("Matériel inconnu");
        }
        var occupations = new ArrayList<>(service.listerParMateriel(code));
        occupations.sort(java.util.Comparator.comparing(Reservation::debut));
        List<Creneau> libres = new ArrayList<>();
        var curseur = fenetre.debut();
        for (Reservation r : occupations) {
            if (!r.fin().isAfter(curseur)) {
                continue;
            }
            if (!r.debut().isBefore(fenetre.fin())) {
                break;
            }
            ajouterSiPossible(libres, curseur, r.debut(), minimum);
            curseur = r.fin();
        }
        ajouterSiPossible(libres, curseur, fenetre.fin(), minimum);
        return List.copyOf(libres);
    }

    private static void ajouterSiPossible(List<Creneau> libres, LocalDateTime debut,
                                          LocalDateTime fin, Duration minimum) {
        if (debut.isBefore(fin)) {
            var intervalle = new Creneau(debut, fin);
            if (intervalle.duree().compareTo(minimum) >= 0) {
                libres.add(intervalle);
            }
        }
    }
}
