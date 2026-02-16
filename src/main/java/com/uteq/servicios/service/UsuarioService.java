package com.uteq.servicios.service;

import com.uteq.servicios.dto.UsuarioRequest;
import com.uteq.servicios.model.Usuario;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class UsuarioService {

    private final Map<Long, Usuario> data = new LinkedHashMap<>();
    private final AtomicLong seq = new AtomicLong(0);

    public List<Usuario> listar() {
        return new ArrayList<>(data.values());
    }

    public Usuario obtener(Long id) {
        Usuario u = data.get(id);
        if (u == null) throw new NoSuchElementException("Usuario no encontrado");
        return u;
    }

    public Usuario crear(UsuarioRequest req) {
        long id = seq.incrementAndGet();
        Usuario u = new Usuario(id, req.getNombre(), req.getEmail());
        data.put(id, u);
        return u;
    }

    public Usuario actualizar(Long id, UsuarioRequest req) {
        Usuario actual = obtener(id);
        actual.setNombre(req.getNombre());
        actual.setEmail(req.getEmail());
        return actual;
    }

    public void eliminar(Long id) {
        if (data.remove(id) == null) throw new NoSuchElementException("Usuario no encontrado");
    }
}
