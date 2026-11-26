package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.example.demo.repo.categoriaRepo;
import com.example.demo.repo.comentarioRepo;
import com.example.demo.repo.imagenRepo;
import com.example.demo.repo.productoRepo;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class DemoApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private productoRepo productoRepo;

	@Autowired
	private categoriaRepo categoriaRepo;

	@Autowired
	private comentarioRepo comentarioRepo;

	@Autowired
	private imagenRepo imagenRepo;

	@Autowired
	private ObjectMapper objectMapper;

	@BeforeEach
	void cleanUp() {
		categoriaRepo.deleteAll();
		comentarioRepo.deleteAll();
		imagenRepo.deleteAll();
		productoRepo.deleteAll();
	}

	@Test
	void contextLoads() {
	}

	@Test
	void swaggerUiYOpenApiDocsFuncionanYDocumentanProductos() throws Exception {
		mockMvc.perform(get("/swagger-ui/index.html"))
				.andExpect(status().isOk());

		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.info.title").value("API Spring Many-to-Many"))
				.andExpect(jsonPath("$.paths['/productos'].get.responses['200']").exists())
				.andExpect(jsonPath("$.paths['/producto'].post.responses['201']").exists())
				.andExpect(jsonPath("$.paths['/producto/{id}'].get.responses['200']").exists())
				.andExpect(jsonPath("$.paths['/producto/{id}'].get.responses['404']").exists())
				.andExpect(jsonPath("$.paths['/producto/{id}'].put.responses['200']").exists())
				.andExpect(jsonPath("$.paths['/producto/{id}'].put.responses['404']").exists())
				.andExpect(jsonPath("$.paths['/producto/{id}'].delete.responses['204']").exists())
				.andExpect(jsonPath("$.paths['/producto/{id}'].delete.responses['404']").exists());
	}

	@Test
	void codigosDeRespuestaHttpParaProductos() throws Exception {
		// GET /productos vacío -> 200 OK []
		mockMvc.perform(get("/productos"))
				.andExpect(status().isOk())
				.andExpect(content().json("[]"));

		// POST /producto -> 201 Created + Location header
		String crearPayload = """
				{
				  "nombre": "Proteína de fresa",
				  "descripcion": "2.2 kg",
				  "lote": "123456",
				  "precioUnitario": 1500.5,
				  "fechaCaducidad": "2026-05-04"
				}
				""";

		MvcResult postResult = mockMvc.perform(post("/producto")
				.contentType(MediaType.APPLICATION_JSON)
				.content(crearPayload))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isString())
				.andExpect(jsonPath("$.nombre").value("Proteína de fresa"))
				.andReturn();

		String id = objectMapper.readTree(postResult.getResponse().getContentAsString()).get("id").asText();
		assertThat(postResult.getResponse().getHeader("Location")).isEqualTo("/producto/" + id);

		// GET /producto/{id} existente -> 200 OK
		mockMvc.perform(get("/producto/{id}", id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(id))
				.andExpect(jsonPath("$.nombre").value("Proteína de fresa"));

		// GET /producto/{id} inexistente -> 404 Not Found
		mockMvc.perform(get("/producto/{id}", "does-not-exist"))
				.andExpect(status().isNotFound());

		// PUT /producto/{id} existente -> 200 OK
		String actualizarPayload = """
				{
				  "nombre": "Proteína de vainilla",
				  "descripcion": "2.5 kg",
				  "lote": "999999",
				  "precioUnitario": 1650.0,
				  "fechaCaducidad": "2027-06-07"
				}
				""";

		mockMvc.perform(put("/producto/{id}", id)
				.contentType(MediaType.APPLICATION_JSON)
				.content(actualizarPayload))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nombre").value("Proteína de vainilla"));

		// PUT /producto/{id} inexistente -> 404 Not Found (no lo crea)
		mockMvc.perform(put("/producto/{id}", "does-not-exist")
				.contentType(MediaType.APPLICATION_JSON)
				.content(actualizarPayload))
				.andExpect(status().isNotFound());
		assertThat(productoRepo.findAll()).hasSize(1);

		// DELETE /producto/{id} existente -> 204 No Content sin cuerpo
		mockMvc.perform(delete("/producto/{id}", id))
				.andExpect(status().isNoContent())
				.andExpect(content().string(""));

		// DELETE /producto/{id} inexistente -> 404 Not Found
		mockMvc.perform(delete("/producto/{id}", id))
				.andExpect(status().isNotFound());
	}

	@Test
	void recursosRelacionadosDevuelven404CuandoNoExisten() throws Exception {
		mockMvc.perform(get("/categoria/no-existe")).andExpect(status().isNotFound());
		mockMvc.perform(get("/categoria/producto/no-existe")).andExpect(status().isNotFound());
		mockMvc.perform(post("/addProductoCategoria/no-existe/no-existe")).andExpect(status().isNotFound());
		mockMvc.perform(delete("/categoria/no-existe")).andExpect(status().isNotFound());

		mockMvc.perform(get("/comentario/no-existe")).andExpect(status().isNotFound());
		mockMvc.perform(get("/comentarios/no-existe")).andExpect(status().isNotFound());
		mockMvc.perform(delete("/comentario/no-existe")).andExpect(status().isNotFound());

		mockMvc.perform(get("/imagen/no-existe")).andExpect(status().isNotFound());
		mockMvc.perform(get("/imagenes/no-existe")).andExpect(status().isNotFound());
		mockMvc.perform(delete("/imagen/no-existe")).andExpect(status().isNotFound());

		// Crear categoría -> 201 Created + Location
		MvcResult catRes = mockMvc.perform(post("/categoria")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"nombre\":\"Suplementos\",\"descripcion\":\"Vitaminas\",\"tipo\":\"Principal\"}"))
				.andExpect(status().isCreated())
				.andExpect(header().exists("Location"))
				.andReturn();
		String catId = objectMapper.readTree(catRes.getResponse().getContentAsString()).get("id").asText();

		mockMvc.perform(delete("/categoria/{id}", catId))
				.andExpect(status().isNoContent());
	}
}
