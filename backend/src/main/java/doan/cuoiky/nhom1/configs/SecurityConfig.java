package doan.cuoiky.nhom1.configs;

import doan.cuoiky.nhom1.configs.filter.AuthenticationFilter;
import doan.cuoiky.nhom1.shared.security.SecurityConstants;
import doan.cuoiky.nhom1.shared.security.SecurityProblemSupport;
import java.util.stream.Stream;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

@Configuration
@EnableWebSecurity
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@EnableMethodSecurity(securedEnabled = true)
public class SecurityConfig {

  AuthenticationFilter authenticationFilter;
  SecurityProblemSupport securityProblemSupport;

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http.csrf(AbstractHttpConfigurer::disable)
        .cors(Customizer.withDefaults())
        .httpBasic(AbstractHttpConfigurer::disable)
        .sessionManagement(
            session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(
            auth -> {
              Stream.of(SecurityConstants.PUBLIC_API_MAP, SecurityConstants.PARTIAL_AUTH_API_MAP)
                  .forEach(
                      map ->
                          map.forEach(
                              (method, paths) ->
                                  paths.forEach(
                                      path -> auth.requestMatchers(method, path).permitAll())));

              // permit ws endpoints
              auth.requestMatchers("/ws/**").permitAll();
              auth.requestMatchers("/ws-sockjs/**").permitAll();
              auth.requestMatchers("/topic/**").permitAll();
              auth.requestMatchers("/app/**").permitAll();

              // Secure all admin endpoints.
              // Allow access for any role that is NOT NORMAL_USER.
              //              auth.requestMatchers("/api/v1/admin/**")
              //                  .not()
              //                  .hasAuthority(DefaultRoleName.CLIENT.name());

              auth.anyRequest().authenticated();
            })
        .exceptionHandling(
            httpSecurityExceptionHandlingConfigurer ->
                httpSecurityExceptionHandlingConfigurer
                    .accessDeniedHandler(securityProblemSupport)
                    .authenticationEntryPoint(securityProblemSupport))
        .headers(
            httpSecurityHeadersConfigurer ->
                httpSecurityHeadersConfigurer
                    .referrerPolicy(
                        referrerPolicyConfig ->
                            referrerPolicyConfig.policy(
                                ReferrerPolicyHeaderWriter.ReferrerPolicy
                                    .STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                    .frameOptions(HeadersConfigurer.FrameOptionsConfig::disable)
                    .httpStrictTransportSecurity(HeadersConfigurer.HstsConfig::disable))
        .addFilterBefore(authenticationFilter, UsernamePasswordAuthenticationFilter.class);

    return http.build();
  }

  @Bean
  public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
      throws Exception {
    return config.getAuthenticationManager();
  }
}
