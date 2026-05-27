package cat.copernic.backendeasytraza.business;

import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import cat.copernic.backendeasytraza.dto.AlbaraProveidorCreateDTO;
import cat.copernic.backendeasytraza.dto.AlbaraProveidorDTO;
import cat.copernic.backendeasytraza.dto.LiniaProveidorCreateDTO;
import cat.copernic.backendeasytraza.entities.*;
import cat.copernic.backendeasytraza.enums.EstatLot;
import cat.copernic.backendeasytraza.exceptions.albara.AlbaraProveidorNoEditableException;
import cat.copernic.backendeasytraza.exceptions.albara.AlbaraProveidorNoTrobatException;
import cat.copernic.backendeasytraza.exceptions.materiaPrimera.MateriaPrimeraNoTrobadaException;
import cat.copernic.backendeasytraza.exceptions.proveidor.ProveidorNoTrobatException;
import cat.copernic.backendeasytraza.exceptions.usuari.UsuariNoIdentificatException;
import cat.copernic.backendeasytraza.exceptions.usuari.UsuariNoTrobatException;
import cat.copernic.backendeasytraza.mapper.AlbaraProveidorMapper;
import cat.copernic.backendeasytraza.repository.AlbaraProveidorRepository;
import cat.copernic.backendeasytraza.repository.LotProveidorRepository;
import cat.copernic.backendeasytraza.repository.MateriaPrimeraRepository;
import cat.copernic.backendeasytraza.repository.ProveidorRepository;
import cat.copernic.backendeasytraza.repository.UsuariRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;

/**
 * Servei encarregat de gestionar els albarans de proveïdor.
 *
 * <p>Inclou les operacions principals:</p>
 * <ul>
 *   <li>Creació d'albarans i línies associades</li>
 *   <li>Actualització d'albarans i recalcul de lots</li>
 *   <li>Validació d'estats de lots per garantir la traçabilitat</li>
 *   <li>Consulta i eliminació d'albarans</li>
 *   <li>Identificació de l'operari (web o Android)</li>
 * </ul>
 */
@Service
public class AlbaraProveidorService {

    private static final Logger logger = LoggerFactory.getLogger(AlbaraProveidorService.class);

    @Autowired private AlbaraProveidorRepository albaraRepo;
    @Autowired private ProveidorService proveidorService;
    @Autowired private MateriaPrimeraService materiaService;
    @Autowired private LotProveidorRepository lotRepo;
    @Autowired private AlbaraProveidorMapper mapper;
    @Autowired private ProveidorRepository proveidorRepository;
    @Autowired private MateriaPrimeraRepository materiaRepository;
    @Autowired private UsuariRepository usuariRepo;

    /**
     * Crea un nou albarà de proveïdor, genera les seves línies i actualitza o crea
     * els lots associats.
     *
     * @param dto dades necessàries per crear l'albarà
     * @param request petició HTTP per identificar l'operari
     * @return l'albarà creat en format DTO
     *
     * @throws ProveidorNoTrobatException si el proveïdor no existeix
     * @throws MateriaPrimeraNoTrobadaException si alguna matèria primera no existeix
     * @throws UsuariNoIdentificatException si no es pot identificar l'operari
     */
    public AlbaraProveidorDTO createAlbara(AlbaraProveidorCreateDTO dto, HttpServletRequest request) {

        logger.info("Creant albarà proveïdor {}", dto.getProveidorId());

        Proveidor proveidor = proveidorService.getProveidorEntity(dto.getProveidorId());

        AlbaraProveidor albara = new AlbaraProveidor();
        albara.setProveidor(proveidor);
        albara.setDataRecepcio(dto.getDataRecepcio());
        albara.setOperari(getOperari(request));

        List<LiniaProveidor> linies = new ArrayList<>();

        for (LiniaProveidorCreateDTO l : dto.getLinies()) {

            MateriaPrimera mp = materiaService.getMateriaEntity(l.getMateriaPrimeraId());

            LotProveidor lot = lotRepo
                    .findByIdLotAndMateriaPrimera(l.getIdLot(), mp)
                    .orElseGet(() -> crearNouLot(mp, l));

            lot.setQuantitat(lot.getQuantitat() + l.getQuantitat());

            if (lot.getEstat() == null || lot.getEstat() == EstatLot.TANCAT) {
                lot.setEstat(EstatLot.STOCK);
            }

            lotRepo.save(lot);

            LiniaProveidor linia = new LiniaProveidor();
            linia.setAlbara(albara);
            linia.setLot(lot);
            linia.setQuantitat(l.getQuantitat());
            linia.setUnitat(l.getUnitat());

            linies.add(linia);
        }

        albara.setLinies(linies);

        AlbaraProveidor saved = albaraRepo.save(albara);

        logger.info("Albarà proveïdor creat id={}", saved.getId());

        return mapper.toDTO(saved);
    }

    /**
     * Actualitza un albarà existent, recalculant les línies i actualitzant els lots.
     *
     * @param id identificador de l'albarà
     * @param dto noves dades
     * @param request petició HTTP per identificar l'operari
     * @return albarà actualitzat
     *
     * @throws ProveidorNoTrobatException si el proveïdor no existeix
     * @throws MateriaPrimeraNoTrobadaException si alguna matèria primera no existeix
     * @throws AlbaraProveidorNoEditableException si algun lot no és editable
     * @throws AlbaraProveidorNoTrobatException si l'albarà no existeix
     */
    @Transactional
    public AlbaraProveidorDTO updateAlbara(Long id, AlbaraProveidorCreateDTO dto, HttpServletRequest request) {

        AlbaraProveidor albara = getAlbaraEntity(id);

        validarLotsEditables(albara);

        Proveidor proveidor = proveidorRepository
                .findById(dto.getProveidorId())
                .orElseThrow(() -> new ProveidorNoTrobatException("error.proveidor.no.trobat"));

        albara.setProveidor(proveidor);
        albara.setDataRecepcio(dto.getDataRecepcio());

        albara.getLinies().clear();
        albaraRepo.saveAndFlush(albara);

        for (LiniaProveidorCreateDTO l : dto.getLinies()) {

            MateriaPrimera mp = materiaRepository
                    .findById(l.getMateriaPrimeraId())
                    .orElseThrow(() -> new MateriaPrimeraNoTrobadaException("error.materia.no.trobada"));

            LotProveidor lot = lotRepo
                    .findByIdLotAndMateriaPrimera(l.getIdLot(), mp)
                    .orElseGet(() -> crearNouLot(mp, l));

            lot.setQuantitat(lot.getQuantitat() + l.getQuantitat());
            lotRepo.save(lot);

            LiniaProveidor linia = new LiniaProveidor();
            linia.setAlbara(albara);
            linia.setLot(lot);
            linia.setQuantitat(l.getQuantitat());
            linia.setUnitat(l.getUnitat());

            albara.getLinies().add(linia);
        }

        AlbaraProveidor saved = albaraRepo.save(albara);
        return mapper.toDTO(saved);
    }

    /** Retorna un albarà pel seu ID. */
    public AlbaraProveidorDTO get(Long id) {
        return mapper.toDTO(
                albaraRepo.findById(id)
                        .orElseThrow(() -> new AlbaraProveidorNoTrobatException("error.albara.proveidor.no.trobat"))
        );
    }

    /** Retorna tots els albarans existents. */
    public List<AlbaraProveidorDTO> getAll() {
        List<AlbaraProveidorDTO> result = new ArrayList<>();
        for (AlbaraProveidor a : albaraRepo.findAll()) {
            result.add(mapper.toDTO(a));
        }
        return result;
    }

    /** Retorna albarans filtrats segons paràmetres opcionals. */
    public List<AlbaraProveidorDTO> getAll(String id, String proveidor, String materia, LocalDate dataInici, LocalDate dataFi) {
        List<AlbaraProveidorDTO> result = new ArrayList<>();

        List<AlbaraProveidor> llista = albaraRepo.filtrarAlbarans(id, proveidor, materia, dataInici, dataFi);

        for (AlbaraProveidor a : llista) {
            result.add(mapper.toDTO(a));
        }

        return result;
    }

    /** Elimina un albarà si tots els seus lots són editables. */
    public void delete(Long id) {
        AlbaraProveidor a = getAlbaraEntity(id);
        validarLotsEditables(a);
        albaraRepo.delete(a);
    }

    /** Obté l'entitat d'un albarà pel seu ID. */
    private AlbaraProveidor getAlbaraEntity(Long id) {
        return albaraRepo.findById(id)
                .orElseThrow(() -> new AlbaraProveidorNoTrobatException("error.albara.proveidor.no.trobat"));
    }

    /** Valida que tots els lots associats siguin editables. */
    private void validarLotsEditables(AlbaraProveidor albara) {
        boolean teLotsNoEditables = albara.getLinies().stream()
                .map(LiniaProveidor::getLot)
                .anyMatch(lot -> lot.getEstat() == EstatLot.OBERT || lot.getEstat() == EstatLot.TANCAT);

        if (teLotsNoEditables) {
            throw new AlbaraProveidorNoEditableException("error.albara.proveidor.no.editable");
        }
    }

    /** Crea un nou lot per una matèria primera. */
    private LotProveidor crearNouLot(MateriaPrimera mp, LiniaProveidorCreateDTO l) {
        LotProveidor nou = new LotProveidor();
        nou.setIdLot(l.getIdLot());
        nou.setMateriaPrimera(mp);
        nou.setEstat(EstatLot.STOCK);
        nou.setQuantitat(0.0);
        nou.setActiu(true);
        nou.setDataObertura(null);
        nou.setDataTancament(null);
        nou.setDataCaducitat(l.getDataCaducitat());
        return lotRepo.save(nou);
    }

    /** Identifica l'operari (web o Android). */
    private Usuari getOperari(HttpServletRequest request) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            String email = auth.getName();
            return usuariRepo.findByEmail(email)
                    .orElseThrow(() -> new UsuariNoTrobatException("error.usuari.email.no.trobat"));
        }

        String userIdHeader = request.getHeader("X-User-Id");
        if (userIdHeader != null) {
            return usuariRepo.findById(Long.valueOf(userIdHeader))
                    .orElseThrow(() -> new UsuariNoTrobatException("error.usuari.id.no.trobat"));
        }

        throw new UsuariNoIdentificatException("error.usuari.no.identificat");
    }
}
