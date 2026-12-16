package com.sketchverse.task_manager_backend.model;

import java.util.Collection;
import java.util.Collections;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

//class for the current user accessing application
//we create this because UserDetails is an interface and to return an object in UserDetailsService
//we need to create this UserPrinciple class
public class UserPrincipal implements UserDetails{

    //to get the username and password we need to create a reference of the User class
    private final User user;
    public UserPrincipal(User user)
    {
        this.user = user;
    }

    //this is to tell the role of the current user
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        //returning the role of the current user
        return Collections.singleton(new SimpleGrantedAuthority("ROLE_"+user.getRole().name()));
    }

    @Override
    public @Nullable String getPassword() {
        
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        
        return user.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    public Long getUserId()
    {
        return user.getUserId();
    }
    
} 
