package com.baozi.store.service;

import com.baozi.store.dto.ClienteRequest;
import com.baozi.store.dto.ClienteResponse;
import com.baozi.store.exception.RecursoNaoEncontradoException;
import com.baozi.store.exception.RegraDeNegocioException;
import com.baozi.store.model.Cliente;
import com.baozi.store.repository.ClienteRepository;
import com.baozi.store.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class ClienteService {

    private final ClienteRepository repository;
    private final PedidoRepository pedidoRepository;

    public ClienteService(ClienteRepository repository, PedidoRepository pedidoRepository) {
        this.repository = repository;
        this.pedidoRepository = pedidoRepository;
    }

    public ClienteResponse criar(ClienteRequest request) {
        Cliente cliente = new Cliente();
        cliente.setNome(request.nome());
        cliente.setClienteDesde(request.clienteDesde() != null ? request.clienteDesde() : LocalDate.now());
        return ClienteResponse.from(repository.save(cliente));
    }

    @Transactional(readOnly = true)
    public ClienteResponse buscarPorId(Long id) {
        return ClienteResponse.from(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return repository.findAll().stream().map(ClienteResponse::from).toList();
    }

    public ClienteResponse atualizar(Long id, ClienteRequest request) {
        Cliente cliente = buscar(id);
        cliente.setNome(request.nome());
        if (request.clienteDesde() != null) {
            cliente.setClienteDesde(request.clienteDesde());
        }
        return ClienteResponse.from(cliente);
    }

    public void apagar(Long id) {
        Cliente cliente = buscar(id);
        if (pedidoRepository.existsByClienteId(id)) {
            throw new RegraDeNegocioException("Cliente possui pedidos e não pode ser apagado");
        }
        repository.delete(cliente);
    }

    Cliente buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", id));
    }
}
