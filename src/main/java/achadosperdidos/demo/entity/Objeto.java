package achadosperdidos.demo.entity;

// Importação dos enums utilizados pela entidade.
import achadosperdidos.demo.enums.LocalEntrega;
import achadosperdidos.demo.enums.StatusObjeto;
import achadosperdidos.demo.enums.TipoObjeto;

// Importações do JPA, Hibernate e Lombok.
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.BatchSize;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Representa os objetos cadastrados no sistema.
@Entity
@Table(name = "objetos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Objeto {

    // Identificador único do objeto.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nome do objeto anunciado.
    @Column(nullable = false)
    private String nome;

    // Descrição detalhada do objeto.
    @Column(nullable = false, length = 1000)
    private String descricao;

    // Cor predominante do objeto.
    @Column(nullable = false)
    private String cor;

    // Categoria à qual o objeto pertence.
    @Column(nullable = false)
    private String categoria;

    // Indica se o objeto foi perdido ou encontrado.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoObjeto tipo;

    // Indica a situação atual do anúncio.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusObjeto status;

    // Data e horário em que o objeto foi perdido ou encontrado.
    @Column(nullable = false)
    private LocalDateTime dataOcorrencia;

    // Data e horário preenchidos automaticamente no cadastro.
    @Column(nullable = false, updatable = false)
    private LocalDateTime dataPublicacao;

    // Local de entrega do objeto (somente para objetos encontrados).
    @Enumerated(EnumType.STRING)
    private LocalEntrega localEntrega;

    // Meio de contato (telefone ou @) de quem publicou o anúncio.
    @Column(length = 255)
    private String contato;

    // Nomes dos arquivos das fotos (guardados na pasta de uploads).
    // O BatchSize evita uma consulta extra para cada objeto nas listagens.
    @ElementCollection
    @CollectionTable(
        name = "fotos_objetos",
        joinColumns = @JoinColumn(name = "objeto_id")
    )
    @Column(name = "foto")
    @BatchSize(size = 20)
    private List<String> fotos = new ArrayList<>();

    // Usuário responsável pelo anúncio.
    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    // Executado automaticamente antes de inserir um novo objeto no banco.
    @PrePersist
    public void definirValoresIniciais() {

        // Registra a data e o horário atuais do servidor.
        if (dataPublicacao == null) {
            dataPublicacao = LocalDateTime.now();
        }

        // Todo anúncio começa aguardando uma resolução.
        if (status == null) {
            status = StatusObjeto.PENDENTE;
        }
    }
}
