package br.com.cinema.resource;

import br.com.cinema.entity.Ingresso;
import br.com.cinema.service.IngressoService;
import jakarta.inject.Inject;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.jwt.JsonWebToken;
import java.util.List;

// Disponibiliza os endpoints de consulta de ingressos
@Path("/ingressos")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed({"ADMIN", "USER"})
public class IngressoResource {

    // Injeta o servico responsavel pelos ingressos
    @Inject
    IngressoService ingressoService;

    // Injeta o token JWT do usuario autenticado
    @Inject
    JsonWebToken jwt;

    // Verifica se o usuario possui permissao para a consulta
    private void validarAcesso(String email) {

        // O administrador pode consultar qualquer ingresso
        if (jwt.getGroups().contains("ADMIN")) {
            return;
        }

        // Obtem o e-mail presente no token JWT
        String emailToken = jwt.getClaim("email");

        // Impede o acesso aos ingressos de outros clientes
        if (emailToken == null || emailToken.isBlank()
                || !emailToken.equalsIgnoreCase(email)) {

            throw new ForbiddenException(
                    "Voce nao possui permissao para acessar "
                    + "os ingressos deste cliente.");
        }
    }

    // Busca um ingresso pelo identificador
    @GET
    @Path("/{id}")
    public Ingresso buscarPorId(
            @PathParam("id") Long id) {

        // Busca o ingresso solicitado
        Ingresso ingresso = ingressoService.buscarPorId(id);

        // Verifica se o usuario pode acessar o ingresso
        validarAcesso(ingresso.emailCliente);

        return ingresso;
    }

    // Consulta os ingressos adquiridos pelo cliente
    @GET
    public List<Ingresso> buscarPorEmail(
            @QueryParam("email") String email) {

        // Verifica se o e-mail foi informado
        if (email == null || email.isBlank()) {
            throw new BadRequestException(
                    "O e-mail deve ser informado.");
        }

        // Verifica se o usuario pode realizar a consulta
        validarAcesso(email.trim());

        // Retorna os ingressos do cliente
        return ingressoService.buscarPorEmail(email.trim());
    }
}
