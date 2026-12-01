package mx.edu.tecdesoftware.Astrit_restaurant_backend.persistence.entity;

import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "cliente")
public class Cliente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) //para que spring sepa que la bd generará la el numero
    @Column(name="id_cliente")
    private Integer idCliente;
    private String nombre;
    @Column(name = "email", unique = true)
    private String email;
    @Column(name = "firebase_uid", unique = true)
    private String firebaseUid;
    @Column(name = "contrasena")
    private String contrasena;
    private String rol;

    @PrePersist
    public void prePersist() {
        if (rol == null || rol.isBlank()) {
            rol = "CLIENTE";
        }
    }

    @OneToMany(mappedBy="cliente", cascade = CascadeType.ALL)
    private List<Pedido> pedidos;

    public Integer getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Integer idCliente) {
        this.idCliente = idCliente;
    }

    public String getNombre() {
            return nombre;
        }

        public void setNombre (String nombre){
            this.nombre = nombre;
        }

    public List<Pedido> getPedidos() {
        return pedidos;
    }

    public void setPedidos(List<Pedido> pedidos) {
        this.pedidos = pedidos;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFirebaseUid() {
        return firebaseUid;
    }

    public void setFirebaseUid(String firebaseUid) {
        this.firebaseUid = firebaseUid;
    }
}