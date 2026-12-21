package com.universales.practica4.ws;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.universales.practica4.service.ClienteService;
import com.universales.practica4.util.ClienteUtil;
import com.universales.practica4.dto.CargaMasivaResponseDto;
import com.universales.practica4.dto.GeneralReponseDto;

@RestController
@RequestMapping("/cliente")
public class ClienteWebService {
	
	private final ClienteUtil clienteUtil;
	private final ClienteService clienteService;
	private static final Log log = LogFactory.getLog(ClienteWebService.class);
	
	public ClienteWebService(ClienteUtil clienteUtil, ClienteService clienteService) {
		this.clienteUtil = clienteUtil;
		this.clienteService = clienteService;
	}

	
	@PostMapping("/importarArchivo")
	public ResponseEntity<GeneralReponseDto<CargaMasivaResponseDto>> crearArchivo(
	        @RequestParam(value = "archivo", required = false) MultipartFile archivo) {

	    GeneralReponseDto<CargaMasivaResponseDto> response = new GeneralReponseDto<>();

	    try {

	        if (archivo == null || archivo.isEmpty()) {
	            
	            response = clienteUtil.toGeneralResponse(HttpStatus.BAD_REQUEST.value(), "Error: Necesita enviar un archivo", null);

	            return ResponseEntity.badRequest().body(response);
	        }
	        
	        String nombreArchivo = archivo.getOriginalFilename();

	        if (nombreArchivo == null ||
	            (!nombreArchivo.toLowerCase().endsWith(".xlsx") && !nombreArchivo.toLowerCase().endsWith(".xls"))) {
	            
	            response = clienteUtil.toGeneralResponse(HttpStatus.UNSUPPORTED_MEDIA_TYPE.value(), "Error: El archivo cargado no es válido", null);

	            return ResponseEntity.status(response.getStatus()).body(response);
	        }
	        
	        CargaMasivaResponseDto resultado = clienteService.procesarArchivoExcel(archivo);
	        
	        if("Error de estructura en el archivo".equals(resultado.getMensaje())) {
	        	
	        	response = clienteUtil.toGeneralResponse(HttpStatus.BAD_REQUEST.value(), "Error: Archivo invalido", resultado);
	            return ResponseEntity.badRequest().body(response);
	        	
	        }
	        
	        response = clienteUtil.toGeneralResponse(HttpStatus.OK.value(), "Carga exitosa", resultado);

	        return ResponseEntity.ok(response);

	    } catch (Exception e) {
	    	
	        log.error("Error en carga masiva en el servidor", e);
	        response = clienteUtil.toGeneralResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Error interno al procesar el archivo", null);

	        return ResponseEntity.internalServerError().body(response);
	    }
	}
	
}
