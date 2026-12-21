package com.universales.practica4.dto;

import lombok.Data;

@Data
public class GeneralReponseDto<T> {

	private Integer status;
	private String message;
	private T payload;
	
}
