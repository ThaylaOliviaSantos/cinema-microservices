package br.com.cinema.client;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.CircuitBreaker;

// Interface responsavel pela comunicacao com o catalogo de filmes
@Path("/filmes")
@RegisterRestClient(configKey = "catalogo-filmes")
@Produces(MediaType.APPLICATION_JSON)
public interface FilmeClient {

    // Consulta um filme pelo identificador no outro microservico
    @GET
    @Path("/{id}")

    // Realiza ate duas novas tentativas em caso de falha de comunicacao
    @Retry(
        maxRetries = 2,
        delay = 1000,
        retryOn = ProcessingException.class
    )
    // Interrompe temporariamente as chamadas em caso de falhas repetidas
    @CircuitBreaker(
    requestVolumeThreshold = 4,
    failureRatio = 0.5,
    delay = 10000,
    successThreshold = 1,
    failOn = ProcessingException.class
)
    Response buscarPorId(
            @PathParam("id") Long id,
            @HeaderParam("Authorization") String token);
}
