package com.universales.practica4.dto;

import java.util.List;

import lombok.Data;

@Data
public class CargaMasivaResponseDto {

	private String mensaje;
	private Integer totalRegistros;
	private Integer registrosGuardados;
	private Integer registrosRechazados;
	private List<ErrorCargaDto> errores;
	
}
