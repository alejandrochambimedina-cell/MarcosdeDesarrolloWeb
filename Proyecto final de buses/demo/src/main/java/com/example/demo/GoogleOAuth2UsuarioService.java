package com.example.demo;

import java.util.Map;
import java.util.UUID;

import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

@Service
public class GoogleOAuth2UsuarioService extends OidcUserService {

    private final UsuarioService usuarioService;

    public GoogleOAuth2UsuarioService(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest request)
            throws OAuth2AuthenticationException {

        OidcUser usuarioGoogle = super.loadUser(request);

        Map<String, Object> datos = usuarioGoogle.getAttributes();

        String correo = (String) datos.get("email");
        String nombres = (String) datos.get("given_name");
        String apellidos = (String) datos.get("family_name");
        Boolean correoVerificado = (Boolean) datos.get("email_verified");

        if (correo == null || !Boolean.TRUE.equals(correoVerificado)) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("invalid_email", "Google no verificó el correo electrónico.", null));
        }

        if (nombres == null || nombres.isBlank()) {
            nombres = (String) datos.get("name");
        }

        if (nombres == null || nombres.isBlank()) {
            nombres = "Usuario";
        }

        if (apellidos == null || apellidos.isBlank()) {
            apellidos = "Usuario Google";
        }

        Usuario usuario = usuarioService.existeCorreo(correo)
                ? usuarioService.buscarPorCorreo(correo)
                : usuarioService.registrar(
                        nombres,
                        apellidos,
                        correo,
                        UUID.randomUUID().toString());

        return new UsuarioPrincipal(usuario, usuarioGoogle);
    }
}
