package br.com.cinema.service;

import br.com.cinema.entity.Assento;
import br.com.cinema.repository.AssentoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;

// Responsavel pelas consultas de assentos
@ApplicationScoped
public class AssentoService {

    // Injeta o repositorio de assentos
    @Inject
    AssentoRepository assentoRepository;

    // Injeta o servico de sessoes
    @Inject
    SessaoService sessaoService;

    // Lista os assentos de uma determinada sessao
    public List<Assento> listarPorSessao(Long sessaoId) {

        // Verifica se a sessao existe antes da consulta
        sessaoService.buscarPorId(sessaoId);

        // Retorna os assentos ordenados pela identificacao
        return assentoRepository.list(
                "sessao.id = ?1 order by identificacao",
                sessaoId);
    }
}
