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

import com.example.demo.model.Department;
import com.example.demo.model.Producto;
import com.example.demo.repo.categoriaRepo;
import com.example.demo.repo.productoRepo;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "Categorías", description = "Administrar categorías y su relación con productos")
public class CategoriaController {

    @Autowired
    categoriaRepo repo;

    @Autowired
    productoRepo repoProducto;

    @GetMapping("categorias")
    @Operation(summary = "Listar todas las categorías")
    @ApiResponse(responseCode = "200", description = "Lista de categorías obtenida correctamente")
    public ResponseEntity<List<Department>> findAllcategoria() {
        return ResponseEntity.ok(this.repo.findAll());
    }

    @PostMapping("categoria")
    @Operation(summary = "Crear una nueva categoría")
    @ApiResponse(responseCode = "201", description = "Categoría creada correctamente")
    public ResponseEntity<Department> addcategoria(@RequestBody Department categoria) {
        Department saved = repo.save(categoria);
        URI location = URI.create("/categoria/" + saved.getId());
        return ResponseEntity.created(location).body(saved);
    }

    @PostMapping("addProductoCategoria/{productId}/{categoriaId}")
    @Operation(summary = "Asociar un producto existente a una categoría existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Relación creada correctamente"),
        @ApiResponse(responseCode = "404", description = "No se encontró el producto o la categoría")
    })
    public ResponseEntity<Department> addcategoria(@PathVariable String productId, @PathVariable String categoriaId) {
        Optional<Producto> p = repoProducto.findById(productId);
        Optional<Department> d = repo.findById(categoriaId);
        if (d.isEmpty() || p.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        d.get().getProductos().add(p.get());
        return ResponseEntity.ok(repo.save(d.get()));
    }

    @GetMapping("categoria/producto/{productId}")
    @Operation(summary = "Listar categorías asociadas a un producto")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Categorías del producto obtenidas correctamente"),
        @ApiResponse(responseCode = "404", description = "No se encontró el producto")
    })
    public ResponseEntity<Set<Department>> getDepartmentsByProduct(@PathVariable String productId) {
        Optional<Producto> p = repoProducto.findById(productId);
        if (p.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(p.get().getDeparments());
    }

    @GetMapping("categoria/{id}")
    @Operation(summary = "Buscar una categoría por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Categoría encontrada"),
        @ApiResponse(responseCode = "404", description = "No se encontró la categoría")
    })
    public ResponseEntity<Department> getById(@PathVariable String id) {
        Optional<Department> result = repo.findById(id);
        if (result.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(result.get());
    }

    @PutMapping("categoria/{id}")
    @Operation(summary = "Actualizar una categoría existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Categoría actualizada correctamente"),
        @ApiResponse(responseCode = "404", description = "No se encontró la categoría a actualizar")
    })
    public ResponseEntity<Department> putDepartment(@PathVariable String id, @RequestBody Department categoria) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        categoria.setId(id);
        return ResponseEntity.ok(repo.save(categoria));
    }

    @DeleteMapping("categoria/{id}")
    @Operation(summary = "Eliminar una categoría por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Categoría eliminada correctamente"),
        @ApiResponse(responseCode = "404", description = "No se encontró la categoría a eliminar")
    })
    public ResponseEntity<Void> deleteDeparment(@PathVariable String id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
