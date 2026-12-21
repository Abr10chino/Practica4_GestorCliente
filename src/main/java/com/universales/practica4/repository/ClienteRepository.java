package com.universales.practica4.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.universales.practica4.entity.Cliente;

@Repository("clienteRepository")
public interface ClienteRepository extends JpaRepository<Cliente, Long>{

	boolean existsByNit(String nit);
	
	boolean existsByDpi(String dpi);
	
}
