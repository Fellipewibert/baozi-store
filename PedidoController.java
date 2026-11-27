package com.baozi.baozi_store.controller;

import java.util.List;
import java.util.Objects;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.baozi.baozi_store.model.Cliente;
import com.baozi.baozi_store.model.Pedido;
import com.baozi.baozi_store.model.Produto;
import com.baozi.baozi_store.repository.ClienteRepository;
import com.baozi.baozi_store.repository.PedidoRepository;
import com.baozi.baozi_store.repository.ProdutoRepository;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;

    public PedidoController(PedidoRepository pedidoRepository,
                            ClienteRepository clienteRepository,
                            ProdutoRepository produtoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.produtoRepository = produtoRepository;
    }

    @GetMapping
    public List<Pedido> listar() {
        return pedidoRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pedido> buscarPorId(@PathVariable Long id) {
        return pedidoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Pedido> criar(@RequestBody Pedido pedido) {
        if (pedido.getCliente() == null || pedido.getCliente().getId() == null ||
            pedido.getProduto() == null || pedido.getProduto().getId() == null) {
            return ResponseEntity.badRequest().build();
        }

        Cliente cliente = clienteRepository.findById(pedido.getCliente().getId()).orElse(null);
        Produto produto = produtoRepository.findById(pedido.getProduto().getId()).orElse(null);

        if (cliente == null || produto == null) {
            return ResponseEntity.notFound().build();
        }

        pedido.setCliente(cliente);
        pedido.setProduto(produto);

        Integer qtdInformada = pedido.getQuantidade();
        int qtd = (qtdInformada != null && qtdInformada.compareTo(0) > 0)
                ? qtdInformada
                : 1;
        pedido.setQuantidade(qtd);

        Double preco = produto.getPreco();
        if (preco != null) {
            pedido.setValorTotal(preco * qtd);
        }

        return ResponseEntity.ok(Objects.requireNonNull(pedidoRepository.save(pedido)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        if (!pedidoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        pedidoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}