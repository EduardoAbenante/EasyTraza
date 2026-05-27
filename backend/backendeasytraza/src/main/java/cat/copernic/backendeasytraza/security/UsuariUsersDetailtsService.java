package cat.copernic.backendeasytraza.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import cat.copernic.backendeasytraza.entities.Usuari;
import cat.copernic.backendeasytraza.repository.UsuariRepository;

@Service
public class UsuariUsersDetailtsService implements UserDetailsService{
    @Autowired
    private UsuariRepository usuariRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuari usuari = usuariRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuari no trobat"));

        return new UsuariUserDetails(usuari);
    }
}
