package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.repository.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AffectationDesaffectationServiceTest {
    private EmployeRepository employeRepository;
    private AgenceRepository agenceRepository;
    private VehiculeRepository vehiculeRepository;
    private EquipementRepository equipementRepository;

    @BeforeEach
    void setUp() {
        employeRepository = mock(EmployeRepository.class);
        agenceRepository = mock(AgenceRepository.class);
        vehiculeRepository = mock(VehiculeRepository.class);
        equipementRepository = mock(EquipementRepository.class);
    }

    @Test
    void desaffecterEmployeRetireAgenceDuCoteProprietaire() {
        Agence sfax = agence(1L, "Sfax");
        Employe employe = employe(10L, sfax);
        sfax.getEmployes().add(employe);
        when(employeRepository.findById(10L)).thenReturn(Optional.of(employe));
        when(employeRepository.save(employe)).thenReturn(employe);

        Employe result = new IEmployeServiceImp(
                employeRepository, agenceRepository).desaffecterEmploye(10L);

        assertNull(result.getAgence());
        assertFalse(sfax.getEmployes().contains(employe));
        verify(employeRepository).save(employe);
    }

    @Test
    void affecterEmployeAffecteAlaNouvelleAgence() {
        Agence tunis = agence(2L, "Tunis");
        Employe employe = employe(10L, null);
        when(employeRepository.findById(10L)).thenReturn(Optional.of(employe));
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(tunis));
        when(employeRepository.save(employe)).thenReturn(employe);

        Employe result = new IEmployeServiceImp(
                employeRepository, agenceRepository).affecterEmploye(10L, 2L);

        assertSame(tunis, result.getAgence());
        assertTrue(tunis.getEmployes().contains(employe));
        verify(employeRepository).save(employe);
    }

    @Test
    void ajouterAgenceEtAffecterDeuxVehiculesEnregistreLesDeux() {
        IAgenceServiceImp service = new IAgenceServiceImp(
                agenceRepository, vehiculeRepository);
        Agence agence = agence(3L, "Sousse");
        Vehicule v1 = vehicule("123 TU 456");
        Vehicule v2 = vehicule("789 TU 123");
        agence.setVehicules(new ArrayList<>(List.of(v1, v2)));
        when(agenceRepository.save(any(Agence.class))).thenAnswer(inv -> {
            Agence a = inv.getArgument(0);
            a.setIdAgence(3L);
            return a;
        });
        when(vehiculeRepository.save(any(Vehicule.class))).thenAnswer(inv ->
                inv.getArgument(0));

        Agence result = service.ajouterAgenceEtAffecterVehicules(agence);

        assertEquals(2, result.getVehicules().size());
        assertSame(result, v1.getAgence());
        assertSame(result, v2.getAgence());
        verify(vehiculeRepository, times(2)).save(any(Vehicule.class));
    }

    @Test
    void affecterEtDesaffecterEquipementMetAJourLaRelationManyToMany() {
        Vehicule vehicule = vehicule("123 TU 456");
        Equipement equipement = new Equipement();
        equipement.setIdEquipement(5L);
        equipement.setLibelle("Siège bébé");
        when(vehiculeRepository.findById(7L)).thenReturn(Optional.of(vehicule));
        when(equipementRepository.findById(5L)).thenReturn(Optional.of(equipement));
        when(vehiculeRepository.save(vehicule)).thenReturn(vehicule);

        IVehiculeServiceImp service = new IVehiculeServiceImp(
                vehiculeRepository, equipementRepository);
        service.affecterEquipement(7L, 5L);
        assertTrue(vehicule.getEquipements().contains(equipement));
        assertTrue(equipement.getVehicules().contains(vehicule));

        service.desaffecterEquipement(7L, 5L);
        assertFalse(vehicule.getEquipements().contains(equipement));
        assertFalse(equipement.getVehicules().contains(vehicule));
        verify(vehiculeRepository, times(2)).save(vehicule);
    }

    private Agence agence(Long id, String ville) {
        Agence agence = new Agence();
        agence.setIdAgence(id);
        agence.setNom("Agence " + ville);
        agence.setVille(ville);
        agence.setEmployes(new ArrayList<>());
        agence.setVehicules(new ArrayList<>());
        return agence;
    }

    private Employe employe(Long id, Agence agence) {
        Employe employe = new Employe();
        employe.setIdEmploye(id);
        employe.setNom("Test");
        employe.setPrenom("Employe");
        employe.setRole(RoleEmploye.AGENT);
        employe.setAgence(agence);
        return employe;
    }

    private Vehicule vehicule(String immatriculation) {
        Vehicule v = new Vehicule();
        v.setImmatriculation(immatriculation);
        v.setMarque("Toyota");
        v.setModele("Yaris");
        v.setCategorie(CategorieVehicule.CITADINE);
        v.setTarifJournalier(new BigDecimal("100.00"));
        v.setStatut(StatutVehicule.DISPONIBLE);
        v.setEquipements(new ArrayList<>());
        v.setReservations(new ArrayList<>());
        return v;
    }
}
