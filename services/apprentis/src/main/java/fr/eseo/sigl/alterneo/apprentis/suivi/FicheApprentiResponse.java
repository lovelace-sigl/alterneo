package fr.eseo.sigl.alterneo.apprentis.suivi;

import java.util.List;

public record FicheApprentiResponse(
        ApprentiResume apprenti, List<PeriodeDto> calendrier, List<PeriodeDto> examens) { }