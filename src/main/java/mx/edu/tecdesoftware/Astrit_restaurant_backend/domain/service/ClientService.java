package mx.edu.tecdesoftware.Astrit_restaurant_backend.domain.service;

import mx.edu.tecdesoftware.Astrit_restaurant_backend.domain.Client;
import mx.edu.tecdesoftware.Astrit_restaurant_backend.domain.Role;
import mx.edu.tecdesoftware.Astrit_restaurant_backend.domain.dto.ClientSyncRequest;
import mx.edu.tecdesoftware.Astrit_restaurant_backend.domain.dto.ClientSyncResponse;
import mx.edu.tecdesoftware.Astrit_restaurant_backend.domain.exception.OrderValidationException;
import mx.edu.tecdesoftware.Astrit_restaurant_backend.domain.repository.ClientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ClientService {
    @Autowired
    private ClientRepository clientRepository;

    @Value("${app.admin.email:admin@tecdesoftware.edu.mx}")
    private String adminEmail = "admin@tecdesoftware.edu.mx";

    public void setAdminEmail(String adminEmail) {
        this.adminEmail = adminEmail;
    }
    public List<Client> getAll(){
        return clientRepository.getAll();
    }
    public Optional<Client> getClient(Integer idCliente){
        return clientRepository.getByClientId(idCliente);
    }

    public Client save(Client client){
            Optional<Client> existingClient= clientRepository.getClientByName(client.getName());
        if (existingClient.isPresent()) {
            //Si existee retornamos null o lanzamos una excepción para avisarle al controlador
            return null;
        }
        if (client.getRole() == null) {
            client.setRole(Role.CLIENTE);
        }
        return clientRepository.save(client);
    }
    public boolean delete(int clientId){
        if(getClient(clientId).isPresent()){
            clientRepository.delete(clientId);
            return true;
        }else{
            return false;
        }
    }

    @Transactional
    public ClientSyncResponse syncClient(ClientSyncRequest request) {
        if (request == null || isBlank(request.getFirebaseUid()) || isBlank(request.getEmail())) {
            throw new OrderValidationException("firebaseUid y email son obligatorios para sincronizar el cliente.");
        }

        String normalizedUid = request.getFirebaseUid().trim();
        String normalizedEmail = request.getEmail().trim();
        boolean isAdmin = adminEmail != null && normalizedEmail.equalsIgnoreCase(adminEmail.trim());
        Role targetRole = isAdmin ? Role.ADMIN : Role.CLIENTE;

        Optional<Client> existingOpt = clientRepository.getClientByFirebaseUid(normalizedUid);
        if (existingOpt.isEmpty()) {
            existingOpt = clientRepository.getClientByEmail(normalizedEmail);
        }

        Client synced;
        if (existingOpt.isPresent()) {
            Client existing = existingOpt.get();
            boolean changed = false;

            if (isBlank(existing.getFirebaseUid())) {
                existing.setFirebaseUid(normalizedUid);
                changed = true;
            }
            if (isBlank(existing.getEmail())) {
                existing.setEmail(normalizedEmail);
                changed = true;
            }
            if (!isBlank(request.getNombre()) && !request.getNombre().trim().equals(existing.getName())) {
                existing.setName(request.getNombre().trim());
                changed = true;
            }
            if (isAdmin && existing.getRole() != Role.ADMIN) {
                existing.setRole(Role.ADMIN);
                changed = true;
            } else if (existing.getRole() == null) {
                existing.setRole(targetRole);
                changed = true;
            }

            synced = changed ? clientRepository.save(existing) : existing;
        } else {
            Client newClient = new Client();
            newClient.setFirebaseUid(normalizedUid);
            newClient.setEmail(normalizedEmail);
            newClient.setName(!isBlank(request.getNombre()) ? request.getNombre().trim() : normalizedEmail);
            newClient.setContrasena("FIREBASE_MANAGED_USER");
            newClient.setRole(targetRole);
            synced = clientRepository.save(newClient);
        }

        return new ClientSyncResponse(
                synced.getClientId(),
                synced.getFirebaseUid(),
                synced.getEmail(),
                synced.getName(),
                synced.getRole(),
                isAdmin
        );
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
