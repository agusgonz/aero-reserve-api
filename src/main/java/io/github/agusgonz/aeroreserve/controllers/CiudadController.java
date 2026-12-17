package io.github.agusgonz.aeroreserve.controllers;

import io.github.agusgonz.aeroreserve.dto.CiudadDTO;
import io.github.agusgonz.aeroreserve.dto.CiudadRequest;
import io.github.agusgonz.aeroreserve.services.CiudadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ciudades")
@Tag(name = "Cities", description = "Destination cities management")
public class CiudadController {

    private final CiudadService servicio;

    public CiudadController(CiudadService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "List all cities")
    public ResponseEntity<List<CiudadDTO>> getAll() {
        return ResponseEntity.ok(servicio.findAllDtos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a city by id")
    public ResponseEntity<CiudadDTO> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(servicio.findDtoById(id));
    }

    @PostMapping
    @Operation(summary = "Create a new city")
    public ResponseEntity<CiudadDTO> create(@Valid @RequestBody CiudadRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing city")
    public ResponseEntity<CiudadDTO> update(@PathVariable Long id, @Valid @RequestBody CiudadRequest request) {
        return ResponseEntity.ok(servicio.updateFromRequest(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a city")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        servicio.delete(id);
        return ResponseEntity.noContent().build();
    }
}
