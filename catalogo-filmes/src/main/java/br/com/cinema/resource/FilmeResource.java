package br.com.cinema.resource; 

import java.util.List; // Permite trabalhar com listas de filmes

import jakarta.inject.Inject; // Permite a injeção de dependências
import jakarta.validation.Valid; // Aciona as validações da entidade
import jakarta.validation.constraints.NotNull; // Impede o recebimento de um objeto nulo

import jakarta.ws.rs.Consumes; // Define o formato dos dados recebidos
import jakarta.ws.rs.Produces; // Define o formato dos dados retornados
import jakarta.ws.rs.GET; // Representa o método HTTP GET
import jakarta.ws.rs.POST; // Representa o método HTTP POST
import jakarta.ws.rs.Path; // Define o caminho do endpoint
import jakarta.ws.rs.PathParam; // Captura parâmetros presentes na URL

import jakarta.ws.rs.core.MediaType; // Disponibiliza os tipos de mídia
import jakarta.ws.rs.core.Response; // Permite construir respostas HTTP

import br.com.cinema.entity.Filme; // Importa a entidade Filme
import br.com.cinema.service.FilmeService; // Importa a camada de serviço

import jakarta.ws.rs.PUT; // Representa o método HTTP de atualização
import jakarta.ws.rs.DELETE; // Representa o método HTTP de exclusão

import jakarta.ws.rs.QueryParam; // Captura parâmetros de consulta da URL
import jakarta.ws.rs.BadRequestException; // Permite retornar o erro HTTP 400

import jakarta.ws.rs.core.Context; // Permite acessar informações da requisição
import jakarta.ws.rs.core.UriInfo; // Permite consultar os parâmetros da URL
import jakarta.annotation.security.RolesAllowed;


@Path("/filmes") // Define o caminho principal dos endpoints
@Produces(MediaType.APPLICATION_JSON) // Retorna dados no formato JSON
@Consumes(MediaType.APPLICATION_JSON) // Recebe dados no formato JSON

// Permite o acesso ao catalogo para administradores e usuarios
@RolesAllowed({"ADMIN", "USER"})
public class FilmeResource {

    @Inject // Injeta uma instância gerenciada do serviço
    FilmeService filmeService;

    // Endpoint responsável por cadastrar um novo filme
    @POST   
    @RolesAllowed("ADMIN")   // Somente administradores podem cadastrar filmes
    public Response cadastrar(@NotNull @Valid Filme filme) {

        Filme filmeCadastrado = filmeService.cadastrar(filme);
        // Aciona o método de cadastro da camada de serviço

        return Response.status(Response.Status.CREATED)
                .entity(filmeCadastrado)
                .build();
        // Retorna o status HTTP 201 e o filme cadastrado
    }

    // Endpoint responsável por listar e filtrar filmes
    @GET
    public List<Filme> listar(
            @QueryParam("genero") String genero,
            @QueryParam("classificacao") String classificacao,
            @Context UriInfo uriInfo) {

        // Verifica se os parâmetros estão presentes na URL
        boolean temGenero = uriInfo.getQueryParameters().containsKey("genero");
        boolean temClassificacao = uriInfo.getQueryParameters().containsKey("classificacao");

        // Valida o gênero, caso tenha sido informado
        if (temGenero && (genero == null || genero.isBlank())) {
            throw new BadRequestException("O gênero não pode ser vazio.");
        }

        // Valida a classificação, caso tenha sido informada
        if (temClassificacao && (classificacao == null || classificacao.isBlank())) {
            throw new BadRequestException("A classificação não pode ser vazia.");
        }

        // Aplica os dois filtros simultaneamente
        if (temGenero && temClassificacao) {
            return filmeService.filtrarPorGeneroEClassificacao(
                genero.trim(), classificacao.trim()
            );
        }

        // Aplica somente o filtro por gênero
        if (temGenero) {
            return filmeService.filtrarPorGenero(genero.trim());
        }

        // Aplica somente o filtro por classificação
        if (temClassificacao) {
            return filmeService.filtrarPorClassificacao(classificacao.trim());
        }

        // Retorna todos os filmes quando nenhum filtro é informado
        return filmeService.listar();
    }


    // Endpoint responsável por buscar um filme pelo ID
    @GET
    @Path("/{id}") // Define o identificador como parte da URL
    public Filme buscarPorId(@PathParam("id") Long id) {

        return filmeService.buscarPorId(id); // Retorna o filme correspondente ao ID
    }

        // Endpoint responsável por atualizar um filme existente
    @PUT
    @Path("/{id}") // Recebe o identificador do filme pela URL
    @RolesAllowed("ADMIN")  // Somente administradores podem atualizar filmes
    public Filme atualizar(@PathParam("id") Long id,
                           @NotNull @Valid Filme filme) {

        return filmeService.atualizar(id, filme);
        // Aciona o serviço e retorna o filme atualizado
    }

    // Endpoint responsável por excluir um filme existente
    @DELETE
    @Path("/{id}") // Recebe o identificador do filme pela URL
    @RolesAllowed("ADMIN")   // Somente administradores podem excluir filmes
    public Response excluir(@PathParam("id") Long id) {

        filmeService.excluir(id); // Aciona o método de exclusão do serviço

        return Response.noContent().build();
        // Retorna HTTP 204, indicando sucesso sem conteúdo na resposta
    }

    // Endpoint responsável por buscar filmes pelo título
    @GET
    @Path("/buscar") // Define o endereço específico da busca
    public List<Filme> buscarPorTitulo(@QueryParam("titulo") String titulo) {

        // Verifica se o título não foi informado ou está vazio
        if (titulo == null || titulo.isBlank()) {

            throw new BadRequestException("O título deve ser informado.");
            // Retorna HTTP 400 quando o parâmetro é inválido
        }

        return filmeService.buscarPorTitulo(titulo.trim());
        // Remove espaços das extremidades e realiza a busca pelo serviço
    }

}