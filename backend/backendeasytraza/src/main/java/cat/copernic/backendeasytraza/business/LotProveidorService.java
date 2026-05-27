package cat.copernic.backendeasytraza.business;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import cat.copernic.backendeasytraza.dto.LotObrirPreviewDTO;
import cat.copernic.backendeasytraza.dto.LotProveidorCreateDTO;
import cat.copernic.backendeasytraza.dto.LotProveidorDTO;
import cat.copernic.backendeasytraza.entities.LotProveidor;
import cat.copernic.backendeasytraza.entities.MateriaPrimera;
import cat.copernic.backendeasytraza.entities.Usuari;
import cat.copernic.backendeasytraza.enums.EstatLot;
import cat.copernic.backendeasytraza.exceptions.lots.LotCreacioException;
import cat.copernic.backendeasytraza.exceptions.lots.LotJaExisteixException;
import cat.copernic.backendeasytraza.exceptions.lots.LotJaObertException;
import cat.copernic.backendeasytraza.exceptions.lots.LotNoObertException;
import cat.copernic.backendeasytraza.exceptions.lots.LotProveidorNoTrobatException;
import cat.copernic.backendeasytraza.exceptions.usuari.UsuariNoIdentificatException;
import cat.copernic.backendeasytraza.exceptions.usuari.UsuariNoTrobatException;
import cat.copernic.backendeasytraza.mapper.LotProveidorMapper;
import cat.copernic.backendeasytraza.repository.LotProveidorRepository;
import cat.copernic.backendeasytraza.repository.UsuariRepository;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Servei encarregat de gestionar els lots de proveïdor.
 *
 * <p>
 * Inclou:
 * </p>
 * <ul>
 * <li>Creació de lots</li>
 * <li>Obertura i tancament</li>
 * <li>Consulta i filtratge</li>
 * <li>Gestió d'operaris i traçabilitat</li>
 * </ul>
 */
@Service
public class LotProveidorService {

    private static final Logger logger = LoggerFactory.getLogger(LotProveidorService.class);

    @Autowired
    private LotProveidorRepository lotRepo;

    @Autowired
    private LotProveidorMapper lotMapper;

    @Autowired
    private UsuariRepository usuariRepo;

    /**
     * Crea un nou lot després de validar que no existeix.
     *
     * @param dto dades del lot
     * @return lot creat en format DTO
     *
     * @throws LotJaExisteixException si el lot ja existeix
     * @throws LotCreacioException    si hi ha un error de persistència
     */
    public LotProveidorDTO addLotProveidor(LotProveidorCreateDTO dto) {

        LotProveidor nou = lotMapper.toEntity(dto);
        logger.info("Creant lot {}", nou.getIdLot());

        validarLotUnic(nou.getIdLot());

        try {
            LotProveidor guardat = lotRepo.save(nou);
            return lotMapper.toDTO(guardat);

        } catch (DataIntegrityViolationException e) {
            logger.error("Error de integritat creant lot {}", nou.getIdLot(), e);
            throw new LotCreacioException("error.lot.creacio", e);
        }
    }

    /**
     * Retorna tots els lots existents.
     */
    public List<LotProveidorDTO> getAllLots() {

        logger.info("Obtenint tots els lots");

        List<LotProveidor> llista = lotRepo.findAll();
        List<LotProveidorDTO> result = new ArrayList<>();

        for (LotProveidor lot : llista) {
            result.add(lotMapper.toDTO(lot));
        }

        return result;
    }

    /**
     * Retorna informació prèvia abans d'obrir un lot.
     *
     * @param id identificador del lot
     * @return informació sobre si hi ha un lot obert anterior
     */
    public LotObrirPreviewDTO preObrirLot(Long id) {

        LotProveidor lot = getLotEntity(id);
        var materia = lot.getMateriaPrimera();

        List<LotProveidor> oberts = lotRepo.findByEstatAndMateriaPrimera(
                EstatLot.OBERT, materia);

        return oberts.stream()
                .filter(l -> !l.getId().equals(id))
                .findFirst()
                .map(l -> {
                    LotObrirPreviewDTO dto = new LotObrirPreviewDTO();
                    dto.setHiHaLotAnterior(true);
                    dto.setLotAnteriorId(l.getId());
                    dto.setLotAnteriorIdLot(l.getIdLot());
                    return dto;
                })
                .orElseGet(() -> {
                    LotObrirPreviewDTO dto = new LotObrirPreviewDTO();
                    dto.setHiHaLotAnterior(false);
                    return dto;
                });
    }

    /**
     * Confirma l'obertura d'un lot.
     *
     * @param id      identificador del lot
     * @param request petició HTTP per identificar l'operari
     *
     * @throws LotJaObertException si el lot ja està obert
     */
    public void confirmarObrirLot(Long id, HttpServletRequest request) {

        LotProveidor lot = getLotEntity(id);

        if (lot.getEstat() == EstatLot.OBERT) {
            throw new LotJaObertException("error.lot.ja.obert");
        }

        Usuari operari = getOperari(request);

        List<LotProveidor> oberts = lotRepo.findByEstatAndMateriaPrimera(
                EstatLot.OBERT, lot.getMateriaPrimera());

        for (LotProveidor l : oberts) {
            if (!l.getId().equals(id)) {
                l.setEstat(EstatLot.TANCAT);
                l.setDataTancament(LocalDate.now());
                l.setOperariTancament(operari);
            }
        }

        lotRepo.saveAll(oberts);

        lot.setEstat(EstatLot.OBERT);
        lot.setDataObertura(LocalDate.now());
        lot.setOperariObertura(operari);

        lotRepo.save(lot);
    }

    /**
     * Tanca un lot obert.
     *
     * @param id      identificador del lot
     * @param request petició HTTP per identificar l'operari
     *
     * @throws LotNoObertException si el lot no està obert
     */
    public void tancarLot(Long id, HttpServletRequest request) {

        LotProveidor lot = getLotEntity(id);

        if (lot.getEstat() != EstatLot.OBERT) {
            throw new LotNoObertException("error.lot.no.obert");
        }

        Usuari operari = getOperari(request);

        lot.setEstat(EstatLot.TANCAT);
        lot.setDataTancament(LocalDate.now());
        lot.setOperariTancament(operari);

        lotRepo.save(lot);
    }

    /**
     * Retorna un lot existent o el crea si no existeix.
     */
    public LotProveidor findOrCreateLot(MateriaPrimera mp, String idLot) {

        return lotRepo.findByIdLotAndMateriaPrimera(idLot, mp)
                .orElseGet(() -> {

                    LotProveidor lot = new LotProveidor();
                    lot.setIdLot(idLot);
                    lot.setMateriaPrimera(mp);
                    lot.setEstat(EstatLot.STOCK);
                    lot.setQuantitat(0.0);
                    lot.setActiu(true);

                    return lotRepo.save(lot);
                });
    }

    /**
     * Retorna tots els lots associats a una matèria primera.
     */
    public List<LotProveidorDTO> getLotsByMateria(Long idMateria) {

        List<LotProveidor> lots = lotRepo.findByMateriaPrimeraId(idMateria);

        List<LotProveidorDTO> result = new ArrayList<>();
        for (LotProveidor lot : lots) {
            result.add(lotMapper.toDTO(lot));
        }

        return result;
    }

    /**
     * Filtra lots segons diversos criteris.
     */
    public List<LotProveidorDTO> filtrarLots(
            String idLot,
            String estatStr,
            String materia,
            LocalDate dataInici,
            LocalDate dataFi) {

        String idLotFiltre = (idLot != null && !idLot.isBlank()) ? idLot.trim() : null;
        String materiaFiltre = (materia != null && !materia.isBlank()) ? materia.trim() : null;
        EstatLot estat = parseEstat(estatStr);

        List<LotProveidor> lots = lotRepo.filtrarLots(
                idLotFiltre, estat, materiaFiltre, dataInici, dataFi);

        return lotMapper.toDTOList(lots);
    }
    /**
     * Obté un lot per ID.
     */
    private LotProveidor getLotEntity(Long id) {
        return lotRepo.findById(id)
                .orElseThrow(() -> new LotProveidorNoTrobatException("error.lot.no.trobat"));
    }

    /**
     * Valida que un lot no existeixi.
     */
    private void validarLotUnic(String idLot) {
        if (lotRepo.existsByIdLot(idLot)) {
            throw new LotJaExisteixException("error.lot.ja.existeix");
        }
    }

    private EstatLot parseEstat(String estatStr) {
        if (estatStr == null || estatStr.isBlank())
            return null;

        try {
            return EstatLot.valueOf(estatStr);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Obté l'usuari operari des del context de seguretat o des de la capçalera.
     */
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
