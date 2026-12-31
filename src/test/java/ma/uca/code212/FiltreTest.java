package ma.uca.code212;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FiltreTest {
    private final ServiceReservations service = new ServiceReservations();
    private final LocalDateTime debut = LocalDateTime.of(2026, 12, 15, 9, 0);

    @Test
    void filtreExclutLesAutresMateriels() {
        var a = service.reserver("CAM-01", "A", debut, debut.plusHours(1));
        service.reserver("VR-01", "B", debut, debut.plusHours(1));
        var c = service.reserver("CAM-01", "C", debut.plusHours(2), debut.plusHours(3));
        assertEquals(List.of(a, c), service.listerParMateriel("CAM-01"));
    }

    @Test
    void filtreSansCorrespondanceRetourneUneListeVide() {
        service.reserver("VR-01", "B", debut, debut.plusHours(1));
        assertTrue(service.listerParMateriel("3D-01").isEmpty());
    }
}
