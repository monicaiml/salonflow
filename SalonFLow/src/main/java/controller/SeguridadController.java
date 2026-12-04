
package controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SeguridadController {

    @GetMapping("/api/csrf")
    public CsrfToken obtenerToken(CsrfToken token) {
        return token;
    }

    @GetMapping("/api/usuario/actual")
    public Map<String, String> obtenerUsuarioActual(Authentication authentication) {

        Map<String, String> datos = new HashMap<>();

        datos.put("usuario", authentication.getName());

        for (GrantedAuthority autoridad : authentication.getAuthorities()) {
            if (autoridad.getAuthority().startsWith("ROLE_")) {
                datos.put("rol", autoridad.getAuthority().substring(5));
                break;
            }
        }

        return datos;
    }
}
