package br.com.cinema.resource;

import br.com.cinema.entity.Sessao;
import br.com.cinema.service.SessaoService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import br.com.cinema.entity.Assento;
import br.com.cinema.service.AssentoService;
import br.com.cinema.dto.IngressoRequest;
import br.com.cinema.entity.Ingresso;
import br.com.cinema.service.IngressoService;
import jakarta.annotation.security.RolesAllowed;
import org.eclipse.microprofile.jwt.JsonWebToken;
import jakarta.ws.rs.ForbiddenException;

// Disponibiliza os endpoints relacionados as sessoes
@Path("/sessoes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({"ADMIN", "USER"})
public class SessaoResource {

    // Injeta o servico responsavel pelas regras de negocio
    @Inject
    SessaoService sessaoService;

    // Injeta o servico responsavel pelas consultas de assentos
    @Inject
    AssentoService assentoService;
    // Injeta o servico responsavel pelas compras
    @Inject
    IngressoService ingressoService;
    
    // Injeta o token JWT do usuario autenticado
    @Inject
    JsonWebToken jwt;

    // Cadastra uma nova sessao
    @POST
    @RolesAllowed("ADMIN")
    public Response cadastrar(
            @NotNull @Valid Sessao sessao,
            @HeaderParam("Authorization") String token) {

        // Cadastra a sessao e gera seus assentos
        Sessao sessaoCadastrada =
                sessaoService.cadastrar(sessao, token);

        // Retorna o codigo HTTP 201 (Created)
        return Response.status(Response.Status.CREATED)
                .entity(sessaoCadastrada)
                .build();
    }

    // Lista todas as sessoes ou filtra pelo filme
    @GET
    public List<Sessao> listar(
            @QueryParam("filmeId") Long filmeId) {

        // Caso o ID do filme seja informado, aplica o filtro
        if (filmeId != null) {
            return sessaoService.listarPorFilme(filmeId);
        }

        // Caso contrario, retorna todas as sessoes
        return sessaoService.listar();
    }

    // Busca uma sessao pelo identificador
    @GET
    @Path("/{id}")
    public Sessao buscarPorId(@PathParam("id") Long id) {

        return sessaoService.buscarPorId(id);
    }


    // Lista os assentos de uma determinada sessao
    @GET
    @Path("/{id}/assentos")
    public List<Assento> listarAssentos(
            @PathParam("id") Long id) {

        // Consulta os assentos da sessao informada
        return assentoService.listarPorSessao(id);
    }

  

    // Realiza a compra de um ingresso da sessao
    @POST
    @Path("/{id}/compras")
    @RolesAllowed("USER")
    public Response comprar(
            @PathParam("id") Long id,
            @NotNull @Valid IngressoRequest dados) {

        // Obtem o e-mail presente no token JWT
        String emailToken = jwt.getClaim("email");

        // Verifica se o e-mail informado pertence ao usuario
        if (emailToken == null || emailToken.isBlank()
                || !emailToken.equalsIgnoreCase(
                        dados.emailCliente.trim())) {

            throw new ForbiddenException(
                    "Nao e permitido comprar ingressos "
                    + "utilizando o e-mail de outro cliente.");
        }

        // Encaminha os dados para o servico de ingressos
        Ingresso ingresso = ingressoService.comprar(
                id,
                dados.assentoId,
                dados.nomeCliente,
                emailToken);

        // Retorna o codigo HTTP 201 (Created)
        return Response.status(Response.Status.CREATED)
                .entity(ingresso)
                .build();
    }

}



