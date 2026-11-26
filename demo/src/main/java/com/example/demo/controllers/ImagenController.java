package com.example.demo.controllers;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.Image;
import com.example.demo.model.Producto;
import com.example.demo.repo.imagenRepo;
import com.example.demo.repo.productoRepo;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "Imágenes", description = "Administrar imágenes de productos")
public class ImagenController {

    @Autowired
    imagenRepo repo;

    @Autowired
    productoRepo repoProducto;

    @GetMapping("imagenes")
    @Operation(summary = "Listar todas las imágenes")
    @ApiResponse(responseCode = "200", description = "Lista de imágenes obtenida correctamente")
    public ResponseEntity<List<Image>> findAllimagenes() {
        return ResponseEntity.ok(this.repo.findAll());
    }

    @PostMapping("imagen")
    @Operation(summary = "Crear una imagen")
    @ApiResponse(responseCode = "201", description = "Imagen creada correctamente")
    public ResponseEntity<Image> addimagen(@RequestBody Image imagen) {
        Image saved = repo.save(imagen);
        URI location = URI.create("/imagen/" + saved.getId());
        return ResponseEntity.created(location).body(saved);
    }

    @PostMapping("imagen/{productId}")
    @Operation(summary = "Crear una imagen asociada a un producto")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Imagen creada y asociada al producto"),
        @ApiResponse(responseCode = "404", description = "No se encontró el producto")
    })
    public ResponseEntity<Image> addimagen(@RequestBody Image imagen, @PathVariable String productId) {
        Optional<Producto> p = repoProducto.findById(productId);
        if (p.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        imagen.setProducto(p.get());
        Image saved = repo.save(imagen);
        URI location = URI.create("/imagen/" + saved.getId());
        return ResponseEntity.created(location).body(saved);
    }

    @GetMapping("imagenes/{productId}")
    @Operation(summary = "Listar imágenes de un producto")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Imágenes del producto obtenidas correctamente"),
        @ApiResponse(responseCode = "404", description = "No se encontró el producto")
    })
    public ResponseEntity<Set<Image>> getImagensByProduct(@PathVariable String productId) {
        Optional<Producto> p = repoProducto.findById(productId);
        if (p.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(p.get().getImagenes());
    }

    @GetMapping("imagen/{id}")
    @Operation(summary = "Buscar una imagen por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Imagen encontrada"),
        @ApiResponse(responseCode = "404", description = "No se encontró la imagen")
    })
    public ResponseEntity<Image> getById(@PathVariable String id) {
        Optional<Image> result = repo.findById(id);
        if (result.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(result.get());
    }

    @PutMapping("imagen/{id}")
    @Operation(summary = "Actualizar una imagen existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Imagen actualizada correctamente"),
        @ApiResponse(responseCode = "404", description = "No se encontró la imagen a actualizar")
    })
    public ResponseEntity<Image> putusuari(@PathVariable String id, @RequestBody Image imagen) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        imagen.setId(id);
        return ResponseEntity.ok(repo.save(imagen));
    }

    @DeleteMapping("imagen/{id}")
    @Operation(summary = "Eliminar una imagen por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Imagen eliminada correctamente"),
        @ApiResponse(responseCode = "404", description = "No se encontró la imagen a eliminar")
    })
    public ResponseEntity<Void> deleteMailbox(@PathVariable String id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
