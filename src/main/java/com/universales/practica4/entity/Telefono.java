package com.universales.practica4.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "TELEFONO")
@Getter
@Setter
@NoArgsConstructor
public class Telefono implements Serializable{
	
	private static final long serialVersionUID = -4176662296883831078L;
	
	@SequenceGenerator(name = "seq_telefono", sequenceName = "SEQ_TELEFONO", allocationSize = 1)
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_telefono")
	private Long id;
	
	@Column(name = "NUMERO", nullable = false)
	private Integer numero;
	
	@ManyToOne
	@JoinColumn(name = "ID_CLIENTE", nullable = false)
	private Cliente cliente;
	
}
