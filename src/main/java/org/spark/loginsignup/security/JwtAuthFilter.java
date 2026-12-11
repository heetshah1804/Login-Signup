package org.spark.loginsignup.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component // Registers this guard as a Spring component
@RequiredArgsConstructor // Auto-injects jwtService and userDetailsService
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomerUserDetailService userDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,   // The incoming HTTP request (headers, URL, body)
            @NonNull HttpServletResponse response, // The outgoing HTTP response
            @NonNull FilterChain filterChain       // The chain of other filters leading to the Controller
    ) throws ServletException, IOException {

        // 1. Look for the "Authorization" header in the request
        final String authHeader = request.getHeader("Authorization");

        // 2. If there is no header OR it doesn't start with "Bearer ", let the request move on.
        // (If it's a public URL like /login, SecurityConfig will allow it. If it's protected, Spring will block it!)
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 3. Cut off the first 7 characters ("Bearer ") to grab the raw JWT string
        final String jwt = authHeader.substring(7);

        // 4. Read the student's email from inside the JWT
        final String userEmail = jwtService.extractUsername(jwt);

        // 5. If we found an email AND the user is not already marked as "logged in" for this request:
        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // Load the student's details from MySQL
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

            // 6. Verify the token signature and expiration date
            if (jwtService.isValid(jwt, userDetails)) {

                // 7. Create an official "VIP Pass" (Authentication token) for Spring Security
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null, // No password needed here; the JWT already proved who they are
                        userDetails.getAuthorities() // Carries their "ROLE_STUDENT" badge!
                );

                // Attach extra request info (like IP address/session details) to the VIP pass
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // 8. Put the VIP pass into Spring's SecurityContext!
                // Now Spring knows: "This request belongs to an authenticated STUDENT."
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // 9. Hand the request over to the next filter / Controller
        filterChain.doFilter(request, response);
    }
}