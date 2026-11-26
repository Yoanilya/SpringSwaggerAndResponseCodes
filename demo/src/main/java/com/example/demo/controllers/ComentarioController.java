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

import com.example.demo.model.Comment;
import com.example.demo.model.Producto;
import com.example.demo.repo.comentarioRepo;
import com.example.demo.repo.productoRepo;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "Comentarios", description = "Administrar comentarios de productos")
public class ComentarioController {

    @Autowired
    comentarioRepo repo;

    @Autowired
    productoRepo repoProducto;

    @GetMapping("comentarios")
    @Operation(summary = "Listar todos los comentarios")
    @ApiResponse(responseCode = "200", description = "Lista de comentarios obtenida correctamente")
    public ResponseEntity<List<Comment>> findAllcomentarios() {
        return ResponseEntity.ok(this.repo.findAll());
    }

    @PostMapping("comentario")
    @Operation(summary = "Crear un comentario")
    @ApiResponse(responseCode = "201", description = "Comentario creado correctamente")
    public ResponseEntity<Comment> addcomentario(@RequestBody Comment comentario) {
        Comment saved = repo.save(comentario);
        URI location = URI.create("/comentario/" + saved.getId());
        return ResponseEntity.created(location).body(saved);
    }

    @PostMapping("comentario/{productId}")
    @Operation(summary = "Crear un comentario asociado a un producto")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Comentario creado y asociado al producto"),
        @ApiResponse(responseCode = "404", description = "No se encontró el producto")
    })
    public ResponseEntity<Comment> addcomentario(@RequestBody Comment comentario, @PathVariable String productId) {
        Optional<Producto> p = repoProducto.findById(productId);
        if (p.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        comentario.setProducto(p.get());
        Comment saved = repo.save(comentario);
        URI location = URI.create("/comentario/" + saved.getId());
        return ResponseEntity.created(location).body(saved);
    }

    @GetMapping("comentarios/{productId}")
    @Operation(summary = "Listar comentarios de un producto")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Comentarios del producto obtenidos correctamente"),
        @ApiResponse(responseCode = "404", description = "No se encontró el producto")
    })
    public ResponseEntity<Set<Comment>> getCommentsByProduct(@PathVariable String productId) {
        Optional<Producto> p = repoProducto.findById(productId);
        if (p.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(p.get().getComentarios());
    }

    @GetMapping("comentario/{id}")
    @Operation(summary = "Buscar un comentario por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Comentario encontrado"),
        @ApiResponse(responseCode = "404", description = "No se encontró el comentario")
    })
    public ResponseEntity<Comment> getById(@PathVariable String id) {
        Optional<Comment> result = repo.findById(id);
        if (result.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(result.get());
    }

    @PutMapping("comentario/{id}")
    @Operation(summary = "Actualizar un comentario existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Comentario actualizado correctamente"),
        @ApiResponse(responseCode = "404", description = "No se encontró el comentario a actualizar")
    })
    public ResponseEntity<Comment> putusuari(@PathVariable String id, @RequestBody Comment comentario) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        comentario.setId(id);
        return ResponseEntity.ok(repo.save(comentario));
    }

    @DeleteMapping("comentario/{id}")
    @Operation(summary = "Eliminar un comentario por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Comentario eliminado correctamente"),
        @ApiResponse(responseCode = "404", description = "No se encontró el comentario a eliminar")
    })
    public ResponseEntity<Void> deleteMailbox(@PathVariable String id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
