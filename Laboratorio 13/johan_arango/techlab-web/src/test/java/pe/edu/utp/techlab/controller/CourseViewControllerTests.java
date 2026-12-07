package pe.edu.utp.techlab.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willDoNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.utp.techlab.dto.CategoryDto;
import pe.edu.utp.techlab.dto.CourseDto;
import pe.edu.utp.techlab.dto.CourseInputDto;
import pe.edu.utp.techlab.exception.DuplicateCourseTitleException;
import pe.edu.utp.techlab.service.CourseService;
import pe.edu.utp.techlab.dto.CategorySummaryDto;

@WebMvcTest({ CourseViewController.class, PortalController.class })
class CourseViewControllerTests {

        @Autowired
        private MockMvc mvc;

        @MockitoBean
        private CourseService service;

        private CourseDto bootstrap;

        @BeforeEach
        void prepararDatos() {
                bootstrap = new CourseDto(2L, "Bootstrap", 16, 1L, "Front-end");
                given(service.buscarPorId(2L))
                                .willReturn(Optional.of(bootstrap));
                given(service.listarCategorias())
                                .willReturn(List.of(
                                                new CategoryDto(1L, "Front-end"),
                                                new CategoryDto(2L, "Back-end")));
        }

        @Test
        void resumenMuestraTotalesYAgrupacionPorCategoria() throws Exception {
                given(service.cantidad()).willReturn(3L);
                given(service.totalHoras()).willReturn(48);
                given(service.resumirPorCategoria()).willReturn(List.of(
                                new CategorySummaryDto("Back-end", 1L),
                                new CategorySummaryDto("Front-end", 2L)));

                mvc.perform(get("/cursos/resumen"))
                                .andExpect(status().isOk())
                                .andExpect(view().name("cursos/resumen"))
                                .andExpect(model().attribute("cantidadCursos", 3L))
                                .andExpect(model().attribute("totalHoras", 48))
                                .andExpect(model().attributeExists("resumenCategorias"))
                                .andExpect(content().string(containsString("Back-end")));
        }

        @Test
        void formularioNuevoTieneObjetoDeEntrada() throws Exception {
                mvc.perform(get("/cursos/nuevo"))
                                .andExpect(status().isOk())
                                .andExpect(view().name("cursos/formulario"))
                                .andExpect(model().attributeExists("form"))
                                .andExpect(model().attributeExists("categorias"))
                                .andExpect(model().attribute("tituloPagina", "Nuevo curso"))
                                .andExpect(content().string(
                                                containsString("Registrar curso")));
        }

        @Test
        void crearValidoAplicaPostRedirectGet() throws Exception {
                given(service.crear(any(CourseInputDto.class)))
                                .willReturn(new CourseDto(4L, "Java profesional", 24, 2L, "Back-end"));

                mvc.perform(post("/cursos")
                                .param("titulo", "Java profesional")
                                .param("horas", "24")
                                .param("categoriaId", "2"))
                                .andExpect(status().is3xxRedirection())
                                .andExpect(redirectedUrl("/cursos/4"))
                                .andExpect(flash().attribute(
                                                "mensaje",
                                                "Curso registrado correctamente"));
        }

        @Test
        void duplicadoRegresaAlFormularioConLosDatos() throws Exception {
                given(service.crear(any(CourseInputDto.class)))
                                .willThrow(new DuplicateCourseTitleException("Bootstrap"));

                mvc.perform(post("/cursos")
                                .param("titulo", "Bootstrap")
                                .param("horas", "18")
                                .param("categoriaId", "1"))
                                .andExpect(status().isOk())
                                .andExpect(view().name("cursos/formulario"))
                                .andExpect(model().attributeExists("form"))
                                .andExpect(model().attributeExists("categorias"))
                                .andExpect(model().attributeHasFieldErrors("form", "titulo"));
        }

        @Test
        void editarCargaDatosYEliminarRedirige() throws Exception {
                mvc.perform(get("/cursos/2/editar"))
                                .andExpect(status().isOk())
                                .andExpect(model().attribute("cursoId", 2L))
                                .andExpect(model().attribute("tituloPagina", "Editar curso"))
                                .andExpect(model().attributeExists("categorias"));

                willDoNothing().given(service).eliminar(2L);

                mvc.perform(post("/cursos/2/eliminar"))
                                .andExpect(status().is3xxRedirection())
                                .andExpect(redirectedUrl("/cursos"))
                                .andExpect(flash().attribute(
                                                "mensaje",
                                                "Curso eliminado correctamente"));
        }
}
