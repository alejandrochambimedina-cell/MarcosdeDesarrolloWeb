
package com.example.demo;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;

public class UsuarioPrincipal implements UserDetails, OidcUser {

    private final Usuario usuario;
    private final OidcUser googleUser;

    public UsuarioPrincipal(Usuario usuario) {
        this(usuario, null);
    }

    public UsuarioPrincipal(Usuario usuario, OidcUser googleUser) {
        this.usuario = usuario;
        this.googleUser = googleUser;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(
                new SimpleGrantedAuthority("ROLE_" + usuario.getRol()));
    }

    @Override
    public String getPassword() {
        return usuario.getClaveHash();
    }

    @Override
    public String getUsername() {
        return usuario.getCorreo();
    }

    @Override
    public String getName() {
        return usuario.getCorreo();
    }

    @Override
    public Map<String, Object> getAttributes() {
        return googleUser == null
                ? Map.of()
                : googleUser.getAttributes();
    }

    @Override
    public Map<String, Object> getClaims() {
        return googleUser == null
                ? Map.of()
                : googleUser.getClaims();
    }

    @Override
    public OidcIdToken getIdToken() {
        return googleUser == null
                ? null
                : googleUser.getIdToken();
    }

    @Override
    public OidcUserInfo getUserInfo() {
        return googleUser == null
                ? null
                : googleUser.getUserInfo();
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
