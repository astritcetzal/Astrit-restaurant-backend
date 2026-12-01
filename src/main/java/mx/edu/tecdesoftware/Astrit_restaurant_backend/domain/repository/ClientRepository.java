package mx.edu.tecdesoftware.Astrit_restaurant_backend.domain.repository;

import mx.edu.tecdesoftware.Astrit_restaurant_backend.domain.Client;
import mx.edu.tecdesoftware.Astrit_restaurant_backend.domain.Product;

import java.util.List;
import java.util.Optional;

public interface ClientRepository {
    List<Client> getAll();
    Optional<Client> getByClientId(Integer clientId);
    Client save(Client client);
    void delete(int clientId);
    Optional<Client> getClientByName(String name);
    Optional<Client> getClientByFirebaseUid(String firebaseUid);
    Optional<Client> getClientByEmail(String email);
    long countClients();
}
