package com.universales.practica4.util;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.stream.IntStream;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.springframework.stereotype.Component;

import com.universales.practica4.dto.CargaMasivaResponseDto;
import com.universales.practica4.dto.ErrorCargaDto;
import com.universales.practica4.dto.GeneralReponseDto;

@Component
public class ClienteUtil {
	
	public <T> GeneralReponseDto<T> toGeneralResponse(Integer status, String message, T payload) {
		
		GeneralReponseDto<T> response = new GeneralReponseDto<>();
		
		response.setStatus(status);
		response.setMessage(message);
		response.setPayload(payload);
		
		return response;
		
	}
	
	public ErrorCargaDto crearError(int fila, String mensaje) {
		
		ErrorCargaDto error = new ErrorCargaDto();
		error.setFila(fila);
		error.setMensaje(mensaje);
		
		return error;
		
	}
	
	public void registrarError(CargaMasivaResponseDto response, int numeroFila, String mensaje) {

	    response.setRegistrosRechazados(response.getRegistrosRechazados() + 1);

	    response.getErrores().add(crearError(numeroFila, mensaje));

	}
	
	public String obtenerValorCelda(Row fila, int columna, DataFormatter formateador) {

	    if(fila.getCell(columna) == null) {
	        return "";
	    }

	    return formateador.formatCellValue(fila.getCell(columna)).trim();

	}
	
	public boolean verificarEncabezado(Row encabezado) {

	    return encabezado != null && encabezado.getLastCellNum() >= 8;

	}
	
	public String normalizarNit(String nit) {

	    return nit.replaceAll("[^A-Za-z0-9]", "").trim().toUpperCase();

	}
	
	public boolean verificadorNitValidoGuatemala(String nit) {
		
		if(nit != null && !nit.isBlank()) {
			
			nit = nit.toUpperCase();
			
			if(nit.length() >= 2 && nit.length() <= 12 && nit.matches("\\d+[0-9K]")){
				
				
				return verificadorModuloOnce(nit);
			}
			
		}
		
		return false;
		
	}
	
	private boolean verificadorModuloOnce(String nit) {
		
		int suma = IntStream.range(0, nit.length() - 1)
				.map(i -> Character.getNumericValue(nit.charAt(i)) * (nit.length() - i))
				.sum();
		
		int resultado = (11- (suma % 11)) %11;
		
		String digito = nit.substring(nit.length() - 1);
		
		if(resultado == 10) {
			
			return digito.equals("K");
			
		}else {
			
			return digito.equals(String.valueOf(resultado));
			
		}
		
	}
	
	public boolean verificadorDpiValidoGuatemala(String dpi) {
		
		if(dpi != null && !dpi.isBlank() && dpi.matches("\\d+") && dpi.length() == 13) {
			
			String municipio = dpi.substring(9, 11);
			String departamento = dpi.substring(11, 13);
			
			int codigoDepartamento = Integer.parseInt(departamento);
	        int codigoMunicipio = Integer.parseInt(municipio);
			
			if(codigoDepartamento >= 1 && codigoDepartamento <= 22
	                && codigoMunicipio >= 1 && codigoMunicipio <= 99) {

	            return true;

	        }
			
			
		}
		
		return false;
		
	}
	
	public Integer calcularEdad(LocalDate fecha) {
		
		LocalDate presente = LocalDate.now(ZoneId.of("America/Guatemala"));
		
		if(fecha == null || fecha.isAfter(presente)) {
			return null;
		}
		
		int edad = presente.getYear() - fecha.getYear();
		
		if(presente.getMonthValue() < fecha.getMonthValue() || (presente.getMonthValue() == fecha.getMonthValue() && presente.getDayOfMonth() < fecha.getDayOfMonth())) {
			
			edad --;
			
		}
		
		return edad;
		
	}
	

}
