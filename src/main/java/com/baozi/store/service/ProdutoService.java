package com.baozi.store.service;

import com.baozi.store.dto.ProdutoRequest;
import com.baozi.store.dto.ProdutoResponse;
import com.baozi.store.exception.RecursoNaoEncontradoException;
import com.baozi.store.exception.RegraDeNegocioException;
import com.baozi.store.model.Produto;
import com.baozi.store.repository.PedidoRepository;
import com.baozi.store.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProdutoService {

    private final ProdutoRepository repository;
    private final PedidoRepository pedidoRepository;

    public ProdutoService(ProdutoRepository repository, PedidoRepository pedidoRepository) {
        this.repository = repository;
        this.pedidoRepository = pedidoRepository;
    }

    public ProdutoResponse criar(ProdutoRequest request) {
        Produto produto = new Produto();
        preencher(produto, request);
        return ProdutoResponse.from(repository.save(produto));
    }

    @Transactional(readOnly = true)
    public ProdutoResponse buscarPorId(Long id) {
        return ProdutoResponse.from(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponse> listar() {
        return repository.findAll().stream().map(ProdutoResponse::from).toList();
    }

    public ProdutoResponse atualizar(Long id, ProdutoRequest request) {
        Produto produto = buscar(id);
        preencher(produto, request);
        return ProdutoResponse.from(produto);
    }

    public void apagar(Long id) {
        Produto produto = buscar(id);
        if (pedidoRepository.existsByProdutoId(id)) {
            throw new RegraDeNegocioException("Produto possui pedidos e não pode ser apagado");
        }
        repository.delete(produto);
    }

    Produto buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto", id));
    }

    private void preencher(Produto produto, ProdutoRequest request) {
        produto.setNome(request.nome());
        produto.setPreco(request.preco());
        produto.setEstoque(request.estoque());
    }
}
