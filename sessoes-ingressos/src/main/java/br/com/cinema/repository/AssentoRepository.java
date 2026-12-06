package br.com.cinema.repository;

import br.com.cinema.entity.Assento;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

import jakarta.persistence.LockModeType;

// Responsavel pelo acesso aos dados dos assentos
@ApplicationScoped
public class AssentoRepository implements PanacheRepository<Assento> {

    // Lista os assentos pertencentes a uma sessao
    public List<Assento> listarPorSessao(Long sessaoId) {
        return list("sessao.id", sessaoId);
    }

    // Busca um assento pelo ID dentro de uma sessao
    public Assento buscarPorSessao(Long assentoId, Long sessaoId) {
        return find("id = ?1 and sessao.id = ?2",
                assentoId, sessaoId).firstResult();
    }


    // Busca um assento bloqueando sua utilizacao por outras transacoes
    public Assento buscarPorIdComBloqueio(Long id) {
    return findById(id, LockModeType.PESSIMISTIC_WRITE);
}
}

