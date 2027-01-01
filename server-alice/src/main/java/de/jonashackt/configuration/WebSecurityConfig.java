package de.jonashackt.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    /*
     * Create an in-memory authentication manager. We create 1 user (server-alice which
     * is the CN of the client certificate) which has a role of USER.
     */
    @Bean
    public UserDetailsService users() {
        return new UserDetailsService() {
            @Override
            public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
                // x509 authentication needs no password, the principal is the CN of the client certificate
                return User.withUsername(username)
                        .password("{noop}none")
                        .roles("USER")
                        .build();
            }
        };
    }

    /*
     * Enable x509 client authentication.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .x509(Customizer.withDefaults())
                .authorizeHttpRequests(requests -> requests
                        .anyRequest().hasRole("USER"));

        return http.build();
    }
}