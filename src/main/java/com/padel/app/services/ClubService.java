package com.padel.app.services;

import com.padel.app.dtos.ClubDto;
import com.padel.app.dtos.CrearClubRequest;

import java.util.List;

public interface ClubService {

    List<ClubDto> listarClubes();

    ClubDto crearClub(CrearClubRequest request);
}
