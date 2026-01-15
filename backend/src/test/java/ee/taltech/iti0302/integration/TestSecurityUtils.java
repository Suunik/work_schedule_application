package ee.taltech.iti0302.integration;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.impl.DefaultClaims;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TestSecurityUtils {

    public static void mockEmployeeAuth(Integer userId, String username) {
        Map<String, Object> map = new HashMap<>();
        map.put("userId", userId);
        map.put("role", "employee");

        Claims claims = new DefaultClaims(map);

        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(username, null, List.of(
                        new SimpleGrantedAuthority("ROLE_EMPLOYEE")
                ));

        auth.setDetails(claims);
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    public static void mockOrganizationAuth(Integer orgId, String name) {
        Map<String, Object> map = new HashMap<>();
        map.put("organizationId", orgId);
        map.put("role", "organization");

        Claims claims = new DefaultClaims(map);

        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(name, null, List.of(
                        new SimpleGrantedAuthority("ROLE_ORGANIZATION")
                ));

        auth.setDetails(claims);
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    public static void clearAuth() {
        SecurityContextHolder.clearContext();
    }
}
