package br.com.cinema.exception;

// Classe responsável por representar as respostas de erro da API
public class ErroResponse {

    // Armazena o código de status HTTP do erro
    public int status;

    // Armazena a mensagem explicativa do erro
    public String mensagem;

    // Construtor responsável por inicializar os dados do erro
    public ErroResponse(int status, String mensagem) {
        this.status = status;
        this.mensagem = mensagem;
    }
}