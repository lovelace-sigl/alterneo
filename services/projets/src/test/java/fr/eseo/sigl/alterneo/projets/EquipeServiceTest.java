package fr.eseo.sigl.alterneo.projets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import fr.eseo.sigl.alterneo.projets.equipe.AjouterMembresRequest;
import fr.eseo.sigl.alterneo.projets.equipe.AnnuaireUtilisateurs;
import fr.eseo.sigl.alterneo.projets.equipe.CreerEquipeRequest;
import fr.eseo.sigl.alterneo.projets.equipe.Equipe;
import fr.eseo.sigl.alterneo.projets.equipe.exception.ConflitException;
import fr.eseo.sigl.alterneo.projets.equipe.exception.EquipeIntrouvableException;
import fr.eseo.sigl.alterneo.projets.equipe.repository.EquipeRepository;
import fr.eseo.sigl.alterneo.projets.equipe.service.EquipeService;
import fr.eseo.sigl.alterneo.projets.projet.Projet;
import fr.eseo.sigl.alterneo.projets.projet.exception.ProjetIntrouvableException;
import fr.eseo.sigl.alterneo.projets.projet.repository.ProjetRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

@ExtendWith(MockitoExtension.class)
class EquipeServiceTest {

    @Mock
    private EquipeRepository equipes;
    @Mock
    private ProjetRepository projets;
    @Mock
    private AnnuaireUtilisateurs annuaire;
    @InjectMocks
    private EquipeService service;

    private final UUID projetId = UUID.randomUUID();
    private final UUID equipeId = UUID.randomUUID();
    private final String membre = UUID.randomUUID().toString();
    private final Projet projet = new Projet("Projet", null, "ESEO",
            LocalDate.of(2027, 1, 4), LocalDate.of(2027, 6, 30), "cp-1");
    private final AjouterMembresRequest ajout = new AjouterMembresRequest(Set.of(membre));

    private void projetTrouve() {
        when(projets.findById(projetId)).thenReturn(Optional.of(projet));
    }

    private Equipe equipeTrouvee(String cpId) {
        Equipe equipe = new Equipe("Back", cpId);
        when(equipes.findById(equipeId)).thenReturn(Optional.of(equipe));
        return equipe;
    }

    private Equipe equipeDuProjet() {
        projetTrouve();
        Equipe equipe = equipeTrouvee("cp-1");
        equipe.affecterA(projet);
        return equipe;
    }

    @Test
    void creer_shouldIncludeCp_whenValid() {
        projetTrouve();
        when(equipes.save(org.mockito.ArgumentMatchers.any(Equipe.class)))
                .thenAnswer(appel -> appel.getArgument(0));

        var reponse = service.creer(projetId, new CreerEquipeRequest(" Back "), "cp-1");

        assertEquals("Back", reponse.nom());
        assertTrue(reponse.membres().contains("cp-1"));
    }

    @Test
    void creer_shouldThrow_whenNameTaken() {
        projetTrouve();
        when(equipes.existsByNomIgnoreCaseAndCpId("Back", "cp-1")).thenReturn(true);
        var request = new CreerEquipeRequest("Back");

        assertThrows(ConflitException.class, () -> service.creer(projetId, request, "cp-1"));
    }

    @Test
    void lister_shouldThrow_whenProjectUnknown() {
        when(projets.findById(projetId)).thenReturn(Optional.empty());

        assertThrows(ProjetIntrouvableException.class, () -> service.lister(projetId, "cp-1"));
    }

    @Test
    void lister_shouldThrow_whenOtherCp() {
        projetTrouve();

        assertThrows(AccessDeniedException.class, () -> service.lister(projetId, "cp-2"));
    }

    @Test
    void lister_shouldReturnTeams_whenResponsable() {
        projetTrouve();
        when(equipes.findByProjets_Id(projetId)).thenReturn(List.of(new Equipe("Back", "cp-1")));

        assertEquals(1, service.lister(projetId, "cp-1").size());
    }

    @Test
    void affecter_shouldLinkTeam_whenOwner() {
        projetTrouve();
        Equipe equipe = equipeTrouvee("cp-1");

        service.affecter(projetId, equipeId, "cp-1");

        assertTrue(equipe.getProjets().contains(projet));
    }

    @Test
    void affecter_shouldThrow_whenTeamUnknown() {
        projetTrouve();
        when(equipes.findById(equipeId)).thenReturn(Optional.empty());

        assertThrows(EquipeIntrouvableException.class,
                () -> service.affecter(projetId, equipeId, "cp-1"));
    }

    @Test
    void affecter_shouldThrow_whenTeamOfOtherCp() {
        projetTrouve();
        equipeTrouvee("cp-2");

        assertThrows(AccessDeniedException.class,
                () -> service.affecter(projetId, equipeId, "cp-1"));
    }

    @Test
    void ajouterMembres_shouldAdd_whenCollaborator() {
        equipeDuProjet();
        when(annuaire.estCollaborateur(membre)).thenReturn(true);

        var reponse = service.ajouterMembres(projetId, equipeId, ajout, "cp-1");

        assertTrue(reponse.membres().contains(membre));
    }

    @Test
    void ajouterMembres_shouldThrow_whenNotCollaborator() {
        equipeDuProjet();

        assertThrows(IllegalArgumentException.class,
                () -> service.ajouterMembres(projetId, equipeId, ajout, "cp-1"));
    }

    @Test
    void ajouterMembres_shouldThrow_whenAlreadyMember() {
        equipeDuProjet().ajouterMembre(membre);

        assertThrows(ConflitException.class,
                () -> service.ajouterMembres(projetId, equipeId, ajout, "cp-1"));
    }

    @Test
    void ajouterMembres_shouldThrow_whenTeamNotOnProject() {
        projetTrouve();
        equipeTrouvee("cp-1");

        assertThrows(EquipeIntrouvableException.class,
                () -> service.ajouterMembres(projetId, equipeId, ajout, "cp-1"));
    }

    @Test
    void retirerMembre_shouldRemove_whenMember() {
        Equipe equipe = equipeDuProjet();
        equipe.ajouterMembre(membre);

        service.retirerMembre(projetId, equipeId, membre, "cp-1");

        assertTrue(equipe.getMembres().isEmpty());
    }

    @Test
    void retirerMembre_shouldThrow_whenCp() {
        equipeDuProjet();

        assertThrows(IllegalArgumentException.class,
                () -> service.retirerMembre(projetId, equipeId, "cp-1", "cp-1"));
    }

    @Test
    void retirerMembre_shouldThrow_whenUnknownMember() {
        equipeDuProjet();

        assertThrows(EquipeIntrouvableException.class,
                () -> service.retirerMembre(projetId, equipeId, membre, "cp-1"));
    }
}