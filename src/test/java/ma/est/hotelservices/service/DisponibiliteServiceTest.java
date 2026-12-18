package ma.est.hotelservices.service;

import static ma.est.hotelservices.DonneesTest.CHAMBRE_101;
import static ma.est.hotelservices.DonneesTest.CHAMBRE_102;
import static ma.est.hotelservices.DonneesTest.date;
import static ma.est.hotelservices.DonneesTest.demande;
import static ma.est.hotelservices.DonneesTest.reservation;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class DisponibiliteServiceTest {
    private DisponibiliteService service;
    private Chambre chambre;

    @BeforeEach
    void preparer() {
        service = new DisponibiliteService();
        chambre = new Chambre(CHAMBRE_101, 2);
    }

    // ---------- paramètres absents ----------
    @Test
    @DisplayName("Une chambre nulle est refusée")
    void chambreNulleDoitEtreRefusee() {
        Demande demande = demande(8, 12, 2);

        boolean resultat = service.disponible(null, demande, List.of());

        assertFalse(resultat);
    }

    @Test
    @DisplayName("Une demande nulle est refusée")
    void demandeNulleDoitEtreRefusee() {
        boolean resultat = service.disponible(chambre, null, List.of());

        assertFalse(resultat);
    }

    @Test
    @DisplayName("Une liste de réservations vide laisse la chambre disponible")
    void listeVideDoitRendreLaChambreDisponible() {
        Demande demande = demande(8, 12, 2);

        boolean resultat = service.disponible(chambre, demande, List.of());

        assertTrue(resultat);
    }

    @Test
    @DisplayName("Une liste de réservations nulle laisse la chambre disponible")
    void listeDeReservationsNulleDoitRendreLaChambreDisponible() {
        Demande demande = demande(8, 12, 2);

        boolean resultat = service.disponible(chambre, demande, null);

        assertTrue(resultat);
    }

    // ---------- capacité invalide ----------
    @ParameterizedTest
    @ValueSource(ints = {0, -1, 3})
    @DisplayName("Un nombre de personnes nul, négatif ou supérieur à la capacité est refusé")
    void capaciteInvalideDoitEtreRefusee(int nbPersonnes) {
        Demande demande = demande(8, 12, nbPersonnes);

        boolean resultat = service.disponible(chambre, demande, List.of());

        assertFalse(resultat);
    }

    // ---------- dates invalides ----------
    @ParameterizedTest
    @CsvSource({
            "10, 10",
            "12, 10"
    })
    @DisplayName("Des dates égales ou inversées sont refusées")
    void datesInvalidesDoiventEtreRefusees(int jourArrivee, int jourDepart) {
        Demande demande = demande(jourArrivee, jourDepart, 1);

        boolean resultat = service.disponible(chambre, demande, List.of());

        assertFalse(resultat);
    }

    @Test
    @DisplayName("Une date d'arrivée nulle est refusée")
    void arriveeNulleDoitEtreRefusee() {
        Demande demande = new Demande(null, date(12), 1);

        boolean resultat = service.disponible(chambre, demande, List.of());

        assertFalse(resultat);
    }

    @Test
    @DisplayName("Une date de départ nulle est refusée")
    void departNulDoitEtreRefuse() {
        Demande demande = new Demande(date(8), null, 1);

        boolean resultat = service.disponible(chambre, demande, List.of());

        assertFalse(resultat);
    }

    // ---------- bornes des dates face à la réservation du 5 au 10 ----------
    @ParameterizedTest
    @CsvSource({
            "2, 5, true",
            "10, 12, true",
            "8, 12, false",
            "4, 11, false",
            "5, 10, false",
            "6, 9, false"
    })
    @DisplayName("Bornes du séjour face à une réservation existante du 5 au 10")
    void bornesDeSejourFaceAUneReservationExistante(
            int jourArrivee, int jourDepart, boolean attendu) {
        Reservation reservation = reservation(CHAMBRE_101, 5, 10);
        Demande demande = demande(jourArrivee, jourDepart, 2);

        boolean resultat = service.disponible(chambre, demande, List.of(reservation));

        assertEquals(attendu, resultat);
    }

    @Test
    @DisplayName("Une réservation sur une autre chambre ne bloque pas la chambre testée")
    void reservationSurUneAutreChambreNeDoitPasBloquer() {
        Reservation autreChambre = reservation(CHAMBRE_102, 5, 10);
        Demande demande = demande(5, 10, 2);

        boolean resultat = service.disponible(chambre, demande, List.of(autreChambre));

        assertTrue(resultat);
    }
}
