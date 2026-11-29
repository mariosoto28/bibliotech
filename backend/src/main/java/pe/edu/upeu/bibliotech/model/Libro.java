package pe.edu.upeu.bibliotech.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "libros")
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String isbn;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String autor;

    @Column(name = "ejemplares_disponibles", nullable = false)
    private Integer ejemplaresDisponibles;

    /** Bloqueo optimista (hallazgo H-01): evita que dos transacciones presten o devuelvan a la vez. */
    @Version
    private Long version;

    public Libro() {
    }

    public Libro(String isbn, String titulo, String autor, Integer ejemplaresDisponibles) {
        this.isbn = isbn;
        this.titulo = titulo;
        this.autor = autor;
        this.ejemplaresDisponibles = ejemplaresDisponibles;
    }

    /** CA-06 / CA-07: mayor que 0 = DISPONIBLE; igual a 0 = NO_DISPONIBLE. */
    public EstadoLibro getEstado() {
        return ejemplaresDisponibles != null && ejemplaresDisponibles > 0
                ? EstadoLibro.DISPONIBLE
                : EstadoLibro.NO_DISPONIBLE;
    }

    public void prestarEjemplar() {
        this.ejemplaresDisponibles = this.ejemplaresDisponibles - 1;
    }

    public void devolverEjemplar() {
        this.ejemplaresDisponibles = this.ejemplaresDisponibles + 1;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }
    public Integer getEjemplaresDisponibles() { return ejemplaresDisponibles; }
    public void setEjemplaresDisponibles(Integer ejemplaresDisponibles) { this.ejemplaresDisponibles = ejemplaresDisponibles; }
}
