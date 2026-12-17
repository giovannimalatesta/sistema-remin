package com.remin.common.security;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.remin.empleado.Empleado;
import com.remin.empleado.EmpleadoRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Valida el Bearer JWT en cada request y recarga el empleado para verificar que siga ACTIVO. */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    public static final String MSG_INACTIVO = "El usuario se encuentra inactivo. Contacte al gerente";

    private final JwtService jwtService;
    private final EmpleadoRepository empleadoRepo;
    private final RestAuthEntryPoint writer;

    public JwtAuthFilter(JwtService jwtService, EmpleadoRepository empleadoRepo, RestAuthEntryPoint writer) {
        this.jwtService = jwtService;
        this.empleadoRepo = empleadoRepo;
        this.writer = writer;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith("Bearer ")) {
            chain.doFilter(request, response);
            return;
        }
        String token = header.substring(7).trim();
        if (token.isEmpty() || "null".equalsIgnoreCase(token) || "undefined".equalsIgnoreCase(token)) {
            chain.doFilter(request, response);
            return;
        }

        Long empleadoId;
        try {
            empleadoId = jwtService.extraerEmpleadoId(token);
        } catch (JwtException e) {
            SecurityContextHolder.clearContext();
            chain.doFilter(request, response);
            return;
        }

        Empleado empleado = empleadoRepo.findById(empleadoId).orElse(null);
        if (empleado == null) {
            SecurityContextHolder.clearContext();
            chain.doFilter(request, response);
            return;
        }
        if (!empleado.isActivo()) {
            SecurityContextHolder.clearContext();
            writer.escribir(response, HttpStatus.UNAUTHORIZED, MSG_INACTIVO);
            return;
        }

        UsuarioAutenticado principal = new UsuarioAutenticado(
                empleado.getId(), empleado.getUsername(), empleado.getRol());
        var auth = new UsernamePasswordAuthenticationToken(
                principal, null, List.of(new SimpleGrantedAuthority("ROLE_" + empleado.getRol().name())));
        SecurityContextHolder.getContext().setAuthentication(auth);
        chain.doFilter(request, response);
    }
}
