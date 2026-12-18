package ma.est.hotelservices.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import ma.est.hotelservices.modele.StatutReservation;

/** Gère les réservations dans une liste locale et isolée. */
public class ReservationService {
    private final List<Reservation> reservations = new ArrayList<>();
    private final DisponibiliteService disponibiliteService;
    private final NotificationService notificationService;
    private int prochainNumero = 1;

    /**
     * Crée le service de réservation.
     *
     * @param disponibiliteService le service qui décide de la disponibilité
     * @param notificationService le service qui enregistre les notifications
     */
    public ReservationService(DisponibiliteService disponibiliteService,
                              NotificationService notificationService) {
        this.disponibiliteService = disponibiliteService;
        this.notificationService = notificationService;
    }

    /**
     * Crée une réservation si la chambre est disponible.
     *
     * @param chambre la chambre demandée
     * @param demande la demande de séjour
     * @param idClient l'identifiant du client (obligatoire)
     * @return la réservation créée, ou {@code null} si la chambre est indisponible
     * @throws IllegalArgumentException si l'identifiant du client est nul ou vide
     */
    public Reservation reserver(Chambre chambre, Demande demande, String idClient) {
        if (idClient == null || idClient.isBlank()) {
            throw new IllegalArgumentException("Le client générique est obligatoire.");
        }
        if (!disponibiliteService.disponible(chambre, demande, reservations)) {
            return null;
        }

        String id = String.format("R%02d", prochainNumero);
        prochainNumero++;
        Reservation reservation = new Reservation(id, idClient, chambre.getNumero(),
                demande.getArrivee(), demande.getDepart());
        reservations.add(reservation);
        notificationService.simuler(idClient, "Réservation confirmée : " + id);
        return reservation;
    }

    /**
     * Consulte une réservation.
     *
     * @param idReservation l'identifiant de la réservation
     * @param idActeur l'identifiant de la personne qui consulte
     * @param reception {@code true} si l'acteur appartient à la réception
     * @return la réservation, ou {@code null} si elle est introuvable ou
     *         si l'acteur n'y a pas droit
     */
    public Reservation consulter(String idReservation, String idActeur,
                                 boolean reception) {
        Reservation reservation = trouver(idReservation);
        if (reservation == null) {
            return null;
        }
        if (!reception && !reservation.appartientA(idActeur)) {
            return null;
        }
        return reservation;
    }

    /**
     * Annule une réservation et prévient le client concerné.
     *
     * @param idReservation l'identifiant de la réservation
     * @param idActeur l'identifiant de la personne qui annule
     * @param reception {@code true} si l'acteur appartient à la réception
     * @return {@code true} si l'annulation a eu lieu, {@code false} sinon
     */
    public boolean annuler(String idReservation, String idActeur, boolean reception) {
        Reservation reservation = trouver(idReservation);
        if (reservation == null) {
            return false;
        }
        if (!reception && !reservation.appartientA(idActeur)) {
            return false;
        }
        if (reservation.getStatut() == StatutReservation.ANNULEE) {
            return false;
        }

        reservation.annuler();
        notificationService.simuler(reservation.getIdClient(),
                "Réservation annulée : " + idReservation);
        return true;
    }

    /**
     * Retourne les réservations enregistrées.
     *
     * @return une vue non modifiable des réservations
     */
    public List<Reservation> getReservations() {
        return Collections.unmodifiableList(reservations);
    }

    private Reservation trouver(String idReservation) {
        for (Reservation reservation : reservations) {
            if (reservation.getId().equals(idReservation)) {
                return reservation;
            }
        }
        return null;
    }
}
