package io.github.agusgonz.aeroreserve.controllers;

import io.github.agusgonz.aeroreserve.dto.VueloDTO;
import io.github.agusgonz.aeroreserve.dto.VueloRequest;
import io.github.agusgonz.aeroreserve.services.VueloService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/vuelos")
@Tag(name = "Flights", description = "Flight schedules, stopovers, and fare tiers")
public class VueloController {

    private final VueloService servicio;

    public VueloController(VueloService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "List all scheduled flights")
    public ResponseEntity<List<VueloDTO>> getAll() {
        return ResponseEntity.ok(servicio.findAllDtos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a flight by id")
    public ResponseEntity<VueloDTO> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(servicio.findDtoById(id));
    }

    @PostMapping
    @Operation(summary = "Create a new scheduled flight")
    public ResponseEntity<VueloDTO> create(@Valid @RequestBody VueloRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing flight")
    public ResponseEntity<VueloDTO> update(@PathVariable Long id, @Valid @RequestBody VueloRequest request) {
        return ResponseEntity.ok(servicio.updateFromRequest(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a flight")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        servicio.delete(id);
        return ResponseEntity.noContent().build();
    }
}
