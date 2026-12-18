package ma.est.hotelservices.service;

import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/** Vérifie si une chambre peut accepter une demande. */
public class DisponibiliteService {

    /**
     * Indique si la chambre peut accueillir la demande.
     *
     * <p>Une chambre ou une demande nulle, des dates invalides, un nombre de
     * personnes nul, négatif ou supérieur à la capacité, ou un conflit avec une
     * réservation active rendent la chambre indisponible.
     *
     * @param chambre la chambre testée
     * @param demande la demande de séjour
     * @param reservations les réservations existantes (peut être {@code null})
     * @return {@code true} si la chambre est disponible
     */
    public boolean disponible(Chambre chambre, Demande demande,
                              List<Reservation> reservations) {
        if (!demandeAcceptable(chambre, demande)) {
            return false;
        }
        return !aUnConflit(chambre, demande, reservations);
    }

    private boolean demandeAcceptable(Chambre chambre, Demande demande) {
        if (chambre == null || demande == null) {
            return false;
        }
        return demande.datesValides() && capaciteSuffisante(chambre, demande);
    }

    private boolean capaciteSuffisante(Chambre chambre, Demande demande) {
        int personnes = demande.getNombrePersonnes();
        return personnes > 0 && personnes <= chambre.getCapacite();
    }

    private boolean aUnConflit(Chambre chambre, Demande demande,
                               List<Reservation> reservations) {
        if (reservations == null) {
            return false;
        }
        for (Reservation reservation : reservations) {
            if (reservation.estEnConflit(chambre, demande)) {
                return true;
            }
        }
        return false;
    }
}
