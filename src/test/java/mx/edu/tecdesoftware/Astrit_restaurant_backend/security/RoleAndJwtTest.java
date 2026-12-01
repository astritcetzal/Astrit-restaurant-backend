package mx.edu.tecdesoftware.Astrit_restaurant_backend.security;

import mx.edu.tecdesoftware.Astrit_restaurant_backend.domain.Client;
import mx.edu.tecdesoftware.Astrit_restaurant_backend.domain.Role;
import mx.edu.tecdesoftware.Astrit_restaurant_backend.domain.dto.ClientSyncRequest;
import mx.edu.tecdesoftware.Astrit_restaurant_backend.domain.dto.ClientSyncResponse;
import mx.edu.tecdesoftware.Astrit_restaurant_backend.domain.repository.ClientRepository;
import mx.edu.tecdesoftware.Astrit_restaurant_backend.domain.service.ClientService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoleAndJwtTest {

    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private ClientService clientService;

    @Test
    void jwtUtilShouldEmbedAndExtractRoleClaim() {
        JwtUtil jwtUtil = new JwtUtil();
        String adminToken = jwtUtil.generateToken("admin", Role.ADMIN.name());
        String clientToken = jwtUtil.generateToken("juan", Role.CLIENTE.name());

        assertEquals("admin", jwtUtil.extractUsername(adminToken));
        assertEquals("ADMIN", jwtUtil.extractRole(adminToken));
        assertTrue(jwtUtil.validateToken(adminToken, "admin"));

        assertEquals("juan", jwtUtil.extractUsername(clientToken));
        assertEquals("CLIENTE", jwtUtil.extractRole(clientToken));
    }

    @Test
    void clientServiceShouldAssignClienteRoleByDefaultOnRegistration() {
        Client newClient = new Client();
        newClient.setName("Maria");

        when(clientRepository.getClientByName("Maria")).thenReturn(Optional.empty());
        when(clientRepository.save(any(Client.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Client saved = clientService.save(newClient);

        assertNotNull(saved);
        assertEquals(Role.CLIENTE, saved.getRole());
    }

    @Test
    void syncClientShouldCreateNewClienteWhenNotFound() {
        clientService.setAdminEmail("admin@tecdesoftware.edu.mx");

        ClientSyncRequest request = new ClientSyncRequest();
        request.setFirebaseUid("uid-123");
        request.setEmail("ana@gmail.com");
        request.setNombre("Ana");

        when(clientRepository.getClientByFirebaseUid("uid-123")).thenReturn(Optional.empty());
        when(clientRepository.getClientByEmail("ana@gmail.com")).thenReturn(Optional.empty());
        when(clientRepository.save(any(Client.class))).thenAnswer(invocation -> {
            Client c = invocation.getArgument(0);
            c.setClientId(42);
            return c;
        });

        ClientSyncResponse response = clientService.syncClient(request);

        assertEquals(42, response.getIdCliente());
        assertEquals("uid-123", response.getFirebaseUid());
        assertEquals("ana@gmail.com", response.getEmail());
        assertEquals(Role.CLIENTE, response.getRole());
        assertFalse(response.isAdmin());
    }

    @Test
    void syncClientShouldMarkAdminWhenEmailMatchesConfiguredAdminEmail() {
        clientService.setAdminEmail("admin@tecdesoftware.edu.mx");

        Client existing = new Client();
        existing.setClientId(1);
        existing.setFirebaseUid("uid-admin");
        existing.setEmail("admin@tecdesoftware.edu.mx");
        existing.setName("Admin");
        existing.setRole(Role.CLIENTE);

        ClientSyncRequest request = new ClientSyncRequest();
        request.setFirebaseUid("uid-admin");
        request.setEmail("ADMIN@tecdesoftware.edu.mx");
        request.setNombre("Admin");

        when(clientRepository.getClientByFirebaseUid("uid-admin")).thenReturn(Optional.of(existing));
        when(clientRepository.save(any(Client.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ClientSyncResponse response = clientService.syncClient(request);

        assertEquals(1, response.getIdCliente());
        assertEquals(Role.ADMIN, response.getRole());
        assertTrue(response.isAdmin());
    }
}
