package com.back.security;
import com.back.services.AuthenticationService;
import graphql.GraphQLException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;


@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final AuthenticationService authenticationService;


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI();

        if(path.contains("/auth/login")){
            filterChain.doFilter(request,response);
            return;
        }
        try {
            //Extraer de los headers
            String token = extractToken(request);

            if (token != null && authenticationService.isAccessToken(token)) {


                UserDetails userDetails = authenticationService.validateToken(token);


                //autenticacion de spring
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        userDetails, //principal: user authenticado
                        null,
                        userDetails.getAuthorities()
                );

                // aplicar la autenticaion al request
                // user autenticatdo => setearlo al contexto de autenticacion
                SecurityContextHolder.getContext().setAuthentication(authentication);

                //info extra => si es instancia de tan (si pq implemta la interfaz)
                //se setea en el request info extra de userId
                if (userDetails instanceof UserDetailsImpl) {
                    UUID id = ((UserDetailsImpl) userDetails).getId();
                    request.setAttribute("user_id", id);
                    log.info("user_id en el atributte request: {}", id);

                }
            }


        } catch (
                io.jsonwebtoken.ExpiredJwtException ex
        ) {
//            SecurityContextHolder.clearContext();
//            log.warn("Token expirado, inicie sesion de nuevo");
//            throw new CredentialsExpiredException("TOKEN_EXPIRED");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"message\": \"TOKEN_EXPIRED\"}");
            return;

        } catch (Exception ex) {
            log.warn("Excepcion filtro de Autorizacion: " + ex);
            SecurityContextHolder.clearContext();

        }

        filterChain.doFilter(request,response);

    }



    //Extraccion del token de los headers
    private String extractToken(HttpServletRequest request) {

        //De los headers obtenemos el Autho...
        String header = request.getHeader("Authorization");


        //Si dicho header es null o no empieza con Bearer, null
        if (header == null || !header.startsWith("Bearer ")) {
            return null;
        }

        //Si contiene algo entonces extraemos el valor de Bearer
        // Que seria el token ejm: Bearer token123 A token123
        return header.substring(7);
    }

    //No validar esto ...
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        String path = request.getServletPath();

        return path.startsWith("/auth/")
                || path.equals("/ws")
                || path.startsWith("/ws/");
    }





}

