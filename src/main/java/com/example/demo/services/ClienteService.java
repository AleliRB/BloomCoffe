package com.example.demo.services;

import com.example.demo.dtos.RegistroDTO;
import com.example.demo.entities.Cliente;
import com.example.demo.repositories.ClienteRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;

// ========== CLIENTE SERVICE ==========
@Service
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional
    public Cliente registrarCliente(RegistroDTO registroDTO) {
        if (clienteRepository.existsByEmail(registroDTO.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }

        Cliente cliente = new Cliente();
        cliente.setNombres(registroDTO.getNombres());
        cliente.setApellidos(registroDTO.getApellidos());
        cliente.setEmail(registroDTO.getEmail());
        cliente.setTelefono(registroDTO.getTelefono());
        cliente.setDireccion(registroDTO.getDireccion());
        cliente.setFecha_registro(new Date());
        cliente.setActivo(true);

        // ⭐ ENCRIPTAR PASSWORD con BCrypt
        cliente.setPassword(passwordEncoder.encode(registroDTO.getPassword()));

        return clienteRepository.save(cliente);
    }

    public Cliente login(String email, String password) {
        Cliente cliente = clienteRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Credenciales incorrectas"));

        if (!cliente.getActivo()) {
            throw new RuntimeException("Cuenta inactiva");
        }

        // ⭐ VERIFICAR PASSWORD con BCrypt
        boolean passwordCorrecta = passwordEncoder.matches(password, cliente.getPassword());
        if (!passwordCorrecta) {
            throw new RuntimeException("Credenciales incorrectas");
        }

        return cliente;
    }

    public Cliente obtenerPorId(Integer id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
    }
}