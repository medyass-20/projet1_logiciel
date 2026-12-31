package ma.uca.code212;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import ma.uca.code212.Planning.Creneau;

import static org.junit.jupiter.api.Assertions.*;

class PlanningTest {
    private final ServiceReservations service = new ServiceReservations();
    private final LocalDateTime jour = LocalDateTime.of(2026, 12, 15, 0, 0);
    private final Creneau plage = intervalle(9, 17);
    private static final Duration HEURE = Duration.ofHours(1);

    private Creneau intervalle(int a, int b) {
        return new Creneau(jour.plusHours(a), jour.plusHours(b));
    }

    private void occuper(int a, int b) {
        service.reserver("CAM-01", "A", jour.plusHours(a), jour.plusHours(b));
    }

    private List<Creneau> libres(Duration minimum) {
        return Planning.disponibilites(service, "CAM-01", plage, minimum);
    }

    @Test
    void ignoreLesAutresMateriels() {
        service.reserver("VR-01", "B", plage.debut(), plage.fin());
        assertEquals(List.of(plage), libres(HEURE));
    }

    @Test
    void trieLesReservationsEtAccepteLaDureeExacte() {
        occuper(13, 15);
        occuper(10, 11);
        assertEquals(List.of(intervalle(9, 10), intervalle(11, 13), intervalle(15, 17)),
                     libres(HEURE));
        assertEquals(List.of(intervalle(11, 13), intervalle(15, 17)), libres(HEURE.multipliedBy(2)));
    }

    @Test
    void ignoreLesReservationsExterieuresEtAdjacentes() {
        occuper(7, 9);
        occuper(17, 18);
        assertEquals(List.of(plage), libres(HEURE));
    }

    @Test
    void respecteLesBornesDeLaFenetre() {
        occuper(8, 10);
        occuper(16, 19);
        assertEquals(List.of(intervalle(10, 16)), libres(HEURE));
    }

    @Test
    void neProposeRienSiToutEstOccupe() {
        occuper(8, 18);
        assertTrue(libres(HEURE).isEmpty());
    }

    @Test
    void rejetteLesDureesEtLesFenetresInvalides() {
        assertThrows(IllegalArgumentException.class, () -> libres(Duration.ZERO));
        assertThrows(IllegalArgumentException.class, () -> libres(HEURE.negated()));
        assertThrows(IllegalArgumentException.class, () -> intervalle(10, 9));
        assertThrows(NullPointerException.class, () ->
            Planning.disponibilites(service, "CAM-01", null, HEURE));
    }

    @Test
    void rejetteLesMaterielsInvalides() {
        assertThrows(IllegalArgumentException.class, () ->
            Planning.disponibilites(service, "ABSENT", plage, HEURE));
        assertThrows(IllegalArgumentException.class, () ->
            Planning.disponibilites(service, null, plage, HEURE));
    }
}
