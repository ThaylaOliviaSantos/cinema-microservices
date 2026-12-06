package br.com.cinema.service;

import br.com.cinema.entity.Assento;
import br.com.cinema.entity.Ingresso;
import br.com.cinema.repository.AssentoRepository;
import br.com.cinema.repository.IngressoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import java.time.LocalDateTime;
import java.util.List;

// Responsavel pelas regras de negocio dos ingressos
@ApplicationScoped
public class IngressoService {

    // Injeta o repositorio de ingressos
    @Inject
    IngressoRepository ingressoRepository;

    // Injeta o repositorio de assentos
    @Inject
    AssentoRepository assentoRepository;

    // Busca um ingresso pelo identificador
    public Ingresso buscarPorId(Long id) {

        Ingresso ingresso = ingressoRepository.findById(id);

        // Retorna erro 404 caso o ingresso nao exista
        if (ingresso == null) {
            throw new NotFoundException(
                    "Ingresso nao encontrado.");
        }

        return ingresso;
    }

    // Consulta os ingressos pelo e-mail do cliente
    public List<Ingresso> buscarPorEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new BadRequestException(
                    "O e-mail deve ser informado.");
        }

        return ingressoRepository.list(
                "lower(emailCliente) = lower(?1)",
                email.trim());
    }

    // Realiza a compra direta de um ingresso
    @Transactional
    public Ingresso comprar(Long sessaoId, Long assentoId,
            String nomeCliente, String emailCliente) {

        // Verifica se os dados do cliente foram informados
        if (nomeCliente == null || nomeCliente.isBlank()
                || emailCliente == null || emailCliente.isBlank()) {

            throw new BadRequestException(
                    "Nome e e-mail sao obrigatorios.");
        }

        // Verifica se o assento foi informado
        if (assentoId == null) {
            throw new BadRequestException(
                    "O assento deve ser informado.");
        }

        // Busca o assento com bloqueio no banco de dados
        Assento assento =
                assentoRepository.buscarPorIdComBloqueio(assentoId);

        // Verifica se o assento pertence a sessao informada
        if (assento == null
                || !assento.sessao.id.equals(sessaoId)) {

            throw new NotFoundException(
                    "Assento nao encontrado nesta sessao.");
        }

        // Verifica a disponibilidade do assento
        if (!"DISPONIVEL".equals(assento.status)) {
            throw new WebApplicationException(
                    "Este assento nao esta disponivel.", 409);
        }

        // Marca o assento como ocupado
        assento.status = "OCUPADO";

        // Cria o ingresso com os dados da compra
        Ingresso ingresso = new Ingresso();

        ingresso.sessao = assento.sessao;
        ingresso.assento = assento;
        ingresso.nomeCliente = nomeCliente.trim();
        ingresso.emailCliente = emailCliente.trim();
        ingresso.valorPago = assento.sessao.valor;
        ingresso.status = "COMPRADO";
        ingresso.dataCompra = LocalDateTime.now();

        // Salva o ingresso no banco de dados
        ingressoRepository.persist(ingresso);

        return ingresso;
    }

    
        
}
