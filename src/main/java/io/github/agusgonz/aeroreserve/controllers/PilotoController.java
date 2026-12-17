package io.github.agusgonz.aeroreserve.controllers;

import io.github.agusgonz.aeroreserve.dto.PilotoDTO;
import io.github.agusgonz.aeroreserve.dto.PilotoRequest;
import io.github.agusgonz.aeroreserve.services.PilotoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/pilotos")
@Tag(name = "Pilots", description = "Flight crew pilot management")
public class PilotoController {

    private final PilotoService servicio;

    public PilotoController(PilotoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "List all pilots")
    public ResponseEntity<List<PilotoDTO>> getAll() {
        return ResponseEntity.ok(servicio.findAllDtos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a pilot by id")
    public ResponseEntity<PilotoDTO> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(servicio.findDtoById(id));
    }

    @PostMapping
    @Operation(summary = "Register a new pilot")
    public ResponseEntity<PilotoDTO> create(@Valid @RequestBody PilotoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing pilot")
    public ResponseEntity<PilotoDTO> update(@PathVariable Long id, @Valid @RequestBody PilotoRequest request) {
        return ResponseEntity.ok(servicio.updateFromRequest(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a pilot")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        servicio.delete(id);
        return ResponseEntity.noContent().build();
    }
}
