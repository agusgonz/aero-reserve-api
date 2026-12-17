package io.github.agusgonz.aeroreserve.controllers;

import io.github.agusgonz.aeroreserve.dto.AerolineaDTO;
import io.github.agusgonz.aeroreserve.dto.AerolineaRequest;
import io.github.agusgonz.aeroreserve.services.AerolineaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/aerolineas")
@Tag(name = "Airlines", description = "Airline catalog management")
public class AerolineaController {

    private final AerolineaService servicio;

    public AerolineaController(AerolineaService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "List all airlines")
    public ResponseEntity<List<AerolineaDTO>> getAll() {
        return ResponseEntity.ok(servicio.findAllDtos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an airline by id")
    public ResponseEntity<AerolineaDTO> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(servicio.findDtoById(id));
    }

    @PostMapping
    @Operation(summary = "Create a new airline")
    public ResponseEntity<AerolineaDTO> create(@Valid @RequestBody AerolineaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing airline")
    public ResponseEntity<AerolineaDTO> update(@PathVariable Long id, @Valid @RequestBody AerolineaRequest request) {
        return ResponseEntity.ok(servicio.updateFromRequest(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an airline")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        servicio.delete(id);
        return ResponseEntity.noContent().build();
    }
}
