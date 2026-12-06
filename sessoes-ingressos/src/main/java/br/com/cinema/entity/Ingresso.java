package br.com.cinema.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// Representa um ingresso adquirido pelo cliente
@Entity
@Table(name = "ingressos")
public class Ingresso {

    // Identificador unico do ingresso
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    // Sessao relacionada ao ingresso
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "sessao_id", nullable = false)
    public Sessao sessao;

    // Cada assento pode estar associado a apenas um ingresso.
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assento_id", nullable = false, unique = true)
    public Assento assento;

    // Nome do cliente responsavel pela compra
    @Column(name = "nome_cliente", nullable = false)
    public String nomeCliente;

    // E-mail utilizado para consultar os ingressos do cliente
    @Column(name = "email_cliente", nullable = false)
    public String emailCliente;

    // Valor efetivamente pago pelo cliente
    @Column(name = "valor_pago", nullable = false,
            precision = 10, scale = 2)
    public BigDecimal valorPago;

    // Situacao atual do ingresso
    @Column(nullable = false)
    public String status;

    // Data e horario da compra do ingresso
    @Column(name = "data_compra", nullable = false)
    public LocalDateTime dataCompra;
}
