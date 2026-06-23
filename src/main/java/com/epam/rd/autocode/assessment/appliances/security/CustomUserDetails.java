package com.epam.rd.autocode.assessment.appliances.security;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;


public class CustomUserDetails implements UserDetails {

    private final Object user;

    public CustomUserDetails(Employee employee) {
        this.user = employee;
    }

    public CustomUserDetails(Client client) {
        this.user = client;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {

        if (user instanceof Employee) {
            return List.of(new SimpleGrantedAuthority("ROLE_EMPLOYEE"));
        } else if (user instanceof Client) {
            return List.of(new SimpleGrantedAuthority("ROLE_CLIENT"));
        }

        return List.of();
    }

    @Override
    public String getPassword() {
        return ((User) user).getPassword();
    }

    @Override
    public String getUsername() {
        return ((User) user).getEmail();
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

}
