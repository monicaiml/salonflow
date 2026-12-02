package salonflow.backend;

import dao.UsuarioDAO;
import modelo.Usuario;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

@Configuration
public class SeguridadConfig {

    // Cifrado de contraseñas
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Buscar usuarios en PostgreSQL
    @Bean
    public UserDetailsService userDetailsService() {

        UsuarioDAO usuarioDAO = new UsuarioDAO();

        return nombreUsuario -> {

            Usuario usuario = usuarioDAO.buscarPorNombre(nombreUsuario);

            if (usuario == null) {
                throw new UsernameNotFoundException("Usuario no encontrado");
            }

            return User.withUsername(usuario.getNombre_usuario())
                    .password(usuario.getPassword())
                    .roles("ADMIN")
                    .build();
        };
    }

    // Configuración de acceso
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                "/login.html",
                "/api/csrf",
                "/css/**",
                "/js/**",
                "/logo/**",
                "/error"
            ).permitAll()
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login.html")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login.html?error")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/login.html?logout")
                .permitAll()
            );

        return http.build();
    }
}