package cat.copernic.backendeasytraza.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import cat.copernic.backendeasytraza.entities.Usuari;

public class UsuariUserDetails implements UserDetails {
    private final Usuari usuari;

    public UsuariUserDetails(Usuari usuari) {
        this.usuari = usuari;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        String role = usuari.getEsAdmin() ? "ROLE_ADMIN" : "ROLE_USER";
        return List.of(new SimpleGrantedAuthority(role));
    }

    @Override
    public String getPassword() {
        return usuari.getPassword();
    }

    @Override
    public String getUsername() {
        return usuari.getEmail();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

}
