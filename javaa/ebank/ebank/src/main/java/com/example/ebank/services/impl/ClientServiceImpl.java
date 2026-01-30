package com.example.ebank.services.impl;

import com.example.ebank.dto.ClientResponse;
import com.example.ebank.dto.CreateClientRequest;
import com.example.ebank.entities.AppUser;
import com.example.ebank.entities.Client;
import com.example.ebank.enums.UserRole;
import com.example.ebank.repositories.AppUserRepository;
import com.example.ebank.repositories.ClientRepository;
import com.example.ebank.services.ClientService;
import com.example.ebank.services.EmailService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@Transactional
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public ClientServiceImpl(ClientRepository clientRepository,
                             AppUserRepository userRepository,
                             PasswordEncoder passwordEncoder,
                             EmailService emailService) {
        this.clientRepository = clientRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    @Override
    public ClientResponse createClient(CreateClientRequest request) {

        // Vérifier unicité numéro d'identité
        Optional<Client> existingById =
                clientRepository.findByIdentityNumber(request.getIdentityNumber());
        if (existingById.isPresent()) {
            throw new RuntimeException("Numéro d’identité déjà utilisé");
        }

        // Vérifier unicité email
        Optional<Client> existingByEmail =
                clientRepository.findByEmail(request.getEmail());
        if (existingByEmail.isPresent()) {
            throw new RuntimeException("Adresse email déjà utilisée");
        }

        // Génération login / mot de passe (avec vérification d'unicité)
        String login = generateUniqueLogin(request);
        String rawPassword = generateRandomPassword();

        // Création de l'utilisateur
        AppUser user = new AppUser();
        user.setLogin(login);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(UserRole.CLIENT);
        user.setEnabled(true);
        user.setMustChangePassword(true); // devra changer à la première connexion
        user = userRepository.save(user);

        // Création du client
        Client client = new Client();
        client.setIdentityNumber(request.getIdentityNumber());
        client.setFirstName(request.getFirstName());
        client.setLastName(request.getLastName());
        client.setBirthDate(request.getBirthDate());
        client.setEmail(request.getEmail());
        client.setAddress(request.getAddress());
        client.setUser(user);

        client = clientRepository.save(client);

        // Envoi réel de l'email avec login + mot de passe
        // Si l'envoi d'email échoue, on ne fait pas échouer la création du client
        try {
            emailService.sendCredentialsEmail(client.getEmail(), login, rawPassword);
            System.out.println("Email envoyé à " + client.getEmail());
        } catch (Exception e) {
            // Log l'erreur mais ne fait pas échouer la création
            System.err.println("Erreur lors de l'envoi de l'email à " + client.getEmail() + ": " + e.getMessage());
        }

        return mapToResponse(client);
    }

    @Override
    public List<ClientResponse> getClients(String keyword) {
        List<Client> clients;
        if (keyword == null || keyword.isBlank()) {
            clients = clientRepository.findAll();
        } else {
            String k = keyword.trim();
            clients = clientRepository
                    .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrIdentityNumberContainingIgnoreCase(
                            k, k, k
                    );
        }

        return clients.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ====== Méthodes privées utilitaires ======

    private ClientResponse mapToResponse(Client client) {
        ClientResponse resp = new ClientResponse();
        resp.setId(client.getId());
        resp.setIdentityNumber(client.getIdentityNumber());
        resp.setFirstName(client.getFirstName());
        resp.setLastName(client.getLastName());
        resp.setEmail(client.getEmail());
        resp.setAddress(client.getAddress());
        if (client.getUser() != null) {
            resp.setLogin(client.getUser().getLogin());
        }
        return resp;
    }

    private String generateUniqueLogin(CreateClientRequest request) {
        String base = (request.getFirstName().charAt(0) + request.getLastName()).toLowerCase();
        base = base.replaceAll("\\s+", "");
        base = base.replaceAll("[^a-z0-9]", ""); // Supprime les caractères spéciaux
        
        // Vérifier l'unicité du login généré
        String login;
        int attempts = 0;
        Random random = new Random();
        do {
            int suffix = random.nextInt(900) + 100;
            login = base + suffix;
            attempts++;
            
            // Protection contre les boucles infinies
            if (attempts > 100) {
                // Si on n'arrive pas à générer un login unique après 100 tentatives,
                // on utilise un timestamp pour garantir l'unicité
                login = base + System.currentTimeMillis() % 10000;
            }
        } while (userRepository.findByLogin(login).isPresent() && attempts <= 100);
        
        return login;
    }

    private String generateRandomPassword() {
        int length = 8;
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        Random rnd = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(rnd.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
