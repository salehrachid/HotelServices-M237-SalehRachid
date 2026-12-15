package ma.est.hotelservices.service;

import static ma.est.hotelservices.DonneesTest.CHAMBRE_101;
import static ma.est.hotelservices.DonneesTest.CHAMBRE_102;
import static ma.est.hotelservices.DonneesTest.demande;
import static ma.est.hotelservices.DonneesTest.reservation;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RechercheServiceTest {
    private final RechercheService service = new RechercheService();
    private final DisponibiliteService disponibiliteService =
            new DisponibiliteService();

    @Test
    @DisplayName("Seule la chambre sans conflit est retournée")
    void seuleLaChambreSansConflitDoitEtreRetournee() {
        Chambre ch101 = new Chambre(CHAMBRE_101, 2);
        Chambre ch102 = new Chambre(CHAMBRE_102, 4);
        Reservation reservation = reservation(CHAMBRE_101, 5, 10);
        Demande demande = demande(8, 12, 2);

        List<Chambre> resultat = service.rechercher(List.of(ch101, ch102),
                demande, List.of(reservation), disponibiliteService);

        assertEquals(1, resultat.size());
        assertEquals(CHAMBRE_102, resultat.get(0).getNumero());
    }

    @Test
    @DisplayName("Une liste de chambres absente donne une liste vide")
    void listeDeChambresAbsenteDoitRetournerUneListeVide() {
        Demande demande = demande(8, 12, 2);

        List<Chambre> resultat = service.rechercher(null, demande,
                List.of(), disponibiliteService);

        assertTrue(resultat.isEmpty());
    }

    @Test
    @DisplayName("Un service de disponibilité nul donne une liste vide")
    void disponibiliteServiceNulDoitRetournerUneListeVide() {
        Chambre ch101 = new Chambre(CHAMBRE_101, 2);
        Demande demande = demande(8, 12, 2);

        List<Chambre> resultat = service.rechercher(List.of(ch101), demande,
                List.of(), null);

        assertTrue(resultat.isEmpty());
    }

    @Test
    @DisplayName("Une demande nulle donne une liste vide")
    void demandeNulleDoitRetournerUneListeVide() {
        Chambre ch101 = new Chambre(CHAMBRE_101, 2);

        List<Chambre> resultat = service.rechercher(List.of(ch101), null,
                List.of(), disponibiliteService);

        assertTrue(resultat.isEmpty());
    }

    @Test
    @DisplayName("Des dates inversées donnent une liste vide")
    void datesInverseesDoiventRetournerUneListeVide() {
        Chambre ch101 = new Chambre(CHAMBRE_101, 2);
        Demande demande = demande(12, 8, 2);

        List<Chambre> resultat = service.rechercher(List.of(ch101), demande,
                List.of(), disponibiliteService);

        assertTrue(resultat.isEmpty());
    }

    @Test
    @DisplayName("Une capacité valide est convertie en entier")
    void convertirCapaciteValideDoitRetournerLeNombre() {
        int capacite = service.convertirCapacite("4");

        assertEquals(4, capacite);
    }

    @Test
    @DisplayName("Une capacité non numérique est convertie en 0")
    void convertirCapaciteInvalideDoitRetournerZero() {
        int capacite = service.convertirCapacite("invalide");

        assertEquals(0, capacite);
    }
}
