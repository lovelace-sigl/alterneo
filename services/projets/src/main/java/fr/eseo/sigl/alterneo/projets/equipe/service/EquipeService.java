package fr.eseo.sigl.alterneo.projets.equipe.service;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import fr.eseo.sigl.alterneo.projets.equipe.AjouterMembresRequest;
import fr.eseo.sigl.alterneo.projets.equipe.AnnuaireUtilisateurs;
import fr.eseo.sigl.alterneo.projets.equipe.CreerEquipeRequest;
import fr.eseo.sigl.alterneo.projets.equipe.Equipe;
import fr.eseo.sigl.alterneo.projets.equipe.EquipeResponse;
import fr.eseo.sigl.alterneo.projets.equipe.exception.ConflitException;
import fr.eseo.sigl.alterneo.projets.equipe.exception.EquipeIntrouvableException;
import fr.eseo.sigl.alterneo.projets.equipe.repository.EquipeRepository;
import fr.eseo.sigl.alterneo.projets.projet.Projet;
import fr.eseo.sigl.alterneo.projets.projet.exception.ProjetIntrouvableException;
import fr.eseo.sigl.alterneo.projets.projet.repository.ProjetRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EquipeService {

    private final EquipeRepository equipes;
    private final ProjetRepository projets;
    private final AnnuaireUtilisateurs annuaire;

    public EquipeService(EquipeRepository equipes, ProjetRepository projets,
                         AnnuaireUtilisateurs annuaire) {
        this.equipes = equipes;
        this.projets = projets;
        this.annuaire = annuaire;
    }

    public EquipeResponse creer(UUID projetId, CreerEquipeRequest request, String cpId) {
        String nom = request.valider();
        Projet projet = projetDuCp(projetId, cpId);
        if (equipes.existsByNomIgnoreCaseAndCpId(nom, cpId)) {
            throw new ConflitException("Vous avez déjà une équipe portant ce nom");
        }
        Equipe equipe = new Equipe(nom, cpId);
        equipe.affecterA(projet);
        return EquipeResponse.from(equipes.save(equipe));
    }

    public EquipeResponse affecter(UUID projetId, UUID equipeId, String cpId) {
        Projet projet = projetDuCp(projetId, cpId);
        Equipe equipe = equipeDuCp(equipeId, cpId);
        equipe.affecterA(projet);
        return EquipeResponse.from(equipe);
    }

    @Transactional(readOnly = true)
    public List<EquipeResponse> lister(UUID projetId, String cpId) {
        projetDuCp(projetId, cpId);
        return equipes.findByProjets_Id(projetId).stream()
                .map(EquipeResponse::from)
                .toList();
    }

    public EquipeResponse ajouterMembres(UUID projetId, UUID equipeId,
                                         AjouterMembresRequest request, String cpId) {
        Set<String> ids = request.valider();
        Equipe equipe = equipeDuProjet(projetId, equipeId, cpId);

        // Tout est vérifié avant le premier ajout : en cas d'erreur, rien ne change
        for (String id : ids) {
            if (id.equals(cpId) || equipe.getMembres().contains(id)) {
                throw new ConflitException("Déjà membre de l'équipe : " + id);
            }
            if (!annuaire.estCollaborateur(id)) {
                throw new IllegalArgumentException("Pas un collaborateur : " + id);
            }
        }
        ids.forEach(equipe::ajouterMembre);
        return EquipeResponse.from(equipe);
    }

    public void retirerMembre(UUID projetId, UUID equipeId, String utilisateurId, String cpId) {
        Equipe equipe = equipeDuProjet(projetId, equipeId, cpId);
        if (utilisateurId.equals(cpId)) {
            throw new IllegalArgumentException("Le chef de projet ne peut pas être retiré");
        }
        if (!equipe.retirerMembre(utilisateurId)) {
            throw new EquipeIntrouvableException("Membre introuvable dans l'équipe");
        }
    }

    private Projet projetDuCp(UUID projetId, String cpId) {
        Projet projet = projets.findById(projetId)
                .orElseThrow(ProjetIntrouvableException::new);
        if (!projet.getCpId().equals(cpId)) {
            throw new AccessDeniedException("Vous n'êtes pas responsable de ce projet");
        }
        return projet;
    }

    private Equipe equipeDuCp(UUID equipeId, String cpId) {
        Equipe equipe = equipes.findById(equipeId)
                .orElseThrow(() -> new EquipeIntrouvableException("Équipe introuvable"));
        if (!equipe.getCpId().equals(cpId)) {
            throw new AccessDeniedException("Vous n'êtes pas responsable de cette équipe");
        }
        return equipe;
    }

    private Equipe equipeDuProjet(UUID projetId, UUID equipeId, String cpId) {
        Projet projet = projetDuCp(projetId, cpId);
        Equipe equipe = equipeDuCp(equipeId, cpId);
        if (!equipe.getProjets().contains(projet)) {
            throw new EquipeIntrouvableException("Équipe non affectée à ce projet");
        }
        return equipe;
    }
}