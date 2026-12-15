package ma.est.hotelservices.modele;

import static ma.est.hotelservices.DonneesTest.date;
import static ma.est.hotelservices.DonneesTest.demande;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DemandeTest {

    @Test
    @DisplayName("Une arrivée nulle rend les dates invalides")
    void arriveeNulleDoitRendreLesDatesInvalides() {
        Demande demande = new Demande(null, date(10), 2);

        boolean resultat = demande.datesValides();

        assertFalse(resultat);
    }

    @Test
    @DisplayName("Un départ nul rend les dates invalides")
    void departNulDoitRendreLesDatesInvalides() {
        Demande demande = new Demande(date(8), null, 2);

        boolean resultat = demande.datesValides();

        assertFalse(resultat);
    }

    @Test
    @DisplayName("Arrivée égale au départ (0 nuit) : dates invalides")
    void arriveeEgaleDepartDoitRendreLesDatesInvalides() {
        Demande demande = demande(10, 10, 2);

        boolean resultat = demande.datesValides();

        assertFalse(resultat);
    }

    @Test
    @DisplayName("Arrivée après le départ (dates inversées) : dates invalides")
    void arriveeApresDepartDoitRendreLesDatesInvalides() {
        Demande demande = demande(12, 10, 2);

        boolean resultat = demande.datesValides();

        assertFalse(resultat);
    }
}
