package com.hellobaby.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.hellobaby.model.Empleado;
import com.hellobaby.service.EmpleadoService;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Pruebas de los servicios web REST del módulo Empleados con MockMvc. */
@WebMvcTest(EmpleadoApiController.class)
class EmpleadoApiControllerTest {

    private static final String JSON_EMPLEADO =
        "{\"nombres\":\"Karen\",\"apellidos\":\"Salazar\",\"cedula\":\"1234567890\","
        + "\"correo\":\"karen@hellobaby.com\",\"whatsapp\":\"3001234567\","
        + "\"rol\":\"Estilista\",\"tipo\":\"peluqueria\","
        + "\"fechaNacimiento\":\"2000-01-01\",\"activo\":true}";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmpleadoService empleadoService;

    /** Construye un empleado de prueba con identificador. */
    private static Empleado empleadoDePrueba() {
        Empleado empleado = new Empleado("Karen", "Salazar", "1234567890",
            "karen@hellobaby.com", "3001234567", "Estilista", "peluqueria",
            LocalDate.of(2000, 1, 1));
        empleado.setId(1L);
        return empleado;
    }

    /** La consulta general devuelve la lista completa. */
    @Test
    @DisplayName("GET /api/empleados responde 200 con la lista")
    void listarResponde200() throws Exception {
        when(empleadoService.listarEmpleados()).thenReturn(List.of(empleadoDePrueba()));

        mockMvc.perform(get("/api/empleados"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].nombres").value("Karen"));

        verify(empleadoService).listarEmpleados();
    }

    /** El filtro por área permite consultar solo una sección del negocio. */
    @Test
    @DisplayName("GET /api/empleados?tipo=peluqueria filtra la lista")
    void listarFiltraPorTipo() throws Exception {
        when(empleadoService.listarEmpleados()).thenReturn(List.of(empleadoDePrueba()));

        mockMvc.perform(get("/api/empleados").param("tipo", "peluqueria"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].tipo").value("peluqueria"));

        mockMvc.perform(get("/api/empleados").param("tipo", "barberia"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(0));
    }

    /** La consulta por id existente devuelve el empleado. */
    @Test
    @DisplayName("GET /api/empleados/{id} responde 200 si existe")
    void buscarResponde200() throws Exception {
        when(empleadoService.buscarEmpleado(1L)).thenReturn(Optional.of(empleadoDePrueba()));

        mockMvc.perform(get("/api/empleados/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.correo").value("karen@hellobaby.com"));
    }

    /** Un id inexistente responde 404 con mensaje uniforme. */
    @Test
    @DisplayName("GET /api/empleados/{id} responde 404 si no existe")
    void buscarResponde404() throws Exception {
        when(empleadoService.buscarEmpleado(7L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/empleados/7"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.mensaje").value("Empleado no encontrado."));
    }

    /** El registro correcto responde 201 e incluye la cabecera Location. */
    @Test
    @DisplayName("POST /api/empleados responde 201")
    void crearResponde201() throws Exception {
        when(empleadoService.registrarEmpleado(any(Empleado.class)))
            .thenAnswer(invocacion -> {
                Empleado guardado = invocacion.getArgument(0);
                guardado.setId(9L);
                return guardado;
            });

        mockMvc.perform(post("/api/empleados")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_EMPLEADO))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/api/empleados/9"))
            .andExpect(jsonPath("$.id").value(9))
            .andExpect(jsonPath("$.nombres").value("Karen"));

        verify(empleadoService).registrarEmpleado(any(Empleado.class));
    }

    /** Los errores de validación del servicio se traducen a 400. */
    @Test
    @DisplayName("POST /api/empleados responde 400 con datos inválidos")
    void crearResponde400() throws Exception {
        when(empleadoService.registrarEmpleado(any(Empleado.class)))
            .thenThrow(new IllegalArgumentException("El campo Nombres es obligatorio."));

        mockMvc.perform(post("/api/empleados")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"cedula\":\"1234567890\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.mensaje").value("El campo Nombres es obligatorio."));
    }

    /** La actualización correcta devuelve el empleado modificado. */
    @Test
    @DisplayName("PUT /api/empleados/{id} responde 200")
    void actualizarResponde200() throws Exception {
        when(empleadoService.actualizarEmpleado(any(Empleado.class))).thenReturn(true);
        when(empleadoService.buscarEmpleado(1L)).thenReturn(Optional.of(empleadoDePrueba()));

        mockMvc.perform(put("/api/empleados/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_EMPLEADO))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1));
    }

    /** Actualizar un id inexistente responde 404. */
    @Test
    @DisplayName("PUT /api/empleados/{id} responde 404 si no existe")
    void actualizarResponde404() throws Exception {
        when(empleadoService.actualizarEmpleado(any(Empleado.class))).thenReturn(false);

        mockMvc.perform(put("/api/empleados/8")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_EMPLEADO))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.mensaje").value("Empleado no encontrado."));
    }

    /** La eliminación correcta responde 204 sin cuerpo. */
    @Test
    @DisplayName("DELETE /api/empleados/{id} responde 204")
    void eliminarResponde204() throws Exception {
        when(empleadoService.eliminarEmpleado(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/empleados/1"))
            .andExpect(status().isNoContent());

        verify(empleadoService).eliminarEmpleado(1L);
    }

    /** Eliminar un id inexistente responde 404. */
    @Test
    @DisplayName("DELETE /api/empleados/{id} responde 404 si no existe")
    void eliminarResponde404() throws Exception {
        when(empleadoService.eliminarEmpleado(9L)).thenReturn(false);

        mockMvc.perform(delete("/api/empleados/9"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.mensaje").value("Empleado no encontrado."));
    }
}
