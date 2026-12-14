package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RechercheIntegrationTest {

    private DisponibiliteService dispo;
    private RechercheService recherche;
    private ReservationService reservationService;
    private Chambre ch101;
    private Chambre ch102;
    private Chambre ch103;
    private List<Chambre> catalogue;
    private Reservation reservationC01;

    @BeforeEach
    void prepare() {
        dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        recherche = new RechercheService();
        reservationService = new ReservationService(dispo, notif);

        ch101 = new Chambre("CH101", 2);
        ch102 = new Chambre("CH102", 4);
        ch103 = new Chambre("CH103", 2);
        catalogue = List.of(ch101, ch102, ch103);

        Demande sejourC01 = new Demande(LocalDate.of(2027, 8, 1), LocalDate.of(2027, 8, 5), 2);
        reservationC01 = reservationService.reserver(ch101, sejourC01, "C01");
    }

    @Test
    void rechercheExclutChambreReservee_etFiltreParCapacite() {
        assertNotNull(reservationC01);
        Demande pour2 = new Demande(LocalDate.of(2027, 8, 2), LocalDate.of(2027, 8, 4), 2);
        Demande pour3 = new Demande(LocalDate.of(2027, 8, 2), LocalDate.of(2027, 8, 4), 3);

        List<Chambre> resultat2 = recherche.rechercher(
                catalogue, pour2, reservationService.getReservations(), dispo);
        List<Chambre> resultat3 = recherche.rechercher(
                catalogue, pour3, reservationService.getReservations(), dispo);

        assertAll(
                () -> assertEquals(2, resultat2.size()),
                () -> assertTrue(resultat2.contains(ch102)),
                () -> assertTrue(resultat2.contains(ch103)),
                () -> assertEquals(1, resultat3.size()),
                () -> assertEquals("CH102", resultat3.get(0).getNumero())
        );
    }

    @Test
    void annulationReintegreLaChambreDansLaRecherche() {
        Demande pour2 = new Demande(LocalDate.of(2027, 8, 2), LocalDate.of(2027, 8, 4), 2);

        boolean annulee = reservationService.annuler(reservationC01.getId(), "C01", false);
        List<Chambre> resultat = recherche.rechercher(
                catalogue, pour2, reservationService.getReservations(), dispo);

        assertAll(
                () -> assertTrue(annulee),
                () -> assertEquals(3, resultat.size()),
                () -> assertTrue(resultat.contains(ch101)),
                () -> assertTrue(resultat.contains(ch102)),
                () -> assertTrue(resultat.contains(ch103))
        );
    }
}