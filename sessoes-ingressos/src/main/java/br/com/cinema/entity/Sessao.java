package br.com.cinema.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Digits;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.validation.constraints.Max;

// Representa uma sessao de cinema no banco de dados
@Entity
@Table(name = "sessoes")
public class Sessao {

    // Identificador unico da sessao
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    // Identificador do filme no microservico de catalogo
    @NotNull(message = "O filme e obrigatorio.")
    @Positive(message = "O ID do filme deve ser positivo.")
    @Column(name = "filme_id", nullable = false)
    public Long filmeId;

    // Sala onde o filme sera exibido
    @NotBlank(message = "A sala e obrigatoria.")
    @Column(nullable = false)
    public String sala;

    // Data e horario da sessao
    @NotNull(message = "A data e o horario sao obrigatorios.")
    @Future(message = "A sessao deve ocorrer no futuro.")
    @Column(name = "data_hora", nullable = false)
    public LocalDateTime dataHora;

    // Valor do ingresso da sessao
    @NotNull(message = "O valor e obrigatorio.")
    @Positive(message = "O valor deve ser maior que zero.")
    @Digits(integer = 8, fraction = 2)
    @Column(nullable = false, precision = 10, scale = 2)
    public BigDecimal valor;

    // Quantidade de assentos da sessao
    @NotNull(message = "A capacidade e obrigatoria.")
    @Positive(message = "A capacidade deve ser maior que zero.")
    @Max(value = 100, message = "A capacidade maxima e de 100 assentos.")
    @Column(nullable = false)
    public Integer capacidade;
    
}
