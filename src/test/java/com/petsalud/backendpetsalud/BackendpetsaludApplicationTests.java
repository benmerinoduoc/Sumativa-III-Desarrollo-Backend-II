package com.petsalud.backendpetsalud;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Disabled("Deshabilitado para ejecutar pruebas unitarias aisladas sin conexión a MySQL")
class BackendpetsaludApplicationTests {

	@Test
	void contextLoads() {
	}

}