package com.magmasoft.vision;

import com.magmasoft.vision.modelo.Pedido;
import com.magmasoft.vision.persistencia.PedidoRepositorio;

import java.util.*;
import java.util.stream.Collectors;

/** Repositorio en memoria para probar las reglas de negocio sin base de datos. */
class PedidoRepositorioEnMemoria implements PedidoRepositorio {

    private final Map<Integer, Pedido> datos = new LinkedHashMap<>();
    private int siguiente = 1;

    @Override
    public int insertar(Pedido p) {
        p.setId(siguiente++);
        if (p.getEstado() == null) {
            p.setEstado(Pedido.Estado.EN_PROCESO);
        }
        datos.put(p.getId(), p);
        return p.getId();
    }

    @Override
    public List<Pedido> listarTodos() {
        return new ArrayList<>(datos.values());
    }

    @Override
    public Optional<Pedido> buscarPorId(int id) {
        return Optional.ofNullable(datos.get(id));
    }

    @Override
    public List<Pedido> buscarPorEstado(Pedido.Estado e) {
        return datos.values().stream().filter(p -> p.getEstado() == e).collect(Collectors.toList());
    }

    @Override
    public int contarPorEstado(Pedido.Estado e) {
        return buscarPorEstado(e).size();
    }

    @Override
    public boolean actualizar(Pedido p) {
        return datos.replace(p.getId(), p) != null;
    }

    @Override
    public boolean eliminar(int id) {
        return datos.remove(id) != null;
    }
}
