package br.com.cinema.repository;

import br.com.cinema.entity.Sessao;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

// Responsavel pelo acesso aos dados das sessoes no PostgreSQL
@ApplicationScoped
public class SessaoRepository implements PanacheRepository<Sessao> {

}
