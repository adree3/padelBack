package com.padel.app.services;

import com.padel.app.dtos.CrearServicioRequest;
import com.padel.app.dtos.ServicioDto;

import java.util.List;

public interface ServicioService {

    List<ServicioDto> listarServicios();

    ServicioDto crearServicio(CrearServicioRequest request);
}
