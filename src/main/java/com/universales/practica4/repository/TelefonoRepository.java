package com.universales.practica4.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.universales.practica4.entity.Telefono;

@Repository("telefonoRepository")
public interface TelefonoRepository extends JpaRepository<Telefono, Long>{

	Optional<Telefono> findByNumero(Integer numero);
	
	boolean existsByNumeroAndCliente_Id(Integer numero, Long clienteId);
	
}
