package com.sketchverse.task_manager_backend.filter;

import java.io.IOException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import com.sketchverse.task_manager_backend.service.JWTService;
import com.sketchverse.task_manager_backend.service.MyUserDetailsService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JWTService jwtService;
    private final MyUserDetailsService myUserDetailsService;

    public JwtFilter(JWTService jwtService, MyUserDetailsService myUserDetailsService)
    {
        this.jwtService = jwtService;
        this.myUserDetailsService = myUserDetailsService;
    }

    // abstract method in the OncePerRequestFilter class
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws IOException, ServletException
    {
        //from client side we usually get bearer token in this format: Bearer ${your jwt token key}
        //to get this, we follow the following steps
        String authHeader = request.getHeader("Authorization");
        String token = null;
        String username = null;

        if(authHeader!=null && authHeader.startsWith("Bearer "))
        {
            token = authHeader.substring(7);
            //we need to decrypt the token to get the username from that
            username = jwtService.extractUsername(token);
        }
        
        //we check if usernameis not null and if the current user is not encrypted yet. If it is encrypted we dont need to do this step
        if(username !=null && SecurityContextHolder.getContext().getAuthentication() == null)
        {
             //we check for the validaton of the token now
             //for that we need a UserDetails object that gets data from the database, and this is how we do it:
             UserDetails userDetails = myUserDetailsService.loadUserByUsername(username);
             //then we pass this object to the validateToken method in JWTService.java class
             if(jwtService.validateToken(token, userDetails))
             {
                //if we get into this, then the token is valid, and that means we can pass it on to the next filter that is UsernamePasswordAuthenticationFilter
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                //we inform the authDetails about the request we have
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                //then we give the authentication to the SecurityContextHolder to authenticate with the value of authToken
                SecurityContextHolder.getContext().setAuthentication(authToken);
             }
        }

        //now since the jwt filter is over, we will tell the filter chain to go to the next request
        filterChain.doFilter(request, response);
    }

}
