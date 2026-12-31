package ma.uca.code212;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BornesTest {
    private final ServiceReservations service = new ServiceReservations();
    private final LocalDateTime debut = LocalDateTime.of(2026, 12, 15, 9, 0);

    @Test
    void rejetteLesChampsNuls() {
        var fin = debut.plusHours(1);
        assertThrows(IllegalArgumentException.class, () -> service.reserver(null, "A", debut, fin));
        assertThrows(IllegalArgumentException.class, () -> service.reserver("CAM-01", null, debut, fin));
        assertThrows(NullPointerException.class, () -> service.reserver("CAM-01", "A", null, fin));
        assertThrows(NullPointerException.class, () -> service.reserver("CAM-01", "A", debut, null));
        assertTrue(service.lister().isEmpty());
    }

    @Test
    void accepteUnCreneauSeTerminantAuDebutDuSuivant() {
        service.reserver("CAM-01", "A", debut, debut.plusHours(1));
        service.reserver("CAM-01", "B", debut.minusHours(1), debut);
        assertEquals(2, service.lister().size());
    }
}
