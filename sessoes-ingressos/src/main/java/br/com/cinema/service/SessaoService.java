package br.com.cinema.service;

import br.com.cinema.entity.Sessao;
import br.com.cinema.entity.Assento;
import br.com.cinema.repository.SessaoRepository;
import br.com.cinema.repository.AssentoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import java.util.List;
import br.com.cinema.client.FilmeClient;

import org.eclipse.microprofile.faulttolerance.exceptions.CircuitBreakerOpenException;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.ServiceUnavailableException;
import jakarta.ws.rs.BadRequestException;

// Responsavel pelas regras de negocio das sessoes
@ApplicationScoped
public class SessaoService {

    // Injeta o repositorio de sessoes
    @Inject
    SessaoRepository sessaoRepository;

    // Injeta o repositorio de assentos
    @Inject
    AssentoRepository assentoRepository;

    // Injeta o cliente REST do catalogo de filmes
    @Inject
    @RestClient
    FilmeClient filmeClient;

    // Lista todas as sessoes cadastradas
    public List<Sessao> listar() {
        return sessaoRepository.listAll();
    }

    // Busca uma sessao pelo identificador
    public Sessao buscarPorId(Long id) {

        Sessao sessao = sessaoRepository.findById(id);

        // Verifica se a sessao existe
        if (sessao == null) {
            throw new NotFoundException(
                    "Sessao nao encontrada.");
        }

        return sessao;
    }

    // Lista as sessoes de um determinado filme
    public List<Sessao> listarPorFilme(Long filmeId) {
        return sessaoRepository.list("filmeId", filmeId);
    }


    // Cadastra uma sessao e gera seus assentos
    @Transactional
    public Sessao cadastrar(Sessao sessao, String token) {

        // Verifica se o filme existe no catalogo
        validarFilme(sessao.filmeId, token);

        // Garante que uma nova sessao seja criada
        sessao.id = null;

        // Salva a sessao no banco de dados
        sessaoRepository.persist(sessao);

        // Cria os assentos de acordo com a capacidade
        for (int i = 1; i <= sessao.capacidade; i++) {

            Assento assento = new Assento();

            // Associa o assento a sessao
            assento.sessao = sessao;

            // Gera a identificacao do assento
            assento.identificacao = String.format("A%03d", i);

            // Define o status inicial
            assento.status = "DISPONIVEL";

            // Salva o assento no banco de dados
            assentoRepository.persist(assento);
        }

        return sessao;
    }




    // Verifica se o filme existe no catalogo de filmes
    private void validarFilme(Long filmeId, String token) {

        // Realiza a consulta ao outro microservico
        try (Response resposta = filmeClient.buscarPorId(filmeId, token)) {

            // Verifica se o filme informado existe
            if (resposta.getStatus() == 404) {
                throw new BadRequestException(
                        "O filme informado nao existe no catalogo.");
            }

            // Trata respostas inesperadas do catalogo
            if (resposta.getStatus() != 200) {
                throw new ServiceUnavailableException(
                        "Nao foi possivel consultar o catalogo de filmes.");
            }

        } catch (ProcessingException e) {

            // Trata falhas de comunicacao entre os microservicos
            throw new ServiceUnavailableException(
                    "O catalogo de filmes esta indisponivel.");

        } catch (CircuitBreakerOpenException e) {

            // Trata chamadas bloqueadas pelo circuito aberto
            throw new ServiceUnavailableException(
                    "O catalogo de filmes esta temporariamente indisponivel.");
        }
    }


}
