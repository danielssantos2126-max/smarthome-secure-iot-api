package com.smarthome.smarthome_secure_iot_api.repository;

import com.smarthome.smarthome_secure_iot_api.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);
}
