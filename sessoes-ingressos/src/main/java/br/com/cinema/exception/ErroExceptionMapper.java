package br.com.cinema.exception;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

// Registra a classe como um tratador de exceções da API
@Provider
public class ErroExceptionMapper
        implements ExceptionMapper<WebApplicationException> {

    // Método executado quando ocorre uma exceção HTTP correspondente
    @Override
    public Response toResponse(WebApplicationException exception) {

        // Recupera o código HTTP da exceção
        int status = exception.getResponse().getStatus();

        // Recupera a mensagem do erro
        String mensagem = exception.getMessage();

        // Evita expor detalhes internos em erros do servidor, exceto indisponibilidade
        if (status >= 500 && status != 503) {
            mensagem = "Ocorreu um erro interno no servidor.";
        }

        // Cria o objeto com os dados do erro
        ErroResponse erro = new ErroResponse(status, mensagem);

        // Retorna a resposta preservando os cabeçalhos originais
        // e substituindo o corpo pela mensagem de erro em JSON
        return Response.fromResponse(exception.getResponse())
                .entity(erro)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}