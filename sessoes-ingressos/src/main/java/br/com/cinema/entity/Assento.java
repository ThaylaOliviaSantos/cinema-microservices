package br.com.cinema.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.UniqueConstraint;

// Representa um assento de uma sessao de cinema
@Entity
@Table(name = "assentos", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"sessao_id", "identificacao"})
})
public class Assento {

    // Identificador unico do assento
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    // Sessao a qual o assento pertence
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "sessao_id", nullable = false)
    public Sessao sessao;

    // Identificacao do assento, como A01 ou A02
    @Column(nullable = false)
    public String identificacao;

    // Situacao atual do assento
    @Column(nullable = false)
    public String status = "DISPONIVEL";
}
