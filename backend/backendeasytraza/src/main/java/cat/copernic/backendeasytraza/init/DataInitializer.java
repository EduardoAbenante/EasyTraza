package cat.copernic.backendeasytraza.init;

import cat.copernic.backendeasytraza.entities.Usuari;
import cat.copernic.backendeasytraza.repository.UsuariRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UsuariRepository usuariRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        crearUsuariPerDefecte("admin", "admin@admin.com", "123", true);
        crearUsuariPerDefecte("usuari", "usuari@usuari.com", "123", false);
    }

    private void crearUsuariPerDefecte(String nom, String email, String password, boolean esAdmin) {

        boolean existeEmail = usuariRepository.existsByEmail(email);
        if (!existeEmail) {
            Usuari u = new Usuari();
            u.setNomUsuari(nom);
            u.setEmail(email);
            u.setPassword(passwordEncoder.encode(password));
            u.setEsAdmin(esAdmin);
            usuariRepository.save(u);

            System.out.println("Usuari creat: " + email + " (admin=" + esAdmin + ")");
        } else {
            System.out.println("Usuari ja existeix: " + email + " o nomUsuari=" + nom);
        }
    }

}
