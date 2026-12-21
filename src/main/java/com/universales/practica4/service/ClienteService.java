package com.universales.practica4.service;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.IntStream;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.universales.practica4.dto.CargaMasivaResponseDto;
import com.universales.practica4.entity.Cliente;
import com.universales.practica4.entity.Telefono;
import com.universales.practica4.repository.ClienteRepository;
import com.universales.practica4.repository.TelefonoRepository;
import com.universales.practica4.util.ClienteUtil;

@Service
public class ClienteService {
	
	private final ClienteUtil cUtil;
	private final ClienteRepository cRepository;
	private final TelefonoRepository tRepository;
	
	public ClienteService(ClienteUtil cUtil, ClienteRepository cRepository, TelefonoRepository tRepository) {
		
		this.cUtil = cUtil;
		this.cRepository = cRepository;
		this.tRepository = tRepository;
		
	}
	
	public CargaMasivaResponseDto procesarArchivoExcel(MultipartFile archivo) {
			
		CargaMasivaResponseDto response = new CargaMasivaResponseDto();
		DataFormatter formateador = new DataFormatter();
		Workbook workbook = null;
		Row encabezado;
			
		response.setMensaje("Analizando Datos . . .");
		response.setTotalRegistros(0);
		response.setRegistrosGuardados(0);
		response.setRegistrosRechazados(0);
		response.setErrores(new ArrayList<>());
			
		try {
				
			workbook = WorkbookFactory.create(archivo.getInputStream());
			Sheet hoja = workbook.getSheetAt(0);
				
			encabezado = hoja.getRow(0);
				
			if(encabezado == null || encabezado.getLastCellNum() < 8) {
				
				response.getErrores().add(cUtil.crearError(1, "El archivo no tiene las 8 columnas esperadas"));
				response.setMensaje("Error de estructura en el archivo");
				
				return response;
					
			}
			
			Set<String> nitsArchivo = new HashSet<>();
			Set<String> dpisArchivo = new HashSet<>();
			
			IntStream.rangeClosed(1, hoja.getLastRowNum())
				.forEach(i ->{
					
					Row fila = hoja.getRow(i);
					
					if(fila == null) {
						return;
					}
					
					int numeroFila = i + 1;
					
					response.setTotalRegistros(response.getTotalRegistros() + 1);
					
					String nit = fila.getCell(0) == null ? "":formateador.formatCellValue(fila.getCell(0))
							.replaceAll("[^A-Za-z0-9]", "")
			                .trim()
			                .toUpperCase();
					
					if(nit.isBlank()) {
						response.setRegistrosRechazados(response.getRegistrosRechazados() + 1);
					    response.getErrores().add(cUtil.crearError(numeroFila, "El NIT está vacío"));
					    return;
					}
					
					if(!cUtil.verificadorNitValidoGuatemala(nit)) {
						response.setRegistrosRechazados(response.getRegistrosRechazados() + 1);
					    response.getErrores().add(cUtil.crearError(numeroFila, "NIT con formato inválido para Guatemala"));
					    return;
					}
					
					if(!nitsArchivo.add(nit)) {
						
						response.setRegistrosRechazados(response.getRegistrosRechazados() + 1);
					    response.getErrores().add(cUtil.crearError(numeroFila, "NIT duplicado dentro del archivo"));
					    return;
						
					}
					
					if(cRepository.existsByNit(nit)) {
						
						response.setRegistrosRechazados(response.getRegistrosRechazados() + 1);
					    response.getErrores().add(cUtil.crearError(numeroFila, "NIT ya existente en la base de datos"));
					    return;
						
					}
					
					String dpi = fila.getCell(1) == null ? "":formateador.formatCellValue(fila.getCell(1)).trim();
					
					if(dpi.isBlank()) {
						response.setRegistrosRechazados(response.getRegistrosRechazados() + 1);
					    response.getErrores().add(cUtil.crearError(numeroFila, "El DPI está vacío"));
					    return;
					}
					
					if(!cUtil.verificadorDpiValidoGuatemala(dpi)) {
						response.setRegistrosRechazados(response.getRegistrosRechazados() + 1);
					    response.getErrores().add(cUtil.crearError(numeroFila, "DPI con formato inválido para Guatemala"));
					    return;
					}
					
					if(!dpisArchivo.add(dpi)) {
						
						response.setRegistrosRechazados(response.getRegistrosRechazados() + 1);
					    response.getErrores().add(cUtil.crearError(numeroFila, "DPI duplicado dentro del archivo"));
					    return;
						
					}
					
					if(cRepository.existsByDpi(dpi)) {
						
						response.setRegistrosRechazados(response.getRegistrosRechazados() + 1);
					    response.getErrores().add(cUtil.crearError(numeroFila, "DPI ya existente en la base de datos"));
					    return;
						
					}
					
					String primerNombre = fila.getCell(2) == null ? "":formateador.formatCellValue(fila.getCell(2)).trim();

					if(primerNombre.isBlank()) {
						response.setRegistrosRechazados(response.getRegistrosRechazados() + 1);
					    response.getErrores().add(cUtil.crearError(numeroFila, "El primer nombre está vacío"));
					    return;
					}
					
					String segundoNombre = fila.getCell(3) == null ? "" : formateador.formatCellValue(fila.getCell(3)).trim();
					
					String primerApellido = fila.getCell(4) == null ? "":formateador.formatCellValue(fila.getCell(4)).trim();

					if(primerApellido.isBlank()) {
						response.setRegistrosRechazados(response.getRegistrosRechazados() + 1);
					    response.getErrores().add(cUtil.crearError(numeroFila, "El primer apellido está vacío"));
					    return;
					}
					
					String segundoApellido = fila.getCell(5) == null ? "" : formateador.formatCellValue(fila.getCell(5)).trim();
					
					String fechaNacimiento = fila.getCell(6) == null ? "":formateador.formatCellValue(fila.getCell(6)).trim();

					if(fechaNacimiento.isBlank()) {
						response.setRegistrosRechazados(response.getRegistrosRechazados() + 1);
					    response.getErrores().add(cUtil.crearError(numeroFila, "La fecha de nacimiento está vacía"));
					    return;
					}
					
					LocalDate fechaNacimientoParseada;
					Integer edad;
					
					try {
						
						fechaNacimientoParseada = LocalDate.parse(fechaNacimiento, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
						
						edad = cUtil.calcularEdad(fechaNacimientoParseada);
						
						
					} catch (DateTimeParseException e) {
						response.setRegistrosRechazados(response.getRegistrosRechazados() + 1);
						response.getErrores().add(cUtil.crearError(numeroFila, "La fecha de nacimiento no es válida"));
						return;
					}
					
					String telefonoTexto = fila.getCell(7) == null ? "" : formateador.formatCellValue(fila.getCell(7)).trim();
					
					List<String> telefonosValidos = new ArrayList<>();
					
					if(!telefonoTexto.isBlank()) {
						
						String[] partesTelefono = telefonoTexto.split("\\|");
						
						telefonosValidos = Arrays.stream(partesTelefono)
								.map(String::trim)
								.filter(parte -> !parte.isBlank())
								.map(parte -> {
									
									String limpio = parte.replaceAll("[^0-9]", "");
									if (!limpio.matches("\\d{8}")) {
										response.getErrores().add(
												cUtil.crearError(numeroFila, "Teléfono inválido (" + parte + "), debe tener 8 dígitos")
										);
										return null;
									}
									
									return limpio;
									
								})
								.filter(Objects::nonNull)
								.toList();
						
					}
					
					Cliente cliente = new Cliente();
					cliente.setNit(nit);
					cliente.setDpi(dpi);
					cliente.setNombre((primerNombre + " " + segundoNombre).trim());
					cliente.setApellido((primerApellido + " " + segundoApellido).trim());
					cliente.setFechaNacimiento(fechaNacimientoParseada);
					cliente.setEdad(edad);
					
					Cliente clienteGuardado = cRepository.save(cliente);
					
					if (!telefonosValidos.isEmpty()) {
						List<Telefono> listaTelefonos = telefonosValidos.stream()
								.distinct()
								.map(Integer::valueOf)
								.filter(numero -> !tRepository.existsByNumeroAndCliente_Id(numero, clienteGuardado.getId()))
								.map(numero -> {
									Telefono tel = new Telefono();
									tel.setNumero(numero);
									tel.setCliente(clienteGuardado);
									return tel;
								})
								.toList();

						if (!listaTelefonos.isEmpty()) {
							tRepository.saveAll(listaTelefonos);
						}
					}
					
					response.setRegistrosGuardados(response.getRegistrosGuardados() + 1);
					
				});
			
			response.setMensaje("Carga masiva finalizada");
				
		}catch(Exception e) {
				
			throw new RuntimeException("Error al procesar el archivo Excel", e);
				
		}finally {
				
			if(workbook != null) {
					
				try {
					workbook.close();
				}catch(IOException ignored) {
				}
					
			}
				
		}
			
		return response;
			
	}

}
