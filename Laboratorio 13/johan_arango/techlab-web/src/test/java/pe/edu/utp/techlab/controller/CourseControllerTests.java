package pe.edu.utp.techlab.controller;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.utp.techlab.dto.CourseDto;
import pe.edu.utp.techlab.dto.CourseInputDto;
import pe.edu.utp.techlab.service.CourseService;

@WebMvcTest(CourseController.class)
class CourseControllerTests {

        @Autowired
        private MockMvc mvc;

        @MockitoBean
        private CourseService service;

        @Test
        void postCreaRecursoYDevuelveLocation() throws Exception {
                given(service.crear(any(CourseInputDto.class)))
                                .willReturn(new CourseDto(4L, "Java profesional", 24, 2L, "Back-end"));

                mvc.perform(post("/api/v1/cursos")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                                "{\"titulo\":\"Java profesional\",\"horas\":24,\"categoriaId\":2}"))
                                .andExpect(status().isCreated())
                                .andExpect(header().string(
                                                "Location",
                                                endsWith("/api/v1/cursos/4")))
                                .andExpect(jsonPath("$.id").value(4))
                                .andExpect(jsonPath("$.titulo").value("Java profesional"))
                                .andExpect(jsonPath("$.categoriaId").value(2))
                                .andExpect(jsonPath("$.categoriaNombre").value("Back-end"));
        }

        @Test
        void putActualizaYDeleteElimina() throws Exception {
                given(service.actualizar(
                                org.mockito.ArgumentMatchers.eq(4L),
                                any(CourseInputDto.class)))
                                .willReturn(new CourseDto(4L, "Java web", 32, 2L, "Back-end"));

                mvc.perform(put("/api/v1/cursos/4")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"titulo\":\"Java web\",\"horas\":32,\"categoriaId\":2}"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.horas").value(32));

                mvc.perform(delete("/api/v1/cursos/4"))
                                .andExpect(status().isNoContent());
        }

        @Test
        void errorDeEntradaUsaProblemDetail() throws Exception {
                mvc.perform(post("/api/v1/cursos")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"titulo\":\"\",\"horas\":24,\"categoriaId\":null}"))
                                .andExpect(status().isBadRequest())
                                .andExpect(content().contentTypeCompatibleWith(
                                                MediaType.APPLICATION_PROBLEM_JSON))
                                .andExpect(jsonPath("$.status").value(400))
                                .andExpect(jsonPath("$.title").value("Datos inválidos"))
                                .andExpect(jsonPath("$.errors.titulo").exists())
                                .andExpect(jsonPath("$.errors.categoriaId").exists());
        }
}
