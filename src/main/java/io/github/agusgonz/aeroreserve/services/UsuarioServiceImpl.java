package io.github.agusgonz.aeroreserve.services;

import io.github.agusgonz.aeroreserve.dto.UsuarioDTO;
import io.github.agusgonz.aeroreserve.dto.UsuarioRequest;
import io.github.agusgonz.aeroreserve.entities.Usuario;
import io.github.agusgonz.aeroreserve.exception.BusinessValidationException;
import io.github.agusgonz.aeroreserve.exception.ResourceNotFoundException;
import io.github.agusgonz.aeroreserve.mappers.UsuarioMapper;
import io.github.agusgonz.aeroreserve.repositories.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import java.util.List;

@Service
public class UsuarioServiceImpl extends BaseServiceImpl<Usuario, Long> implements UsuarioService {

    private static final int SALT_BYTES = 16;
    private static final int PBKDF2_ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper mapper;

    public UsuarioServiceImpl(UsuarioRepository repository, UsuarioMapper mapper) {
        super(repository);
        this.usuarioRepository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioDTO> findAllDtos() {
        return usuarioRepository.findAll().stream().map(mapper::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioDTO findDtoById(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", id));
        return mapper.toDTO(usuario);
    }

    @Override
    @Transactional
    public UsuarioDTO create(UsuarioRequest request) {
        String normalizedEmail = request.correoElectronicoUsuario().trim().toLowerCase();
        if (usuarioRepository.existsByCorreoElectronicoUsuario(normalizedEmail)) {
            throw new BusinessValidationException("Email is already registered: " + normalizedEmail);
        }

        Usuario usuario = new Usuario(
                hashPassword(request.contrasenaUsuario()),
                normalizedEmail,
                request.dniPersona(),
                request.nombrePersona().trim(),
                request.apellidoPersona().trim()
        );
        return mapper.toDTO(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional
    public UsuarioDTO updateFromRequest(Long id, UsuarioRequest request) {
        Usuario existing = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", id));
        String normalizedEmail = request.correoElectronicoUsuario().trim().toLowerCase();
        if (!existing.getCorreoElectronicoUsuario().equalsIgnoreCase(normalizedEmail)
                && usuarioRepository.existsByCorreoElectronicoUsuario(normalizedEmail)) {
            throw new BusinessValidationException("Email is already registered: " + normalizedEmail);
        }

        existing.setDniPersona(request.dniPersona());
        existing.setNombrePersona(request.nombrePersona().trim());
        existing.setApellidoPersona(request.apellidoPersona().trim());
        existing.setCorreoElectronicoUsuario(normalizedEmail);
        existing.setContrasenaUsuario(hashPassword(request.contrasenaUsuario()));

        return mapper.toDTO(usuarioRepository.save(existing));
    }

    private String hashPassword(String rawPassword) {
        byte[] salt = new byte[SALT_BYTES];
        SECURE_RANDOM.nextBytes(salt);
        PBEKeySpec spec = new PBEKeySpec(rawPassword.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_LENGTH);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hash = factory.generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(salt)
                    + ":"
                    + Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException ex) {
            throw new IllegalStateException("Password hashing algorithm unavailable", ex);
        } finally {
            spec.clearPassword();
        }
    }
}
