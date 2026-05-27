package cat.copernic.backendeasytraza.business;

import cat.copernic.backendeasytraza.dto.UsuariCreateDTO;
import cat.copernic.backendeasytraza.dto.UsuariDTO;
import cat.copernic.backendeasytraza.dto.UsuariPerfilUpdateDTO;
import cat.copernic.backendeasytraza.entities.Usuari;
import cat.copernic.backendeasytraza.exceptions.usuari.UsuariJaExisteixException;
import cat.copernic.backendeasytraza.exceptions.usuari.UsuariNoTrobatException;
import cat.copernic.backendeasytraza.exceptions.usuari.UsuariCreacioException;
import cat.copernic.backendeasytraza.exceptions.usuari.UsuariFotoException;
import cat.copernic.backendeasytraza.mapper.UsuariMapper;
import cat.copernic.backendeasytraza.repository.UsuariRepository;

import java.util.List;
import java.util.ArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Servei encarregat de gestionar les operacions de negoci relacionades amb els
 * usuaris.
 *
 * <p>
 * Inclou:
 * </p>
 * <ul>
 * <li>Creació, actualització i eliminació</li>
 * <li>Validació de nom i email únics</li>
 * <li>Actualització del perfil</li>
 * <li>Conversió entre entitats i DTOs</li>
 * </ul>
 */
@Service
public class UsuariService {

    private static final Logger logger = LoggerFactory.getLogger(UsuariService.class);

    private final PasswordEncoder passwordEncoder;
    private final UsuariRepository usuariRepository;
    private final UsuariMapper usuariMapper;

    public UsuariService(UsuariRepository usuariRepository,
            PasswordEncoder passwordEncoder,
            UsuariMapper usuariMapper) {
        this.usuariRepository = usuariRepository;
        this.passwordEncoder = passwordEncoder;
        this.usuariMapper = usuariMapper;
    }

    /**
     * Crea un nou usuari després de validar que el nom i l'email no existeixen.
     */
    public UsuariDTO addUsuari(UsuariCreateDTO dto) {

        Usuari nou = usuariMapper.toEntity(dto);
        logger.info("Creant usuari {}", nou.getNomUsuari());

        validarNomUnic(nou.getNomUsuari(), null);
        validarEmailUnic(nou.getEmail(), null);

        if (nou.getPassword() != null && !nou.getPassword().isBlank()) {
            nou.setPassword(passwordEncoder.encode(nou.getPassword()));
        }

        if (nou.getEsAdmin() == null) {
            nou.setEsAdmin(false);
        }

        try {
            Usuari guardat = usuariRepository.save(nou);
            return usuariMapper.toDTO(guardat);

        } catch (DataIntegrityViolationException e) {
            logger.error("Error de integritat creant usuari {}", nou.getNomUsuari(), e);
            throw new UsuariCreacioException("error.usuari.creacio", e);
        }
    }

    /**
     * Obté un usuari pel seu ID.
     */
    public UsuariDTO getUsuari(Long id) {
        logger.info("Obtenint usuari amb id {}", id);
        Usuari usuari = getUsuariEntity(id);
        return usuariMapper.toDTO(usuari);
    }

    /**
     * Retorna tots els usuaris ordenats pel nom.
     */
    public List<UsuariDTO> getAllUsuaris() {
        logger.info("Obtenint tots els usuaris");

        List<Usuari> llista = usuariRepository.findAllByOrderByNomUsuari();
        logger.info("Obtinguts {} usuaris", llista.size());

        List<UsuariDTO> dtos = new ArrayList<>();
        for (Usuari u : llista) {
            dtos.add(usuariMapper.toDTO(u));
        }

        return dtos;
    }

    public List<UsuariDTO> getAllUsuaris(String idUsuari, String nomUsuari, String email, String tipus) {
        logger.info("Filtrant usuaris -> idUsuari={}, nomUsuari={}, email={}, tipus={}",
                idUsuari, nomUsuari, email, tipus);

        List<Usuari> usuaris = usuariRepository.filtrarUsuaris(idUsuari, nomUsuari, email, tipus);
        List<UsuariDTO> dtos = new ArrayList<>();
        for (Usuari u : usuaris) {
            dtos.add(usuariMapper.toDTO(u));
        }
        return dtos;
    }

    /**
     * Actualitza un usuari existent.
     */
    public UsuariDTO updateUsuari(Long id, UsuariCreateDTO dto) {

        logger.info("Actualitzant usuari amb id {}", id);

        Usuari actual = getUsuariEntity(id);
        Usuari novesDades = usuariMapper.toEntity(dto);

        if (!actual.getNomUsuari().equals(novesDades.getNomUsuari())) {
            validarNomUnic(novesDades.getNomUsuari(), id);
            actual.setNomUsuari(novesDades.getNomUsuari());
        }

        if (novesDades.getEmail() != null && !novesDades.getEmail().equals(actual.getEmail())) {
            validarEmailUnic(novesDades.getEmail(), id);
            actual.setEmail(novesDades.getEmail());
        }

        if (novesDades.getPassword() != null && !novesDades.getPassword().isBlank()) {
            actual.setPassword(passwordEncoder.encode(novesDades.getPassword()));
        }

        if (!actual.getEsAdmin().equals(novesDades.getEsAdmin())) {
            actual.setEsAdmin(novesDades.getEsAdmin());
        }

        Usuari guardat = usuariRepository.save(actual);
        return usuariMapper.toDTO(guardat);
    }

    /**
     * Actualitza el perfil de l'usuari autenticat.
     */
    public UsuariDTO updatePerfil(Long id, UsuariPerfilUpdateDTO dto) {

        logger.info("Actualitzant perfil de l'usuari {}", id);

        Usuari usuari = getUsuariEntity(id);

        if (!usuari.getNomUsuari().equals(dto.getNomUsuari())) {
            validarNomUnic(dto.getNomUsuari(), id);
            usuari.setNomUsuari(dto.getNomUsuari());
        }

        if (dto.getEmail() != null && !dto.getEmail().equals(usuari.getEmail())) {
            validarEmailUnic(dto.getEmail(), id);
            usuari.setEmail(dto.getEmail());
        }

        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            usuari.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        if (dto.getFoto() != null && !dto.getFoto().isEmpty()) {
            try {
                usuari.setFoto(dto.getFoto().getBytes());
            } catch (Exception e) {
                throw new UsuariFotoException("error.usuari.foto", e);
            }
        }

        Usuari guardat = usuariRepository.save(usuari);
        return usuariMapper.toDTO(guardat);
    }

    /**
     * Elimina un usuari pel seu ID.
     */
    public void deleteUsuari(Long id) {

        logger.info("Eliminant usuari {}", id);

        if (!usuariRepository.existsById(id)) {
            throw new UsuariNoTrobatException("error.usuari.no.trobat");
        }

        usuariRepository.deleteById(id);
        logger.info("Usuari {} eliminat correctament", id);
    }

    /**
     * Obté un usuari pel seu email.
     */
    public Usuari getUsuariByEmail(String email) {
        logger.info("Obtenint usuari amb email {}", email);

        return usuariRepository.findByEmail(email)
                .orElseThrow(() -> new UsuariNoTrobatException("error.usuari.no.trobat"));
    }

    /**
     * Obté l'entitat Usuari associada a l'ID indicat.
     */
    private Usuari getUsuariEntity(Long id) {
        return usuariRepository.findById(id)
                .orElseThrow(() -> new UsuariNoTrobatException("error.usuari.no.trobat"));
    }

    private void validarNomUnic(String nom, Long idActual) {
        boolean existeix = (idActual == null)
                ? usuariRepository.existsByNomUsuari(nom)
                : usuariRepository.existsByNomUsuariAndIdNot(nom, idActual);

        if (existeix) {
            throw new UsuariJaExisteixException("error.usuari.nom.duplicat");
        }
    }

    private void validarEmailUnic(String email, Long idActual) {
        boolean existeix = (idActual == null)
                ? usuariRepository.existsByEmail(email)
                : usuariRepository.existsByEmailAndIdNot(email, idActual);

        if (existeix) {
            throw new UsuariJaExisteixException("error.usuari.email.duplicat");
        }
    }
}
