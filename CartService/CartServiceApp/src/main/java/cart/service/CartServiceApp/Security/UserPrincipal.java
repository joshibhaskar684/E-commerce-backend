package cart.service.CartServiceApp.Security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;


public class UserPrincipal implements UserDetails {

    private final Long userId;
    private final String username;
    private final List<String> roles;
    // Present only in seller tokens (see AuthService JwtUtil.generateSellerToken)
    private final Long sellerId;

    public UserPrincipal(Long userId, String username, List<String> roles) {
        this(userId, username, roles, null);
    }

    public UserPrincipal(Long userId, String username, List<String> roles, Long sellerId) {
        this.userId = userId;
        this.username = username;
        this.roles = roles;
        this.sellerId = sellerId;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getSellerId() {
        return sellerId;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles.stream()
                .map(SimpleGrantedAuthority::new)
                .toList();
    }

    @Override public String getPassword() { return null; }
    @Override public String getUsername() { return username; }

    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }
}