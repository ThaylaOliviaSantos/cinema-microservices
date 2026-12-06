
package br.com.cinema.service; 

import java.util.List; // Permite trabalhar com listas de filmes

import jakarta.enterprise.context.ApplicationScoped; // Gerencia o ciclo de vida do serviço
import jakarta.transaction.Transactional; // Gerencia as transações no banco de dados
import jakarta.ws.rs.NotFoundException; // Representa um recurso não encontrado

import br.com.cinema.entity.Filme; // Importa entidade Filme

@ApplicationScoped       // Mantém uma instância contextual do serviço durante a aplicação
public class FilmeService {

    // Método responsável por cadastrar um novo filme
    @Transactional // Garante que a operação seja realizada dentro de uma transação
    public Filme cadastrar(Filme filme) {

        filme.id = null; // Garante que o identificador seja gerado automaticamente

        filme.persist(); // Persiste o filme no banco de dados

        return filme; // Retorna o filme cadastrado
    }

    // Método responsável por listar todos os filmes cadastrados
    public List<Filme> listar() {

        return Filme.listAll(); // Consulta e retorna todos os filmes do banco
    }

    // Método responsável por buscar um filme pelo seu identificador
    public Filme buscarPorId(Long id) {

        Filme filme = Filme.findById(id); // Busca o filme pelo ID informado

        if (filme == null) { // Verifica se o filme não foi encontrado

            throw new NotFoundException("Filme não encontrado com o ID: " + id);
            // Gera uma exceção correspondente ao status HTTP 404
        }

        return filme; // Retorna o filme encontrado
    }

    // Método responsável por atualizar um filme existente
    @Transactional // Garante que a atualização ocorra dentro de uma transação
    public Filme atualizar(Long id, Filme dadosAtualizados) {

        Filme filme = buscarPorId(id); // Busca o filme existente ou retorna erro 404

        filme.titulo = dadosAtualizados.titulo; // Atualiza o título
        filme.sinopse = dadosAtualizados.sinopse; // Atualiza a sinopse
        filme.genero = dadosAtualizados.genero; // Atualiza o gênero
        filme.duracao = dadosAtualizados.duracao; // Atualiza a duração
        filme.classificacao = dadosAtualizados.classificacao; // Atualiza a classificação
        filme.diretor = dadosAtualizados.diretor; // Atualiza o diretor
        filme.dataLancamento = dadosAtualizados.dataLancamento; // Atualiza a data de lançamento

        return filme; // Retorna o filme com os dados atualizados
    }

    // Método responsável por excluir um filme existente
    @Transactional // Garante que a exclusão ocorra dentro de uma transação
    public void excluir(Long id) {

        Filme filme = buscarPorId(id); // Verifica se o filme existe

        filme.delete(); // Exclui o filme do banco de dados
    }

        // Método responsável por buscar filmes pelo título
    public List<Filme> buscarPorTitulo(String titulo) {

        return Filme.list("titulo ilike ?1", "%" + titulo + "%");
        // Busca títulos que contenham o texto informado,
        // independentemente de letras maiúsculas ou minúsculas
    }

    // Filtra os filmes pelo gênero informado
    public List<Filme> filtrarPorGenero(String genero) {

        // Compara o gênero sem distinguir maiúsculas de minúsculas
        return Filme.list("lower(genero) = lower(?1)", genero);
    }

    // Filtra os filmes pela classificação indicativa informada
    public List<Filme> filtrarPorClassificacao(String classificacao) {

        // Compara a classificação sem distinguir maiúsculas de minúsculas
        return Filme.list("lower(classificacao) = lower(?1)", classificacao);
    }

        // Filtra os filmes por gênero e classificação simultaneamente
    public List<Filme> filtrarPorGeneroEClassificacao(
            String genero, String classificacao) {

        // Consulta os filmes que atendem aos dois filtros informados
        return Filme.list(
            "lower(genero) = lower(?1) and lower(classificacao) = lower(?2)",
            genero,
            classificacao
        );
    }

} 