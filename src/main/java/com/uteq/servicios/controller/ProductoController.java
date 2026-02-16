package com.uteq.servicios.controller;

import com.uteq.servicios.model.Producto;
import com.uteq.servicios.service.FirebaseService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/api/firebase/productos")
public class ProductoController {

    private final FirebaseService firebaseService;

    public ProductoController(FirebaseService firebaseService) {
        this.firebaseService = firebaseService;
    }

    @PostMapping
    public ResponseEntity<Producto> createProducto(@RequestBody Producto producto) throws Exception {
        return ResponseEntity.status(HttpStatus.CREATED).body(firebaseService.createProducto(producto));
    }

    @GetMapping
    public List<Producto> getAllProductos() throws ExecutionException, InterruptedException {
        return firebaseService.getAllProductos().get();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Producto> getProducto(@PathVariable String id) throws ExecutionException, InterruptedException {
        Producto producto = firebaseService.getProducto(id).get();
        if (producto != null) {
            return ResponseEntity.ok(producto);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Producto> updateProducto(@PathVariable String id, @RequestBody Producto producto) throws Exception {
         Producto updatedProducto = firebaseService.updateProducto(id, producto);
         return ResponseEntity.ok(updatedProducto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProducto(@PathVariable String id) throws Exception {
        firebaseService.deleteProducto(id);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String, String> handleException(Exception ex) {
        return Map.of("error", ex.getMessage());
    }
}
