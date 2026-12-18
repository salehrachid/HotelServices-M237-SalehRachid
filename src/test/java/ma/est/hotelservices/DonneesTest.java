package ma.est.hotelservices;

import java.time.LocalDate;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/** Données et fabriques partagées par les tests unitaires (aucun test ici). */
public final class DonneesTest {
    public static final int ANNEE_TEST = 2027;
    public static final int MOIS_TEST = 6;
    public static final String CHAMBRE_101 = "CH101";
    public static final String CHAMBRE_102 = "CH102";
    public static final String RESERVATION_01 = "R01";
    public static final String CLIENT_01 = "C01";
    public static final String CLIENT_02 = "C02";

    private DonneesTest() {
    }

    /**
     * Crée une date du mois de test.
     *
     * @param jour le jour du mois
     * @return la date correspondante
     */
    public static LocalDate date(int jour) {
        return LocalDate.of(ANNEE_TEST, MOIS_TEST, jour);
    }

    /**
     * Crée une demande dans le mois de test.
     *
     * @param jourArrivee le jour d'arrivée
     * @param jourDepart le jour de départ
     * @param personnes le nombre de personnes
     * @return la demande
     */
    public static Demande demande(int jourArrivee, int jourDepart, int personnes) {
        return new Demande(date(jourArrivee), date(jourDepart), personnes);
    }

    /**
     * Crée une réservation du client 01 dans le mois de test.
     *
     * @param numeroChambre la chambre réservée
     * @param jourArrivee le jour d'arrivée
     * @param jourDepart le jour de départ
     * @return la réservation
     */
    public static Reservation reservation(String numeroChambre, int jourArrivee,
                                          int jourDepart) {
        return new Reservation(RESERVATION_01, CLIENT_01, numeroChambre,
                date(jourArrivee), date(jourDepart));
    }
}
