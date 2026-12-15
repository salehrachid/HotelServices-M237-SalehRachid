package ma.est.hotelservices.service;

import static ma.est.hotelservices.DonneesTest.CHAMBRE_101;
import static ma.est.hotelservices.DonneesTest.CLIENT_01;
import static ma.est.hotelservices.DonneesTest.CLIENT_02;
import static ma.est.hotelservices.DonneesTest.RESERVATION_01;
import static ma.est.hotelservices.DonneesTest.demande;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Reservation;
import ma.est.hotelservices.modele.StatutReservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ReservationServiceTest {
    private ReservationService service;
    private NotificationService notificationService;
    private Chambre chambre;

    @BeforeEach
    void preparer() {
        DisponibiliteService disponibiliteService = new DisponibiliteService();
        notificationService = new NotificationService();
        service = new ReservationService(disponibiliteService, notificationService);
        chambre = new Chambre(CHAMBRE_101, 2);
    }

    // ---------- reserver() ----------
    @Test
    @DisplayName("Une réservation disponible est confirmée et notifiée au client")
    void reservationDisponibleDoitEtreConfirmeeEtNotifieeLocalement() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), CLIENT_01);

        assertNotNull(reservation);
        assertAll(
                () -> assertEquals(RESERVATION_01, reservation.getId()),
                () -> assertEquals(CLIENT_01, reservation.getIdClient()),
                () -> assertEquals(CHAMBRE_101, reservation.getNumeroChambre()),
                () -> assertEquals(StatutReservation.CONFIRMEE, reservation.getStatut())
        );
        assertEquals(1, service.getReservations().size());
        assertEquals(1, notificationService.getNotifications().size());
        assertEquals(CLIENT_01, notificationService.getNotifications().get(0)
                .getDestinataire());
    }

    @Test
    @DisplayName("Une réservation en conflit n'est ni ajoutée ni notifiée")
    void reservationEnConflitNeDoitPasEtreAjoutee() {
        service.reserver(chambre, demande(5, 10, 2), CLIENT_01);

        Reservation resultat = service.reserver(chambre, demande(8, 12, 2), CLIENT_02);

        assertNull(resultat);
        assertEquals(1, service.getReservations().size());
        assertEquals(1, notificationService.getNotifications().size());
    }

    @Test
    @DisplayName("Un identifiant client vide est refusé")
    void identifiantClientVideDoitEtreRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> service.reserver(chambre, demande(5, 10, 2), " "));
        assertEquals(0, service.getReservations().size());
    }

    @Test
    @DisplayName("Un identifiant client nul est refusé")
    void identifiantClientNulDoitEtreRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> service.reserver(chambre, demande(5, 10, 2), null));
        assertEquals(0, service.getReservations().size());
    }

    // ---------- consulter() ----------
    @Test
    @DisplayName("Le propriétaire peut consulter sa réservation")
    void proprietaireDoitPouvoirConsulterSaReservation() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), CLIENT_01);

        Reservation resultat = service.consulter(reservation.getId(), CLIENT_01, false);

        assertSame(reservation, resultat);
    }

    @Test
    @DisplayName("Un autre client ne peut pas consulter la réservation")
    void autreClientNeDoitPasConsulterLaReservation() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), CLIENT_01);

        Reservation resultat = service.consulter(reservation.getId(), CLIENT_02, false);

        assertNull(resultat);
    }

    @Test
    @DisplayName("La réception peut consulter n'importe quelle réservation")
    void receptionDoitPouvoirConsulterLaReservation() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), CLIENT_01);

        Reservation resultat = service.consulter(reservation.getId(), "REC01", true);

        assertSame(reservation, resultat);
    }

    @Test
    @DisplayName("Consulter un identifiant inexistant sur une liste vide donne null")
    void consulterIdentifiantInexistantSurListeVideDoitRetournerNull() {
        assertNull(service.consulter("R99", CLIENT_01, false));
    }

    @Test
    @DisplayName("Consulter un identifiant inexistant sur une liste non vide donne null")
    void consulterIdentifiantInexistantSurListeNonVideDoitRetournerNull() {
        service.reserver(chambre, demande(5, 10, 2), CLIENT_01);

        assertNull(service.consulter("R99", CLIENT_01, false));
    }

    // ---------- annuler() ----------
    @Test
    @DisplayName("Le propriétaire peut annuler sa réservation")
    void proprietaireDoitPouvoirAnnulerSaReservation() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), CLIENT_01);

        boolean resultat = service.annuler(reservation.getId(), CLIENT_01, false);

        assertAll(
                () -> assertTrue(resultat),
                () -> assertEquals(StatutReservation.ANNULEE, reservation.getStatut()),
                () -> assertEquals(2, notificationService.getNotifications().size())
        );
    }

    @Test
    @DisplayName("La réception peut annuler la réservation d'un client et le client est prévenu")
    void receptionDoitPouvoirAnnulerLaReservationDunClient() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), CLIENT_01);

        boolean resultat = service.annuler(reservation.getId(), "REC01", true);

        assertTrue(resultat);
        assertEquals(StatutReservation.ANNULEE, reservation.getStatut());
        assertEquals(2, notificationService.getNotifications().size());
        assertEquals(CLIENT_01, notificationService.getNotifications().get(1)
                .getDestinataire());
    }

    @Test
    @DisplayName("Un client ne peut pas annuler la réservation d'un autre client")
    void clientNeDoitPasAnnulerLaReservationDunAutreClient() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), CLIENT_01);

        boolean resultat = service.annuler(reservation.getId(), CLIENT_02, false);

        assertFalse(resultat);
        assertEquals(StatutReservation.CONFIRMEE, reservation.getStatut());
        assertEquals(1, notificationService.getNotifications().size());
    }

    @Test
    @DisplayName("Une double annulation retourne false sans notification supplémentaire")
    void doubleAnnulationDoitRetournerFalseSansNotificationSupplementaire() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), CLIENT_01);
        service.annuler(reservation.getId(), CLIENT_01, false);

        boolean resultat = service.annuler(reservation.getId(), CLIENT_01, false);

        assertFalse(resultat);
        assertEquals(2, notificationService.getNotifications().size());
    }

    @Test
    @DisplayName("Annuler une réservation inexistante retourne false")
    void annulerReservationInexistanteDoitRetournerFalse() {
        assertFalse(service.annuler("R99", CLIENT_01, false));
    }
}