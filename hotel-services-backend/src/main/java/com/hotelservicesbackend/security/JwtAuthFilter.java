package com.hotelservicesbackend.security;

import com.hotelservicesbackend.repository.ReservationRepository;
import com.hotelservicesbackend.util.HotelTime;
import com.hotelservicesbackend.util.ReservationAccessPolicy;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsServiceImpl userDetailsService;
    private final ReservationRepository reservationRepository;

    public JwtAuthFilter(JwtUtil jwtUtil, UserDetailsServiceImpl userDetailsService,
                         ReservationRepository reservationRepository) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
        this.reservationRepository = reservationRepository;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");

        // Skip filter if no Bearer token
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        final String jwt = authHeader.substring(7);

        try {
            final String userEmail = jwtUtil.extractUsername(jwt);

            if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = userDetailsService.loadUserByUsername(userEmail);

                if (jwtUtil.isTokenValid(jwt, userDetails) && clientReservationIsActive(jwt)) {
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (Exception e) {
            // Token invalide ou expiré — on laisse passer sans authentification
            // Spring Security retournera 401 si la route est protégée
        }

        filterChain.doFilter(request, response);
    }

    private boolean clientReservationIsActive(String jwt) {
        if (!"CLIENT".equalsIgnoreCase(jwtUtil.extractRole(jwt))) {
            return true;
        }

        Long reservationId = jwtUtil.extractReservationId(jwt);
        if (reservationId != null) {
            return reservationRepository.findById(reservationId)
                    .map(reservation -> ReservationAccessPolicy.isActive(reservation, HotelTime.today()))
                    .orElse(false);
        }

        Long userId = jwtUtil.extractUserId(jwt);
        return userId != null && ReservationAccessPolicy.hasActiveReservation(
                reservationRepository.findByClient_IdUtilisateur(userId),
                HotelTime.today()
        );
    }
}

