
package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class DemoApplicationTests {

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private UsuarioService usuarioService;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Test
	void contextLoads() {
		// Comprueba que la aplicación pueda iniciar.
	}

	@Test
	void usuarioDemoDebeExistir() {

		Usuario usuario = usuarioRepository
				.findByCorreo("demo@rutaperu.com")
				.orElse(null);

		assertNotNull(usuario);
		assertTrue(usuario.getClaveHash().startsWith("$2"));
	}

	@Test
	void registrarUsuarioDebeCifrarContrasena() {

		String correo = "prueba" + UUID.randomUUID()
				+ "@rutaperu.com";

		Usuario usuario = usuarioService.registrar(
				"Usuario",
				"Prueba",
				correo,
				"prueba123");

		assertNotNull(usuario.getId());

		assertNotEquals(
				"prueba123",
				usuario.getClaveHash());

		assertTrue(
				passwordEncoder.matches(
						"prueba123",
						usuario.getClaveHash()));
	}
}
