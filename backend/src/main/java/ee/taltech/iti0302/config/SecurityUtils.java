package ee.taltech.iti0302.config;

import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.experimental.UtilityClass;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@UtilityClass
@RequiredArgsConstructor
public class SecurityUtils {

    public static Claims getClaims() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Claims) auth.getDetails();
    }

    public static String getRole() {
        return getClaims().get("role", String.class);
    }

    public static Integer getUserId() {
        return getClaims().get("userId", Integer.class);
    }

    public static Integer getOrganizationId() {
        return getClaims().get("organizationId", Integer.class);
    }
}