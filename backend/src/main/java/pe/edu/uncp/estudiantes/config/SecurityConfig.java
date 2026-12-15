package pe.edu.uncp.estudiantes.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import pe.edu.uncp.estudiantes.security.JwtAuthenticationFilter;
import pe.edu.uncp.estudiantes.security.JwtService;
import pe.edu.uncp.estudiantes.security.RestAuthenticationEntryPoint;
import pe.edu.uncp.estudiantes.usuario.UsuarioRepository;

/**
 * API sin estado: /register y /login son públicos; todo lo demás exige un JWT válido.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService jwtService,
                                                   UsuarioRepository usuarios) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/register", "/login").permitAll()
                        .requestMatchers("/error").permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(e -> e.authenticationEntryPoint(new RestAuthenticationEntryPoint()))
                .addFilterBefore(new JwtAuthenticationFilter(jwtService, usuarios),
                        UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    /** Usuarios desde la base de datos (evita el usuario en memoria que Spring crea por defecto). */
    @Bean
    public UserDetailsService userDetailsService(UsuarioRepository usuarios) {
        return username -> usuarios.findByUsername(username)
                .map(u -> User.withUsername(u.getUsername()).password(u.getPassword()).roles("USER").build())
                .orElseThrow(() -> new UsernameNotFoundException(username));
    }
}
