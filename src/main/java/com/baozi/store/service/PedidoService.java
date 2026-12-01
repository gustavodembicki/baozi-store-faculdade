package com.baozi.store.service;

import com.baozi.store.dto.PedidoRequest;
import com.baozi.store.dto.PedidoResponse;
import com.baozi.store.exception.RecursoNaoEncontradoException;
import com.baozi.store.exception.RegraDeNegocioException;
import com.baozi.store.model.Pedido;
import com.baozi.store.model.Produto;
import com.baozi.store.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PedidoService {

    private final PedidoRepository repository;
    private final ClienteService clienteService;
    private final ProdutoService produtoService;

    public PedidoService(PedidoRepository repository, ClienteService clienteService, ProdutoService produtoService) {
        this.repository = repository;
        this.clienteService = clienteService;
        this.produtoService = produtoService;
    }

    public PedidoResponse criar(PedidoRequest request) {
        Pedido pedido = new Pedido();
        preencher(pedido, request);
        return PedidoResponse.from(repository.save(pedido));
    }

    @Transactional(readOnly = true)
    public PedidoResponse buscarPorId(Long id) {
        return PedidoResponse.from(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listar() {
        return repository.findAll().stream().map(PedidoResponse::from).toList();
    }

    public PedidoResponse atualizar(Long id, PedidoRequest request) {
        Pedido pedido = buscar(id);
        preencher(pedido, request);
        return PedidoResponse.from(pedido);
    }

    public void apagar(Long id) {
        repository.delete(buscar(id));
    }

    private Pedido buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido", id));
    }

    private void preencher(Pedido pedido, PedidoRequest request) {
        pedido.setCliente(clienteService.buscar(request.clienteId()));
        Produto produto = produtoService.buscar(request.produtoId());
        if (!Boolean.TRUE.equals(produto.getEstoque())) {
            throw new RegraDeNegocioException("Produto sem estoque: " + produto.getNome());
        }
        pedido.setProduto(produto);
        pedido.setQuantidade(request.quantidade());
    }
}
