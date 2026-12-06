
package br.com.cinema.entity; // Pacote das entidades do microserviço


import java.time.LocalDate; // Permite trabalhar com datas sem horário

// Importações para persistência no banco de dados
import jakarta.persistence.Column; // Configura as colunas da tabela
import jakarta.persistence.Entity; // Identifica uma entidade JPA
import jakarta.persistence.Table; // Define o nome da tabela

// Importações para validação dos dados
import jakarta.validation.constraints.NotBlank; // Impede textos vazios ou nulos
import jakarta.validation.constraints.NotNull; // Impede valores nulos
import jakarta.validation.constraints.Positive; // Exige valores maiores que zero
import jakarta.validation.constraints.Size; // Limita o tamanho dos textos

// Importação do Panache para simplificar a persistência
import io.quarkus.hibernate.orm.panache.PanacheEntity;

@Entity                 // Indica que esta classe representa uma entidade persistente
@Table(name = "filmes") // Define o nome da tabela no PostgreSQL
public class Filme extends PanacheEntity { // Herda o ID Long e os métodos de persistência

    // Título do filme
    @NotBlank(message = "O título é obrigatório.") // Impede títulos vazios ou nulos
    @Size(max = 255) 
    @Column(nullable = false) // Impede valores nulos no banco de dados
    public String titulo;

    // Descrição ou resumo do filme
    @NotBlank(message = "A sinopse é obrigatória.") // Impede sinopses vazias ou nulas
    @Size(max = 2000) 
    @Column(nullable = false, length = 2000) // Configura o tamanho da coluna no banco
    public String sinopse;

    // Gênero cinematográfico do filme
    @NotBlank(message = "O gênero é obrigatório.") // Exige o preenchimento do gênero
    @Size(max = 255) 
    @Column(nullable = false) // Impede valores nulos no banco
    public String genero;

    // Duração do filme em minutos
    @NotNull(message = "A duração é obrigatória.") // Exige o preenchimento da duração
    @Positive(message = "A duração deve ser maior que zero.") // Impede zero e números negativos
    @Column(nullable = false) // Impede valores nulos no banco
    public Integer duracao;

    // Classificação indicativa do filme
    @NotBlank(message = "A classificação é obrigatória.") // Exige uma classificação
    @Size(max = 255) 
    @Column(nullable = false) // Impede valores nulos no banco
    public String classificacao;

    // Nome do diretor do filme
    @NotBlank(message = "O diretor é obrigatório.") // Impede nomes vazios ou nulos
    @Size(max = 255) 
    @Column(nullable = false) // Impede valores nulos no banco
    public String diretor;

    // Data de lançamento do filme
    @NotNull(message = "A data de lançamento é obrigatória.") // Exige uma data
    @Column(name = "data_lancamento", nullable = false) // Define o nome da coluna e impede valores nulos
    public LocalDate dataLancamento;
}