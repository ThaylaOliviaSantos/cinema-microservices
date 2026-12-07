package br.com.cinema.resource; 

import io.quarkus.arc.profile.IfBuildProfile;
import io.smallrye.jwt.build.Jwt;
import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.util.Set;

// Endpoint para geração de tokens JWT de demonstração
@Path("/token")
@IfBuildProfile("dev")
@PermitAll
@Produces(MediaType.TEXT_PLAIN)
public class TokenResource {

    // Gera um token conforme o usuário informado
    @POST
    @Path("/{usuario}")
    public String gerarToken(@PathParam("usuario") String usuario) {

        String email;
        String perfil;

        // Define os dados dos usuários de demonstração
        switch (usuario) {

            case "administrador":
                email = "admin@cinema.com";
                perfil = "ADMIN";
                break;

            case "maria":
                email = "maria@email.com";
                perfil = "USER";
                break;

            case "joao":
                email = "joao@email.com";
                perfil = "USER";
                break;

            default:
                throw new BadRequestException("Usuario invalido.");
        }

        // Gera e assina o token JWT com validade de uma hora
        return Jwt.issuer("cinema")
                .subject(usuario)
                .upn(usuario)
                .groups(Set.of(perfil))
                .claim("email", email)
                .expiresIn(3600)
                .sign();
    }
}