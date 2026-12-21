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

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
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
	private static final Log log = LogFactory.getLog(ClienteService.class);
	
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
	
	        if(!cUtil.verificarEncabezado(encabezado)) {
	
	            response.getErrores().add(cUtil.crearError(1, "El archivo no tiene las 8 columnas esperadas"));
	
	            response.setMensaje("Error de estructura en el archivo");
	
	            return response;
	
	        }
	
	        Set<String> nitsArchivo = new HashSet<>();
	
	        Set<String> dpisArchivo = new HashSet<>();
	
	        IntStream.rangeClosed(1, hoja.getLastRowNum())
	            .forEach(i -> {
	
	                Row fila = hoja.getRow(i);
	
	                if(fila == null) {
	                    return;
	                }
	
	                int numeroFila = i + 1;
	
	                procesarFila(
	                    fila,
	                    numeroFila,
	                    response,
	                    formateador,
	                    nitsArchivo,
	                    dpisArchivo
	                );
	
	            });
	
	        response.setMensaje("Carga masiva finalizada");
	
	    } catch(Exception e) {
	
	    	log.error("Error al procesar el archivo Excel: " + e.getMessage(), e);
	        throw new RuntimeException("Error al procesar el archivo Excel", e);
	
	    } finally {
	
	        if(workbook != null) {
	
	            try {
	
	                workbook.close();
	
	            } catch(IOException ignored) {
	
	                log.warn("No se puede cerrar el workbook de excel", ignored);
	
	            }
	        }
	    }
	
	    return response;
	
	}
	


	private void procesarFila(
	        Row fila,
	        int numeroFila,
	        CargaMasivaResponseDto response,
	        DataFormatter formateador,
	        Set<String> nitsArchivo,
	        Set<String> dpisArchivo) {
	
	    response.setTotalRegistros(response.getTotalRegistros() + 1);
	
	    String nit = cUtil.obtenerValorCelda(fila, 0, formateador);
	    String dpi = cUtil.obtenerValorCelda(fila, 1, formateador);

	    String nitValidacion = cUtil.normalizarNit(nit);
	
	    if(!validarIdentificadores(nit,nitValidacion, dpi, numeroFila, response, nitsArchivo, dpisArchivo)) {
	        return;
	    }
	
	    String primerNombre = cUtil.obtenerValorCelda(fila, 2, formateador);
	
	    if(primerNombre.isBlank()) {
	        cUtil.registrarError(response, numeroFila, "El primer nombre está vacío");
	        return;
	    }
	
	    String segundoNombre = cUtil.obtenerValorCelda(fila, 3, formateador);
	    String primerApellido = cUtil.obtenerValorCelda(fila, 4, formateador);
	
	    if(primerApellido.isBlank()) {
	        cUtil.registrarError(response, numeroFila, "El primer apellido está vacío");
	        return;
	    }
	
	    String segundoApellido = cUtil.obtenerValorCelda(fila, 5, formateador);
	    String fechaNacimiento = cUtil.obtenerValorCelda(fila, 6, formateador);
	
	    if(fechaNacimiento.isBlank()) {
	        cUtil.registrarError(response, numeroFila, "La fecha de nacimiento está vacía");
	        return;
	    }
	
	    LocalDate fechaNacimientoParseada;
	    Integer edad;
	
	    try {
	        fechaNacimientoParseada = LocalDate.parse(
	                fechaNacimiento,
	                DateTimeFormatter.ofPattern("dd/MM/yyyy")
	        );
	        edad = cUtil.calcularEdad(fechaNacimientoParseada);
	    } catch(DateTimeParseException e) {
	        cUtil.registrarError(response, numeroFila, "La fecha de nacimiento no es válida");
	        return;
	    }
	
	    String telefonoTexto = cUtil.obtenerValorCelda(fila, 7, formateador);
	    List<String> telefonosValidos = new ArrayList<>();
	
	    if(!telefonoTexto.isBlank()) {
	        String[] partesTelefono = telefonoTexto.split("\\|");
	
	        telefonosValidos = Arrays.stream(partesTelefono)
	                .map(String::trim)
	                .filter(parte -> !parte.isBlank())
	                .map(parte -> {
	                    String limpio = parte.replaceAll("\\D", "");
	
	                    if(!limpio.matches("\\d{8}")) {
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
	
	    if(!telefonosValidos.isEmpty()) {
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
	
	        if(!listaTelefonos.isEmpty()) {
	            tRepository.saveAll(listaTelefonos);
	        }
	    }
	
	    response.setRegistrosGuardados(response.getRegistrosGuardados() + 1);
	}

	
	private boolean validarIdentificadores(
	        String nit,
	        String nitValidacion,
	        String dpi,
	        int numeroFila,
	        CargaMasivaResponseDto response,
	        Set<String> nitsArchivo,
	        Set<String> dpisArchivo) {

	    if(nitValidacion.isBlank()) {
	        cUtil.registrarError(response, numeroFila, "El NIT está vacío");
	        return false;
	    }

	    if(!cUtil.verificadorNitValidoGuatemala(nitValidacion)) {
	        cUtil.registrarError(response, numeroFila, "NIT con formato inválido para Guatemala");
	        return false;
	    }

	    if(!nitsArchivo.add(nitValidacion)) {
	        cUtil.registrarError(response, numeroFila, "NIT duplicado dentro del archivo");
	        return false;
	    }

	    if(cRepository.existsByNit(nit)) {
	        cUtil.registrarError(response, numeroFila, "NIT ya existente en la base de datos");
	        return false;
	    }

	    if(dpi.isBlank()) {
	        cUtil.registrarError(response, numeroFila, "El DPI está vacío");
	        return false;
	    }

	    if(!cUtil.verificadorDpiValidoGuatemala(dpi)) {
	        cUtil.registrarError(response, numeroFila, "DPI con formato inválido para Guatemala");
	        return false;
	    }

	    if(!dpisArchivo.add(dpi)) {
	        cUtil.registrarError(response, numeroFila, "DPI duplicado dentro del archivo");
	        return false;
	    }

	    if(cRepository.existsByDpi(dpi)) {
	        cUtil.registrarError(response, numeroFila, "DPI ya existente en la base de datos");
	        return false;
	    }

	    return true;
	}



}
