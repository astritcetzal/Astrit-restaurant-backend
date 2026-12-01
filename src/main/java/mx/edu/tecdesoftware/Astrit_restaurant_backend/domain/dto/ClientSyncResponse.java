package mx.edu.tecdesoftware.Astrit_restaurant_backend.domain.dto;

import mx.edu.tecdesoftware.Astrit_restaurant_backend.domain.Role;

public class ClientSyncResponse {

    private Integer idCliente;
    private String firebaseUid;
    private String email;
    private String nombre;
    private Role role;
    private boolean isAdmin;

    public ClientSyncResponse() {
    }

    public ClientSyncResponse(
            Integer idCliente,
            String firebaseUid,
            String email,
            String nombre,
            Role role,
            boolean isAdmin
    ) {
        this.idCliente = idCliente;
        this.firebaseUid = firebaseUid;
        this.email = email;
        this.nombre = nombre;
        this.role = role;
        this.isAdmin = isAdmin;
    }

    public Integer getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Integer idCliente) {
        this.idCliente = idCliente;
    }

    public String getFirebaseUid() {
        return firebaseUid;
    }

    public void setFirebaseUid(String firebaseUid) {
        this.firebaseUid = firebaseUid;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isAdmin() {
        return isAdmin;
    }

    public void setAdmin(boolean admin) {
        isAdmin = admin;
    }
}
