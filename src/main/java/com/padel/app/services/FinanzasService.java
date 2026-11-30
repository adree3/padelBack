package com.padel.app.services;

import com.padel.app.dtos.CargoAlumnoDto;
import com.padel.app.dtos.ConciliacionPagoDto;
import com.padel.app.dtos.ConciliarPagoRequest;
import com.padel.app.dtos.CrearCargoManualRequest;
import com.padel.app.dtos.PagoDto;
import com.padel.app.dtos.RegistrarPagoRequest;

import java.util.List;

public interface FinanzasService {

    List<CargoAlumnoDto> listarCargosPendientes(Long alumnoId);

    List<PagoDto> listarPagosPendientes();

    CargoAlumnoDto crearCargoManual(CrearCargoManualRequest request);

    PagoDto registrarPago(RegistrarPagoRequest request);

    ConciliacionPagoDto conciliarPago(ConciliarPagoRequest request);
}
