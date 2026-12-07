package tn.esprit.autoloc.Config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.repository.AgenceRepository;
import tn.esprit.autoloc.repository.ClientRepository;
import tn.esprit.autoloc.repository.ReservationRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Données de test pour les méthodes Spring Data JPA Keywords.
 * Insertion unique : rien n'est ajouté si le client témoin existe déjà.
 */
@Component
public class KeywordsDataSeeder implements CommandLineRunner {

    private final AgenceRepository agenceRepository;
    private final VehiculeRepository vehiculeRepository;
    private final ClientRepository clientRepository;
    private final ReservationRepository reservationRepository;

    public KeywordsDataSeeder(AgenceRepository agenceRepository, VehiculeRepository vehiculeRepository,
                              ClientRepository clientRepository, ReservationRepository reservationRepository) {
        this.agenceRepository = agenceRepository;
        this.vehiculeRepository = vehiculeRepository;
        this.clientRepository = clientRepository;
        this.reservationRepository = reservationRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (clientRepository.existsByEmail("amine.bensalah@autoloc.tn")) {
            return;
        }
        Agence tunis = agence("AutoLoc Tunis Centre", "Tunis", "Avenue Habib Bourguiba", "71 000 111");
        Agence sousse = agence("AutoLoc Sousse", "Sousse", "Boulevard du 14 Janvier", "73 000 222");

        Vehicule v208 = vehicule("KW-101-TU", "Peugeot", "208", CategorieVehicule.CITADINE, "85.00", StatutVehicule.DISPONIBLE, tunis);
        Vehicule sportage = vehicule("KW-102-TU", "Kia", "Sportage", CategorieVehicule.SUV, "160.00", StatutVehicule.DISPONIBLE, tunis);
        Vehicule tucson = vehicule("KW-103-TU", "Hyundai", "Tucson", CategorieVehicule.SUV, "175.00", StatutVehicule.DISPONIBLE, sousse);
        Vehicule passat = vehicule("KW-104-TU", "Volkswagen", "Passat", CategorieVehicule.BERLINE, "140.00", StatutVehicule.LOUE, tunis);
        Vehicule master = vehicule("KW-105-TU", "Renault", "Master", CategorieVehicule.UTILITAIRE, "190.00", StatutVehicule.MAINTENANCE, sousse);

        Client amine = client("Ben Salah", "Amine", "amine.bensalah@autoloc.tn", "22 111 333", "PERMIS-KW-001", LocalDate.of(2026, 9, 12));
        Client sarra = client("Ben Ali", "Sarra", "sarra.benali@autoloc.tn", "98 222 444", "PERMIS-KW-002", LocalDate.of(2026, 10, 3));
        Client youssef = client("Trabelsi", "Youssef", "youssef.trabelsi@autoloc.tn", "55 333 555", "PERMIS-KW-003", LocalDate.of(2026, 6, 20));
        Client rania = client("Benmansour", "Rania", "rania.benmansour@autoloc.tn", "29 444 666", "PERMIS-KW-004", LocalDate.of(2026, 11, 15));

        reservation(amine, passat, LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 15), StatutReservation.CONFIRMEE);
        reservation(amine, sportage, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 5), StatutReservation.TERMINEE);
        reservation(sarra, v208, LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 27), StatutReservation.CONFIRMEE);
        reservation(youssef, tucson, LocalDate.of(2027, 1, 5), LocalDate.of(2027, 1, 10), StatutReservation.EN_ATTENTE);
        reservation(rania, master, LocalDate.of(2026, 12, 2), LocalDate.of(2026, 12, 4), StatutReservation.ANNULEE);
    }

    private Agence agence(String nom, String ville, String adresse, String tel) {
        Agence a = new Agence();
        a.setNom(nom);
        a.setVille(ville);
        a.setAdresse(adresse);
        a.setTelephone(tel);
        return agenceRepository.save(a);
    }

    private Vehicule vehicule(String immat, String marque, String modele, CategorieVehicule cat,
                              String tarif, StatutVehicule statut, Agence agence) {
        Vehicule v = new Vehicule();
        v.setImmatriculation(immat);
        v.setMarque(marque);
        v.setModele(modele);
        v.setCategorie(cat);
        v.setTarifJournalier(new BigDecimal(tarif));
        v.setStatut(statut);
        v.setAgence(agence);
        return vehiculeRepository.save(v);
    }

    private Client client(String nom, String prenom, String email, String tel, String permis, LocalDate inscription) {
        Client c = new Client();
        c.setNom(nom);
        c.setPrenom(prenom);
        c.setEmail(email);
        c.setTelephone(tel);
        c.setNumPermis(permis);
        c.setDateInscription(inscription);
        return clientRepository.save(c);
    }

    private void reservation(Client client, Vehicule vehicule, LocalDate debut, LocalDate fin, StatutReservation statut) {
        Reservation r = new Reservation();
        r.setClient(client);
        r.setVehicule(vehicule);
        r.setDateDebut(debut);
        r.setDateFin(fin);
        r.setStatut(statut);
        reservationRepository.save(r);
    }
}
