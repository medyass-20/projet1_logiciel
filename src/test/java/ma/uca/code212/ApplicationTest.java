package ma.uca.code212;

import com.sun.net.httpserver.HttpServer;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

class ApplicationTest {
    private static HttpServer serveur;
    private static final HttpClient client = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(5)).build();

    @BeforeAll
    static void demarrer() throws Exception {
        serveur = Application.demarrer(0);
    }

    @AfterAll
    static void arreter() {
        if (serveur != null) {
            serveur.stop(0);
        }
    }

    private HttpResponse<String> requete(String methode, String chemin) throws Exception {
        var uri = URI.create("http://127.0.0.1:" + serveur.getAddress().getPort() + chemin);
        var req = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(5))
            .method(methode, HttpRequest.BodyPublishers.noBody()).build();
        return client.send(req, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void sante() throws Exception {
        var r = requete("GET", "/health");
        assertEquals(200, r.statusCode());
        assertEquals("ok\n", r.body());
    }

    @Test
    void catalogueTrieEnUtf8() throws Exception {
        var r = requete("GET", "/materiels");
        assertEquals(200, r.statusCode());
        assertEquals("3D-01 Imprimante 3D\nCAM-01 Caméra\nVR-01 Casque VR\n", r.body());
    }

    @Test
    void reservationDeDemonstration() throws Exception {
        var r = requete("GET", "/reservations");
        assertEquals(200, r.statusCode());
        assertTrue(r.body().contains("materiel=CAM-01, demandeur=Equipe demo"));
        assertEquals(1, r.body().lines().count());
    }

    @Test
    void cheminInexact() throws Exception {
        assertEquals(404, requete("GET", "/health/autre").statusCode());
    }

    @Test
    void methodeInterdite() throws Exception {
        var r = requete("POST", "/reservations");
        assertEquals(405, r.statusCode());
        assertEquals("GET", r.headers().firstValue("Allow").orElseThrow());
    }
}
