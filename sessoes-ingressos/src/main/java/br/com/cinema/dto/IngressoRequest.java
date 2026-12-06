package br.com.cinema.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

// Representa os dados recebidos nas solicitacoes de reserva e compra
public class IngressoRequest {

    // Identificador do assento escolhido pelo cliente
    @NotNull(message = "O assento e obrigatorio.")
    @Positive(message = "O ID do assento deve ser positivo.")
    public Long assentoId;


    // Nome do cliente
    @NotBlank(message = "O nome do cliente e obrigatorio.")
    @Size(max = 255)
    public String nomeCliente;

    // E-mail do cliente
    @NotBlank(message = "O e-mail e obrigatorio.")
    @Email(message = "O e-mail informado e invalido.")
    @Size(max = 255)
    public String emailCliente;
}
