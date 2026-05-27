package cat.copernic.backendeasytraza.init;

import cat.copernic.backendeasytraza.entities.*;
import cat.copernic.backendeasytraza.enums.EstatAlbaraClient;
import cat.copernic.backendeasytraza.enums.EstatLot;
import cat.copernic.backendeasytraza.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class DataInitializerCompleto implements CommandLineRunner {

    private final MateriaPrimeraRepository materiaRepo;
    private final LotProveidorRepository lotRepo;
    private final ClientRepository clientRepo;
    private final ProducteRepository producteRepo;
    private final AlbaraClientRepository albaraClientRepo;
    private final LiniaClientRepository liniaClientRepo;
    private final ProveidorRepository proveidorRepo;
    private final AlbaraProveidorRepository albaraProvRepo;
    private final LiniaProveidorRepository liniaProvRepo;
    private final UsuariRepository usuariRepo;

    public DataInitializerCompleto(
            MateriaPrimeraRepository materiaRepo,
            LotProveidorRepository lotRepo,
            ClientRepository clientRepo,
            ProducteRepository producteRepo,
            AlbaraClientRepository albaraClientRepo,
            LiniaClientRepository liniaClientRepo,
            ProveidorRepository proveidorRepo,
            AlbaraProveidorRepository albaraProvRepo,
            LiniaProveidorRepository liniaProvRepo,
            UsuariRepository usuariRepo) {

        this.materiaRepo = materiaRepo;
        this.lotRepo = lotRepo;
        this.clientRepo = clientRepo;
        this.producteRepo = producteRepo;
        this.albaraClientRepo = albaraClientRepo;
        this.liniaClientRepo = liniaClientRepo;
        this.proveidorRepo = proveidorRepo;
        this.albaraProvRepo = albaraProvRepo;
        this.liniaProvRepo = liniaProvRepo;
        this.usuariRepo = usuariRepo;
    }

    @Override
    public void run(String... args) throws Exception {

        if (materiaRepo.count() > 0)
            return;

        // ---------------------------------------------------------
        // 0. USUARIS
        // ---------------------------------------------------------
        Usuari admin = usuariRepo.save(new Usuari("admin", true, "admin@test.com", "1234"));
        Usuari op1 = usuariRepo.save(new Usuari("operari1", false, "op1@test.com", "1234"));
        Usuari op2 = usuariRepo.save(new Usuari("operari2", false, "op2@test.com", "1234"));

        // ---------------------------------------------------------
        // 1. MATÈRIES PRIMERES (20)
        // ---------------------------------------------------------
        List<MateriaPrimera> materias = materiaRepo.saveAll(List.of(
                new MateriaPrimera("Farina"), new MateriaPrimera("Sucre"), new MateriaPrimera("Sal"),
                new MateriaPrimera("Oli"), new MateriaPrimera("Llevat"), new MateriaPrimera("Xocolata"),
                new MateriaPrimera("Aigua"), new MateriaPrimera("Mel"), new MateriaPrimera("Ametlla"),
                new MateriaPrimera("Avellana"), new MateriaPrimera("Mantega"), new MateriaPrimera("Ou"),
                new MateriaPrimera("Llet"), new MateriaPrimera("Cacau"), new MateriaPrimera("Canyella"),
                new MateriaPrimera("Vainilla"), new MateriaPrimera("Sèsam"), new MateriaPrimera("Pipes"),
                new MateriaPrimera("Nous"), new MateriaPrimera("Panses")));

        // ---------------------------------------------------------
        // 2. PROVEÏDORS (6)
        // ---------------------------------------------------------
        List<Proveidor> proveidors = proveidorRepo.saveAll(List.of(
                new Proveidor("Molins SA", "A11111111", "C/ Major 1", "Cap"),
                new Proveidor("Dulces SL", "B22222222", "C/ Dolça 22", "Cap"),
                new Proveidor("Forns SA", "C33333333", "C/ Forn 5", "Cap"),
                new Proveidor("Ingredients SL", "D44444444", "C/ Gust 10", "Cap"),
                new Proveidor("Natural SA", "E55555555", "C/ Natura 8", "Cap"),
                new Proveidor("Premium SL", "F66666666", "C/ Qualitat 3", "Cap")));

        // ---------------------------------------------------------
        // 3. PRODUCTES FINALS (10)
        // ---------------------------------------------------------
        List<Producte> productes = producteRepo.saveAll(List.of(
                new Producte(null, "Pa", "Pa de pagès"),
                new Producte(null, "Coca", "Coca dolça"),
                new Producte(null, "Galeta", "Galeta artesana"),
                new Producte(null, "Croissant", "Croissant de mantega"),
                new Producte(null, "Magdalena", "Magdalena casolana"),
                new Producte(null, "Pa integral", "Pa 100% integral"),
                new Producte(null, "Pa de motlle", "Motlle blanc"),
                new Producte(null, "Brownie", "Brownie de xocolata"),
                new Producte(null, "Ensaimada", "Ensaimada mallorquina"),
                new Producte(null, "Donut", "Donut de sucre")));

        // ---------------------------------------------------------
        // 4. CLIENTS (3)
        // ---------------------------------------------------------
        List<Client> clients = clientRepo.saveAll(List.of(
                new Client(null, "Joan", "Garcia", "12345678A", 600111222, "joan@test.com", null),
                new Client(null, "Maria", "Lopez", "87654321B", 600333444, "maria@test.com", null),
                new Client(null, "Pau", "Serra", "11223344C", 600555666, "pau@test.com", null)));

        // ---------------------------------------------------------
        // 5. LOTS DE PROVEÏDOR (30 fijos)
        // ---------------------------------------------------------
        LotProveidor lot1 = new LotProveidor();
        lot1.setIdLot("LOT-1");
        lot1.setMateriaPrimera(materias.get(0));
        lot1.setQuantitat(100.0);
        lot1.setEstat(EstatLot.STOCK);
        lot1.setDataObertura(LocalDate.now().minusDays(20));
        lot1.setOperariObertura(op1);
        lotRepo.save(lot1);

        LotProveidor lot2 = new LotProveidor();
        lot2.setIdLot("LOT-2");
        lot2.setMateriaPrimera(materias.get(1));
        lot2.setQuantitat(150.0);
        lot2.setEstat(EstatLot.STOCK);
        lot2.setDataObertura(LocalDate.now().minusDays(19));
        lot2.setOperariObertura(op2);
        lotRepo.save(lot2);

        LotProveidor lot3 = new LotProveidor();
        lot3.setIdLot("LOT-3");
        lot3.setMateriaPrimera(materias.get(2));
        lot3.setQuantitat(80.0);
        lot3.setEstat(EstatLot.OBERT);
        lot3.setDataObertura(LocalDate.now().minusDays(18));
        lot3.setOperariObertura(op1);
        lotRepo.save(lot3);

        LotProveidor lot4 = new LotProveidor();
        lot4.setIdLot("LOT-4");
        lot4.setMateriaPrimera(materias.get(3));
        lot4.setQuantitat(120.0);
        lot4.setEstat(EstatLot.TANCAT);
        lot4.setDataObertura(LocalDate.now().minusDays(17));
        lot4.setDataTancament(LocalDate.now().minusDays(10));
        lot4.setOperariObertura(op2);
        lot4.setOperariTancament(op2);
        lotRepo.save(lot4);

        LotProveidor lot5 = new LotProveidor();
        lot5.setIdLot("LOT-5");
        lot5.setMateriaPrimera(materias.get(4));
        lot5.setQuantitat(200.0);
        lot5.setEstat(EstatLot.STOCK);
        lot5.setDataObertura(LocalDate.now().minusDays(16));
        lot5.setOperariObertura(op1);
        lotRepo.save(lot5);

        // ---------------------------------------------------------
        // 6. ALBARANS DE PROVEÏDOR (5 × 3 línies)
        // ---------------------------------------------------------

        // Los lotes creados previamente:
        List<LotProveidor> lots = List.of(lot1, lot2, lot3, lot4, lot5);

        // AP1 — editable
        crearAlbaraProveidor(proveidors.get(0), op1, List.of(
            new Object[]{lot1, 20.0},
            new Object[]{lot2, 15.0},
            new Object[]{lot5, 10.0}
        ));

        // AP2 — editable
        crearAlbaraProveidor(proveidors.get(1), op2, List.of(
            new Object[]{lot2, 30.0},
            new Object[]{lot1, 12.0},
            new Object[]{lot5, 18.0}
        ));

        // AP3 — NO editable (usa Obert)
        crearAlbaraProveidor(proveidors.get(2), op1, List.of(
            new Object[]{lot3, 25.0},
            new Object[]{lot1, 10.0},
            new Object[]{lot2, 5.0}
        ));

        // AP4 — NO editable (usa Tancat)
        crearAlbaraProveidor(proveidors.get(3), op2, List.of(
            new Object[]{lot4, 40.0},
            new Object[]{lot2, 10.0},
            new Object[]{lot1, 8.0}
        ));

        // AP5 — mixto
        crearAlbaraProveidor(proveidors.get(4), op1, List.of(
            new Object[]{lot5, 22.0},
            new Object[]{lot3, 14.0},
            new Object[]{lot2, 9.0}
        ));

        // ---------------------------------------------------------
        // 7. ALBARANS DE CLIENT (5 × 5 línies)
        // ---------------------------------------------------------
        crearAlbaraClient(clients.get(0), LocalDate.now().minusDays(5), List.of(
            new Object[]{productes.get(0), 10},
            new Object[]{productes.get(1), 5},
            new Object[]{productes.get(3), 12},
            new Object[]{productes.get(5), 7},
            new Object[]{productes.get(8), 3}
        ));

        crearAlbaraClient(clients.get(1), LocalDate.now().minusDays(4), List.of(
            new Object[]{productes.get(2), 8},
            new Object[]{productes.get(4), 6},
            new Object[]{productes.get(7), 10},
            new Object[]{productes.get(9), 4},
            new Object[]{productes.get(1), 3}
        ));

        crearAlbaraClient(clients.get(2), LocalDate.now().minusDays(3), List.of(
            new Object[]{productes.get(6), 15},
            new Object[]{productes.get(0), 5},
            new Object[]{productes.get(3), 9},
            new Object[]{productes.get(8), 6},
            new Object[]{productes.get(2), 4}
        ));

        crearAlbaraClient(clients.get(0), LocalDate.now().minusDays(2), List.of(
            new Object[]{productes.get(9), 12},
            new Object[]{productes.get(4), 7},
            new Object[]{productes.get(1), 9},
            new Object[]{productes.get(5), 11},
            new Object[]{productes.get(7), 8}
        ));

        crearAlbaraClient(clients.get(1), LocalDate.now().minusDays(1), List.of(
            new Object[]{productes.get(3), 14},
            new Object[]{productes.get(0), 6},
            new Object[]{productes.get(2), 10},
            new Object[]{productes.get(6), 4},
            new Object[]{productes.get(8), 5}
        ));

        
    }

    private void crearAlbaraProveidor(Proveidor prov, Usuari op, List<Object[]> linies) {
        AlbaraProveidor ap = new AlbaraProveidor();
        ap.setProveidor(prov);
        ap.setDataRecepcio(LocalDate.now().minusDays(5));
        ap.setOperari(op);
        ap = albaraProvRepo.save(ap);

        for (Object[] linia : linies) {
            LotProveidor lot = (LotProveidor) linia[0];
            Double quant = (Double) linia[1];

            LiniaProveidor lp = new LiniaProveidor();
            lp.setAlbara(ap);
            lp.setLot(lot);
            lp.setQuantitat(quant);
            lp.setUnitat("kg");
            liniaProvRepo.save(lp);
        }
    }

    private void crearAlbaraClient(Client client, LocalDate data, List<Object[]> linies) {
        AlbaraClient ac = new AlbaraClient();
        ac.setClient(client);
        ac.setDataProduccio(data);
        ac.setEstat(EstatAlbaraClient.NO_LLIURAT);
        ac = albaraClientRepo.save(ac);

        for (Object[] linia : linies) {
            Producte p = (Producte) linia[0];
            Integer quant = (Integer) linia[1];

            liniaClientRepo.save(new LiniaClient(null, ac, p, quant));
        }
    }

    

}

