package net.apigateway.security;

import org.springframework.security.core.GrantedAuthority;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public enum Roles {

    USER,
    ADMIN,
    NONE;

    public String getAuthority() {
        return "ROLE_" + this.name();
    }
    public static List<Roles> getRoles(){
        return EnumSet.allOf(Roles.class).stream().toList();
    }
}
