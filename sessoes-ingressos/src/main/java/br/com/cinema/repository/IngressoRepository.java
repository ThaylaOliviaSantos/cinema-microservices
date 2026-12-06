
package br.com.cinema.repository;

import br.com.cinema.entity.Ingresso;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

// Responsavel pelo acesso aos dados dos ingressos no PostgreSQL
@ApplicationScoped
public class IngressoRepository implements PanacheRepository<Ingresso> {

}
