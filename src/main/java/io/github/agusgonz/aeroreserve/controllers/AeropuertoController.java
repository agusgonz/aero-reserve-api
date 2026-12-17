package io.github.agusgonz.aeroreserve.controllers;

import io.github.agusgonz.aeroreserve.dto.AeropuertoDTO;
import io.github.agusgonz.aeroreserve.dto.AeropuertoRequest;
import io.github.agusgonz.aeroreserve.services.AeropuertoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/aeropuertos")
@Tag(name = "Airports", description = "Airport and stopover hub management")
public class AeropuertoController {

    private final AeropuertoService servicio;

    public AeropuertoController(AeropuertoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "List all airports")
    public ResponseEntity<List<AeropuertoDTO>> getAll() {
        return ResponseEntity.ok(servicio.findAllDtos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an airport by id")
    public ResponseEntity<AeropuertoDTO> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(servicio.findDtoById(id));
    }

    @PostMapping
    @Operation(summary = "Create a new airport")
    public ResponseEntity<AeropuertoDTO> create(@Valid @RequestBody AeropuertoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing airport")
    public ResponseEntity<AeropuertoDTO> update(@PathVariable Long id, @Valid @RequestBody AeropuertoRequest request) {
        return ResponseEntity.ok(servicio.updateFromRequest(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an airport")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        servicio.delete(id);
        return ResponseEntity.noContent().build();
    }
}
