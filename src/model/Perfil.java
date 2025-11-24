package model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * Entidad Perfil - Representa la tabla PERFIL en la base de datos Oracle
 * Relación OneToOne con Usuario
 * 
 * @author Pool
 */
@Entity
@Table(name = "PERFIL")
public class Perfil implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "perfil_seq")
    @SequenceGenerator(name = "perfil_seq", sequenceName = "SEQ_PERFIL", allocationSize = 1)
    @Column(name = "ID")
    private Long id;
    
    @Column(name = "BIOGRAFIA", length = 500)
    private String biografia;
    
    @Column(name = "FECHA_CREACION")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaCreacion;
    
    @Column(name = "ULTIMA_CONEXION")
    @Temporal(TemporalType.TIMESTAMP)
    private Date ultimaConexion;
    
    // Relación OneToOne con Usuario (lado owning - tiene la FK)
    @OneToOne
    @JoinColumn(name = "USUARIO_ID", nullable = false, unique = true)
    private Usuario usuario;
    
    // Constructores
    public Perfil() {
        this.fechaCreacion = new Date();
        this.ultimaConexion = new Date();
        this.biografia = "Perfil creado automáticamente";
    }
    
    public Perfil(String biografia, Usuario usuario) {
        this();
        this.biografia = biografia;
        this.usuario = usuario;
    }
    
    // Getters y Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getBiografia() {
        return biografia;
    }
    
    public void setBiografia(String biografia) {
        this.biografia = biografia;
    }
    
    public Date getFechaCreacion() {
        return fechaCreacion;
    }
    
    public void setFechaCreacion(Date fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
    
    public Date getUltimaConexion() {
        return ultimaConexion;
    }
    
    public void setUltimaConexion(Date ultimaConexion) {
        this.ultimaConexion = ultimaConexion;
    }
    
    public Usuario getUsuario() {
        return usuario;
    }
    
    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
    
    @Override
    public String toString() {
        return "Perfil{" +
                "id=" + id +
                ", biografia='" + biografia + '\'' +
                ", fechaCreacion=" + fechaCreacion +
                ", ultimaConexion=" + ultimaConexion +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Perfil perfil = (Perfil) o;
        return id != null && id.equals(perfil.id);
    }
    
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
