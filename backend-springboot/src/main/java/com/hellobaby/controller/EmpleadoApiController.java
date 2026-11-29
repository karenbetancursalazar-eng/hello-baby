package com.hellobaby.controller;

import com.hellobaby.model.Empleado;
import com.hellobaby.service.EmpleadoService;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Servicios web REST del módulo Empleados de Hello Baby.
 *
 * <p>Expone operaciones JSON bajo el prefijo {@code /api/empleados} para
 * listar, consultar, registrar, actualizar y eliminar empleados. Las reglas
 * de validación se delegan a {@link EmpleadoService}; este controlador solo
 * traduce el resultado a códigos HTTP y mensajes uniformes.</p>
 */
@RestController
@RequestMapping("/api/empleados")
public class EmpleadoApiController {

    private final EmpleadoService empleadoService;

    /**
     * Crea el controlador con el servicio inyectado.
     *
     * @param empleadoService servicio del módulo Empleados
     */
    public EmpleadoApiController(EmpleadoService empleadoService) {
        this.empleadoService = empleadoService;
    }

    /**
     * Lista los empleados. Opcionalmente filtra por el área indicada.
     *
     * @param tipo área solicitada: {@code peluqueria} o {@code barberia}
     * @return {@code 200} con la lista de empleados
     */
    @GetMapping
    public ResponseEntity<?> listar(@RequestParam(required = false) String tipo) {
        List<Empleado> empleados = empleadoService.listarEmpleados();
        if (tipo != null && !tipo.isBlank()) {
            String filtro = tipo.trim();
             empleados = empleados.stream()
                .filter(empleado -> filtro.equalsIgnoreCase(empleado.getTipo()))
                .toList();
        }
        return ResponseEntity.ok(empleados);
    }

    /**
     * Busca un empleado por su identificador.
     *
     * @param id identificador del empleado
     * @return {@code 200} con el empleado, {@code 404} si no existe
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> buscar(@PathVariable long id) {
        try {
            Optional<Empleado> encontrado = empleadoService.buscarEmpleado(id);
            if (encontrado.isPresent()) {
                return ResponseEntity.ok(encontrado.get());
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(mensajeError("Empleado no encontrado."));
        } catch (IllegalArgumentException excepcion) {
            return ResponseEntity.badRequest().body(mensajeError(excepcion.getMessage()));
        }
    }

    /**
     * Registra un empleado nuevo con los datos recibidos en JSON.
     *
     * @param empleado datos del empleado a crear
     * @return {@code 201} con el empleado creado, {@code 400} si falla la validación
     */
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Empleado empleado) {
        try {
            // El identificador lo asigna la base de datos, no el cliente.
            empleado.setId(0L);
            Empleado guardado = empleadoService.registrarEmpleado(empleado);
            return ResponseEntity.created(URI.create("/api/empleados/" + guardado.getId()))
                .body(guardado);
        } catch (IllegalArgumentException excepcion) {
            return ResponseEntity.badRequest().body(mensajeError(excepcion.getMessage()));
        }
    }

    /**
     * Actualiza los datos de un empleado existente.
     *
     * @param id identificador tomado de la URL
     * @param empleado datos nuevos recibidos en JSON
     * @return {@code 200} con el empleado actualizado, {@code 404} si no existe
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable long id,
                                        @RequestBody Empleado empleado) {
        try {
            empleado.setId(id);
            if (!empleadoService.actualizarEmpleado(empleado)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(mensajeError("Empleado no encontrado."));
            }
            Optional<Empleado> actualizado = empleadoService.buscarEmpleado(id);
            return ResponseEntity.ok(actualizado.orElse(empleado));
        } catch (IllegalArgumentException excepcion) {
            return ResponseEntity.badRequest().body(mensajeError(excepcion.getMessage()));
        }
    }

    /**
     * Elimina un empleado y sus citas asociadas.
     *
     * @param id identificador del empleado
     * @return {@code 204} si se elimina, {@code 404} si no existe
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable long id) {
        try {
            if (!empleadoService.eliminarEmpleado(id)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(mensajeError("Empleado no encontrado."));
            }
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException excepcion) {
            return ResponseEntity.badRequest().body(mensajeError(excepcion.getMessage()));
        }
    }

    /** Construye el cuerpo de error uniforme usado por todos los servicios. */
    private static Map<String, String> mensajeError(String mensaje) {
        String contenido = mensaje == null || mensaje.isBlank()
            ? "No se pudo completar la operación." : mensaje;
        return Map.of("mensaje", contenido);
    }
}
