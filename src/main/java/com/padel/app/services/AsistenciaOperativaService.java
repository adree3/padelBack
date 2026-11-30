package com.padel.app.services;

import com.padel.app.dtos.AsistenciaSesionDto;
import com.padel.app.dtos.ConsumirRecuperacionRequest;
import com.padel.app.dtos.MarcarFaltaRequest;

public interface AsistenciaOperativaService {

    AsistenciaSesionDto marcarFalta(Long asistenciaId, MarcarFaltaRequest request);

    AsistenciaSesionDto consumirRecuperacion(ConsumirRecuperacionRequest request);
}
