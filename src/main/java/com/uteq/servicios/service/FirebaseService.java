package com.uteq.servicios.service;

import com.google.firebase.database.*;
import com.uteq.servicios.model.Producto;
import com.uteq.servicios.config.FirebaseProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
public class FirebaseService {

    private static final Logger logger = LoggerFactory.getLogger(FirebaseService.class);
    private final FirebaseDatabase firebaseDatabase;
    private final String rootNode;

    public FirebaseService(FirebaseDatabase firebaseDatabase, FirebaseProperties firebaseProperties) {
        this.firebaseDatabase = firebaseDatabase;
        this.rootNode = firebaseProperties.getRtdb().getRoot();
    }

    public Producto createProducto(Producto producto) throws Exception {
        logger.info("Intentando crear producto: {}", producto.getNombre());
        DatabaseReference dbRef = firebaseDatabase.getReference(rootNode).push();
        String id = dbRef.getKey();
        producto.setId(id);

        CompletableFuture<Void> future = new CompletableFuture<>();
        dbRef.setValue(producto, (error, ref) -> {
            if (error != null) {
                logger.error("Error al guardar en Firebase para el producto {}: {}", id, error.getMessage());
                future.completeExceptionally(new Exception("Error al guardar en Firebase: " + error.getMessage()));
            } else {
                logger.info("Producto {} guardado exitosamente en Firebase.", id);
                future.complete(null);
            }
        });

        try {
            future.get(10, TimeUnit.SECONDS); // Espera con timeout
        } catch (TimeoutException e) {
            logger.error("Timeout esperando la confirmación de Firebase para crear el producto.");
            throw new Exception("No se recibió respuesta de Firebase a tiempo.");
        }
        return producto;
    }

    public CompletableFuture<Producto> getProducto(String id) {
        logger.info("Obteniendo producto con ID: {}", id);
        DatabaseReference dbRef = firebaseDatabase.getReference(rootNode).child(id);
        CompletableFuture<Producto> future = new CompletableFuture<>();
        dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    logger.info("Producto {} encontrado.", id);
                    future.complete(snapshot.getValue(Producto.class));
                } else {
                    logger.warn("Producto {} no encontrado.", id);
                    future.complete(null);
                }
            }
            @Override
            public void onCancelled(DatabaseError error) {
                logger.error("Error al obtener producto {}: {}", id, error.getMessage());
                future.completeExceptionally(error.toException());
            }
        });
        return future;
    }

    public CompletableFuture<List<Producto>> getAllProductos() {
        logger.info("Obteniendo todos los productos.");
        DatabaseReference dbRef = firebaseDatabase.getReference(rootNode);
        CompletableFuture<List<Producto>> future = new CompletableFuture<>();
        dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<Producto> productos = new ArrayList<>();
                if (snapshot.exists()) {
                    for (DataSnapshot productSnapshot : snapshot.getChildren()) {
                        productos.add(productSnapshot.getValue(Producto.class));
                    }
                    logger.info("Se encontraron {} productos.", productos.size());
                } else {
                    logger.info("No se encontraron productos en el nodo '{}'.", rootNode);
                }
                future.complete(productos);
            }
            @Override
            public void onCancelled(DatabaseError error) {
                logger.error("Error al obtener todos los productos: {}", error.getMessage());
                future.completeExceptionally(error.toException());
            }
        });
        return future;
    }

    public Producto updateProducto(String id, Producto producto) throws Exception {
        logger.info("Intentando actualizar producto: {}", id);
        DatabaseReference dbRef = firebaseDatabase.getReference(rootNode).child(id);
        producto.setId(id); // Asegura que el ID sea el correcto

        CompletableFuture<Void> future = new CompletableFuture<>();
        dbRef.setValue(producto, (error, ref) -> {
            if (error != null) {
                logger.error("Error al actualizar en Firebase para el producto {}: {}", id, error.getMessage());
                future.completeExceptionally(new Exception("Error al actualizar en Firebase: " + error.getMessage()));
            } else {
                logger.info("Producto {} actualizado exitosamente en Firebase.", id);
                future.complete(null);
            }
        });
        try {
            future.get(10, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            logger.error("Timeout esperando la confirmación de Firebase para actualizar el producto.");
            throw new Exception("No se recibió respuesta de Firebase a tiempo.");
        }
        return producto;
    }

    public void deleteProducto(String id) throws Exception {
        logger.info("Intentando eliminar producto: {}", id);
        DatabaseReference dbRef = firebaseDatabase.getReference(rootNode).child(id);
        CompletableFuture<Void> future = new CompletableFuture<>();
        dbRef.removeValue((error, ref) -> {
            if (error != null) {
                logger.error("Error al eliminar en Firebase para el producto {}: {}", id, error.getMessage());
                future.completeExceptionally(new Exception("Error al eliminar en Firebase: " + error.getMessage()));
            } else {
                logger.info("Producto {} eliminado exitosamente de Firebase.", id);
                future.complete(null);
            }
        });
        try {
            future.get(10, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            logger.error("Timeout esperando la confirmación de Firebase para eliminar el producto.");
            throw new Exception("No se recibió respuesta de Firebase a tiempo.");
        }
    }
}
