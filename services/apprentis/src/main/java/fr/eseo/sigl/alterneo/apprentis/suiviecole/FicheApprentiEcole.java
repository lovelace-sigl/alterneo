package fr.eseo.sigl.alterneo.apprentis.suiviecole;

import java.util.List;

public record FicheApprentiEcole(
        ApprentiPourEcole apprenti, List<PeriodeEcoleDto> calendrier, List<PeriodeEcoleDto> examens) { }