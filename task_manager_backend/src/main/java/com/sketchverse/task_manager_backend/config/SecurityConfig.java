package com.sketchverse.task_manager_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.sketchverse.task_manager_backend.filter.JwtFilter;

//this configuration file is a one time doable thing. You do it once in your application, you dont need to worry about it
//or keep changing it later

@Configuration
@EnableWebSecurity //tells spring that we dont want the default security it provides and we want to make our own
public class SecurityConfig {

    //creating an object for UserDetailsService
    private final UserDetailsService userDetailsService;
    //creating jwtFilter object
    private final JwtFilter jwtFilter;

    public SecurityConfig(UserDetailsService userDetailsService, JwtFilter jwtFilter)
    {
        this.userDetailsService = userDetailsService;
        this.jwtFilter = jwtFilter; 
    }


    //always create a bean so that dependency injection can be performed
    @Bean
    //our own custom SecurityFilterChain that we want to configure
    public SecurityFilterChain securityFilterChain(HttpSecurity httpRequest, OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler) throws Exception
    {
        httpRequest.csrf(customizer -> customizer.disable()); //disabling the csrf
        
        //this means that we every request should be authenticated and authorized
        httpRequest.authorizeHttpRequests(request -> request
            .requestMatchers(HttpMethod.POST, "/api/login", "/api/register")
            .permitAll()
            .requestMatchers(HttpMethod.GET, "/api/users", "/api/tasks")
            .hasRole("ADMIN")
            .requestMatchers("/error")
            .permitAll()
            .anyRequest().authenticated());
        
        //enabling custom login form provided by Spring Security. Cannot be used when our http is stateless
        //httpRequest.formLogin(Customizer.withDefaults());

        //httpBasic creates a pop up to enter username and password when our http is stateless as default login form cannot be used
        httpRequest.httpBasic(Customizer.withDefaults());
        
        //this is what helps clients log in using OAuth2 and retrieve the email and the name
        httpRequest.oauth2Login(oauth -> oauth
        .successHandler(oAuth2LoginSuccessHandler));

        //we make our http stateless so that we dont need to worry about the session id during each request
        httpRequest.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        //for every request we get a new session id, and session management takes care of that
        
        //before building we add the jwt filter before the UsernamePasswordAuthentication filter
        httpRequest.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        //creates a SecurityFilterChain object
        return httpRequest.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder()
    {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    //we create a function for making an authentication provider that gets user details from the database
    public AuthenticationProvider authenticationProvider(UserDetailsService userDetailsService, PasswordEncoder passwordEncoder)
    {
        //authentication provider for database
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        //we provide the type of password encoding we want for authentication and authorization
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    //Authentication manager calls the authentication provider and takes care of the authenticationProvider object in the server
    @Bean AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception
    {
        return config.getAuthenticationManager();
    }
}
