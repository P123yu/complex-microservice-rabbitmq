////package com.security.StandardSecurity.config;
////
////import com.nimbusds.jose.jwk.JWKSet;
////import com.nimbusds.jose.jwk.RSAKey;
////import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
////import com.nimbusds.jose.jwk.source.JWKSource;
////import com.nimbusds.jose.proc.SecurityContext;
////import com.security.StandardSecurity.service.AuthService;
////import jakarta.servlet.http.HttpServletRequest;
////import lombok.RequiredArgsConstructor;
////import org.jspecify.annotations.NonNull;
////import org.springframework.beans.factory.annotation.Value;
////import org.springframework.context.annotation.Bean;
////import org.springframework.context.annotation.Configuration;
////import org.springframework.core.annotation.Order;
////import org.springframework.http.MediaType;
////import org.springframework.security.authentication.AuthenticationProvider;
////import org.springframework.security.config.Customizer;
////import org.springframework.security.config.annotation.web.builders.HttpSecurity;
////import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
////import org.springframework.security.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
////import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
////import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
////import org.springframework.security.config.annotation.web.configurers.oauth2.server.authorization.OAuth2AuthorizationServerConfigurer;
////import org.springframework.security.core.Authentication;
////import org.springframework.security.core.AuthenticationException;
////import org.springframework.security.core.GrantedAuthority;
////import org.springframework.security.core.authority.SimpleGrantedAuthority;
////import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
////import org.springframework.security.crypto.keygen.Base64StringKeyGenerator;
////import org.springframework.security.crypto.keygen.StringKeyGenerator;
////import org.springframework.security.crypto.password.PasswordEncoder;
////import org.springframework.security.oauth2.core.*;
////import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
////import org.springframework.security.oauth2.core.oidc.OidcScopes;
////import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
////import org.springframework.security.oauth2.core.oidc.endpoint.OidcParameterNames;
////import org.springframework.security.oauth2.jwt.JwtClaimsSet;
////import org.springframework.security.oauth2.jwt.JwtDecoder;
////import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
////import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
////import org.springframework.security.oauth2.server.authorization.authentication.OAuth2ClientAuthenticationToken;
////import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
////import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
////import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
////import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
////import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
////import org.springframework.security.oauth2.server.authorization.token.*;
////import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
////import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
////import org.springframework.security.web.SecurityFilterChain;
////import org.springframework.security.web.authentication.AuthenticationConverter;
////import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
////import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;
////import org.springframework.util.StringUtils;
////import org.springframework.web.cors.CorsConfiguration;
////import org.springframework.web.cors.CorsConfigurationSource;
////import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
////
////import java.security.KeyPair;
////import java.security.KeyPairGenerator;
////import java.security.interfaces.RSAPrivateKey;
////import java.security.interfaces.RSAPublicKey;
////import java.time.Clock;
////import java.time.Instant;
////import java.util.*;
////
////@Configuration
////@EnableWebSecurity
////@RequiredArgsConstructor
////public class SecurityConfig {
////
////    private final AuthService authService;
////    private final ClientPropertiesConfig clientPropertiesConfig;
////
////    // =========================================================
////    // VALUES INJECTED FROM APPLICATION.YML
////    // =========================================================
////    @Value("${app.security.login-url}")
////    private String loginUrl;
////
////    @Value("${app.security.cors.allowed-origins}")
////    private List<String> allowedOrigins;
////
////    @Value("${app.security.oauth2.client.client-id}")
////    private String clientId;
////
////    @Value("${app.security.oauth2.client.redirect-uris}")
////    private List<String> redirectUris;
////
////    @Value("${app.security.oauth2.client.scopes}")
////    private List<String> scopes;
////
////
////    // =========================================================
////    // 1. AUTHORIZATION SERVER CHAIN
////    // =========================================================
////    @Bean
////    @Order(1)
////    public SecurityFilterChain authServerChain(
////            HttpSecurity http,
////            RegisteredClientRepository registeredClientRepository,
////            OAuth2TokenGenerator<?> tokenGenerator) throws Exception {
////
////        OAuth2AuthorizationServerConfigurer authorizationServerConfigurer = new OAuth2AuthorizationServerConfigurer();
////
////        http
////                .securityMatcher(authorizationServerConfigurer.getEndpointsMatcher())
////                .with(authorizationServerConfigurer, authorizationServer ->
////                        authorizationServer
////                                .clientAuthentication(authentication -> {
////                                    authentication.authenticationConverter(new PublicClientRefreshTokenAuthenticationConverter());
////                                    authentication.authenticationProvider(new PublicClientRefreshProvider(registeredClientRepository));
////                                })
////                                .tokenGenerator(tokenGenerator)
////                                .oidc(oidc -> oidc
////                                        .userInfoEndpoint(userInfo -> userInfo.userInfoMapper(context -> {
////                                            String principal = context.getAuthorization().getPrincipalName();
////                                            com.security.StandardSecurity.entity.User user = authService.getUserByUsername(principal);
////                                            Map<String, Object> claims = new HashMap<>();
////
////                                            Optional.ofNullable(user).ifPresent(u -> {
////                                                claims.put("exp_min", clientPropertiesConfig.getTokenExpirationMin());
////                                                claims.put("sub", principal);
////                                                claims.put("preferred_username", u.getUsername());
////                                                claims.put("email", u.getEmail());
////                                                claims.put("userTypeId", u.getUserTypeId());
////                                                claims.put("roles", authService.getRoles(u));
////                                                claims.put("features", authService.getFeatures(u));
////                                            });
////                                            return new OidcUserInfo(claims);
////                                        }))
////                                )
////                )
////                .authorizeHttpRequests(authorize -> authorize.anyRequest().authenticated())
////                .csrf(csrf -> csrf.ignoringRequestMatchers(authorizationServerConfigurer.getEndpointsMatcher()))
////                .cors(Customizer.withDefaults())
////                .exceptionHandling(exceptions -> exceptions
////                        .defaultAuthenticationEntryPointFor(
////                                new LoginUrlAuthenticationEntryPoint(loginUrl), // <-- Used injected URL
////                                new MediaTypeRequestMatcher(MediaType.TEXT_HTML)
////                        )
////                )
////                .oauth2ResourceServer(resourceServer -> resourceServer
////                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
////                );
////
////        return http.build();
////    }
////
////    // =========================================================
////    // 2. STANDARD APP SECURITY CHAIN
////    // =========================================================
////    @Bean
////    @Order(2)
////    public SecurityFilterChain defaultSecurityChain(HttpSecurity http) throws Exception {
////        http
////                .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))
////                .authorizeHttpRequests(authz -> authz
////                        .requestMatchers("/logout", "/error/**", "/js/**", "/css/**").permitAll()
////                        .anyRequest().authenticated()
////                )
////                .cors(Customizer.withDefaults())
////                .csrf(AbstractHttpConfigurer::disable)
////                .formLogin(form -> form
////                        .loginProcessingUrl("/login")
////                        .successHandler((request, response, authentication) -> response.setStatus(200))
////                        .failureHandler((request, response, exception) -> response.setStatus(401))
////                        .permitAll()
////                )
////                .exceptionHandling(exceptions -> exceptions
////                        .authenticationEntryPoint(new LoginUrlAuthenticationEntryPoint(loginUrl)) // <-- Used injected URL
////                )
////                .logout(Customizer.withDefaults())
////                .oauth2ResourceServer(resourceServer -> resourceServer
////                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
////                );
////
////        return http.build();
////    }
////
////    // =========================================================
////    // CORS CONFIGURATION
////    // =========================================================
////    @Bean
////    public CorsConfigurationSource corsConfigurationSource() {
////        CorsConfiguration config = new CorsConfiguration();
////        config.setAllowedOrigins(allowedOrigins); // <-- Used injected List
////        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
////        config.setAllowedHeaders(List.of("*"));
////        config.setAllowCredentials(true);
////
////        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
////        source.registerCorsConfiguration("/**", config);
////        return source;
////    }
////
////
////    // =========================================================
////    // OAUTH2 BEANS & CONFIGURATION
////    // =========================================================
////    @Bean
////    public RegisteredClientRepository registeredClientRepository() {
////        RegisteredClient.Builder clientBuilder = RegisteredClient.withId(UUID.randomUUID().toString())
////                .clientId(clientId) // <-- Used injected Client ID
////                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
////                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
////                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN);
////
////        // Dynamically append lists from application.yml
////        redirectUris.forEach(clientBuilder::redirectUri);
////        scopes.forEach(clientBuilder::scope);
////
////        RegisteredClient registeredClient = clientBuilder
////                .clientSettings(ClientSettings.builder()
////                        .requireAuthorizationConsent(true)
////                        .requireProofKey(true)   // PKCE REQUIRED
////                        .build())
////                .build();
////
////        return new InMemoryRegisteredClientRepository(registeredClient);
////    }
////
////    @Bean
////    public JWKSource<SecurityContext> jwkSource() {
////        KeyPair keyPair = generateKeyPair();
////        RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
////        RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();
////
////        RSAKey build = new RSAKey.Builder(publicKey)
////                .privateKey(privateKey)
////                .keyID(UUID.randomUUID().toString())
////                .build();
////
////        return new ImmutableJWKSet<>(new JWKSet(build));
////    }
////
////    private static KeyPair generateKeyPair() {
////        try {
////            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
////            keyPairGenerator.initialize(2048);
////            return keyPairGenerator.generateKeyPair();
////        } catch (Exception exception) {
////            throw new RuntimeException("failed to generate keypair");
////        }
////    }
////
////    @Bean
////    public JwtDecoder jwtDecoder(JWKSource<SecurityContext> jwkSource) {
////        return OAuth2AuthorizationServerConfiguration.jwtDecoder(jwkSource);
////    }
////
////    @Bean
////    public AuthorizationServerSettings authorizationServerSettings() {
////        return AuthorizationServerSettings.builder().build();
////    }
////
////    // =========================================================
////    // TOKEN CUSTOMIZATION
////    // =========================================================
////    @Bean
////    public OAuth2TokenCustomizer<JwtEncodingContext> jwtCustomizer() {
////        return context -> {
////            if (context.getTokenType().getValue().equals("access_token") ||
////                    context.getTokenType().getValue().equals(OidcParameterNames.ID_TOKEN)) {
////
////                Authentication principal = context.getPrincipal();
////                String username = principal.getName();
////
////                Optional.ofNullable(authService.getUserByUsername(username)).ifPresent(user -> {
////                    JwtClaimsSet.Builder claims = context.getClaims();
////                    claims.claim("roles", authService.getRoles(user));
////                    claims.claim("features", authService.getFeatures(user));
////                    claims.claim("sub", username);
////                    claims.claim("preferred_username", user.getUsername());
////                    claims.claim("exp_min", clientPropertiesConfig.getTokenExpirationMin());
////                    if (user.getEmail() != null) {
////                        claims.claim("email", user.getEmail());
////                    }
////                });
////            }
////        };
////    }
////
////    @Bean
////    public OAuth2TokenGenerator<?> tokenGenerator(JWKSource<SecurityContext> jwkSource, OAuth2TokenCustomizer<JwtEncodingContext> jwtCustomizer) {
////        JwtGenerator jwtGenerator = new JwtGenerator(new NimbusJwtEncoder(jwkSource));
////        jwtGenerator.setJwtCustomizer(jwtCustomizer);
////
////        OAuth2TokenGenerator<OAuth2RefreshToken> refreshTokenOAuth2TokenGenerator = new CustomOAuth2RefreshTokenGenerator();
////
////        return new DelegatingOAuth2TokenGenerator(jwtGenerator, refreshTokenOAuth2TokenGenerator);
////    }
////
////    @Bean
////    public JwtAuthenticationConverter jwtAuthenticationConverter() {
////        JwtGrantedAuthoritiesConverter defaultConverter = new JwtGrantedAuthoritiesConverter();
////
////        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
////        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
////            Collection<GrantedAuthority> authorities = new ArrayList<>(defaultConverter.convert(jwt));
////            Object featuresClaim = jwt.getClaims().get("features");
////            if (featuresClaim instanceof Collection<?>) {
////                ((Collection<?>) featuresClaim).forEach(f -> authorities.add(new SimpleGrantedAuthority(f.toString())));
////            }
////            Object rolesClaim = jwt.getClaims().get("roles");
////            if (rolesClaim instanceof Collection<?>) {
////                ((Collection<?>) rolesClaim)
////                        .forEach(r -> authorities.add(new SimpleGrantedAuthority("ROLE_" + r.toString())));
////            }
////            return authorities;
////        });
////        return converter;
////    }
////
////    // =========================================================
////    // REFRESH TOKEN CUSTOM LOGIC
////    // =========================================================
////    public static final class CustomOAuth2RefreshTokenGenerator implements OAuth2TokenGenerator<OAuth2RefreshToken> {
////        private final StringKeyGenerator refreshTokenGenerator = new Base64StringKeyGenerator(Base64.getUrlEncoder().withoutPadding(), 96);
////        private final Clock clock = Clock.systemUTC();
////
////        public OAuth2RefreshToken generate(OAuth2TokenContext context) {
////            if (!OAuth2TokenType.REFRESH_TOKEN.equals(context.getTokenType())) {
////                return null;
////            } else {
////                Instant issuedAt = this.clock.instant();
////                Instant expiresAt = issuedAt.plus(context.getRegisteredClient().getTokenSettings().getRefreshTokenTimeToLive());
////                return new OAuth2RefreshToken(this.refreshTokenGenerator.generateKey(), issuedAt, expiresAt);
////            }
////        }
////    }
////
////    private static final class PublicClientRefreshTokenAuthentication extends OAuth2ClientAuthenticationToken {
////        public PublicClientRefreshTokenAuthentication(String clientId) {
////            super(clientId, ClientAuthenticationMethod.NONE, null, null);
////        }
////        public PublicClientRefreshTokenAuthentication(RegisteredClient registeredClient) {
////            super(registeredClient, ClientAuthenticationMethod.NONE, null);
////        }
////    }
////
////    private static final class PublicClientRefreshTokenAuthenticationConverter implements AuthenticationConverter {
////        @Override
////        public @org.jspecify.annotations.Nullable Authentication convert(HttpServletRequest request) {
////            String grantType = request.getParameter(OAuth2ParameterNames.GRANT_TYPE);
////            if (!AuthorizationGrantType.REFRESH_TOKEN.getValue().equals(grantType)) {
////                return null;
////            }
////            String clientId = request.getParameter(OAuth2ParameterNames.CLIENT_ID);
////            if (!StringUtils.hasText(clientId)) {
////                return null;
////            }
////            return new PublicClientRefreshTokenAuthentication(clientId);
////        }
////    }
////
////    private final class PublicClientRefreshProvider implements AuthenticationProvider {
////        private final RegisteredClientRepository registeredClientRepository;
////
////        public PublicClientRefreshProvider(RegisteredClientRepository registeredClientRepository) {
////            this.registeredClientRepository = registeredClientRepository;
////        }
////
////        @Override
////        public Authentication authenticate(@NonNull Authentication authentication) throws AuthenticationException {
////            PublicClientRefreshTokenAuthentication auth = (PublicClientRefreshTokenAuthentication) authentication;
////
////            if (!ClientAuthenticationMethod.NONE.equals(auth.getClientAuthenticationMethod())) {
////                return null;
////            }
////
////            String clientId = Objects.requireNonNull(auth.getPrincipal()).toString();
////            RegisteredClient registeredClient = registeredClientRepository.findByClientId(clientId);
////
////            if (registeredClient == null) {
////                throw new OAuth2AuthenticationException(new OAuth2Error(OAuth2ErrorCodes.INVALID_CLIENT, "client is not valid", null));
////            }
////            if (!registeredClient.getClientAuthenticationMethods().contains(auth.getClientAuthenticationMethod())) {
////                throw new OAuth2AuthenticationException(new OAuth2Error(OAuth2ErrorCodes.INVALID_CLIENT, "authentication method is not registered with client", null));
////            }
////            return new PublicClientRefreshTokenAuthentication(registeredClient);
////        }
////
////        @Override
////        public boolean supports(Class<?> authentication) {
////            return PublicClientRefreshTokenAuthentication.class.isAssignableFrom(authentication);
////        }
////    }
////
////    @Bean
////    public PasswordEncoder passwordEncoder() {
////        return new BCryptPasswordEncoder();
////    }
////}
//
//
//
//package com.security.StandardSecurity.config;
//
//import com.nimbusds.jose.jwk.JWKSet;
//import com.nimbusds.jose.jwk.RSAKey;
//import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
//import com.nimbusds.jose.jwk.source.JWKSource;
//import com.nimbusds.jose.proc.SecurityContext;
//import com.security.StandardSecurity.service.AuthService;
//import jakarta.servlet.http.HttpServletRequest;
//import lombok.RequiredArgsConstructor;
//import org.jspecify.annotations.NonNull;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.core.annotation.Order;
//import org.springframework.http.MediaType;
//import org.springframework.security.authentication.AuthenticationProvider;
//import org.springframework.security.config.Customizer;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
//import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
//import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
//import org.springframework.security.config.annotation.web.configurers.oauth2.server.authorization.OAuth2AuthorizationServerConfigurer;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.AuthenticationException;
//import org.springframework.security.core.GrantedAuthority;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.keygen.Base64StringKeyGenerator;
//import org.springframework.security.crypto.keygen.StringKeyGenerator;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.oauth2.core.*;
//import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
//import org.springframework.security.oauth2.core.oidc.OidcScopes;
//import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
//import org.springframework.security.oauth2.core.oidc.endpoint.OidcParameterNames;
//import org.springframework.security.oauth2.jwt.JwtClaimsSet;
//import org.springframework.security.oauth2.jwt.JwtDecoder;
//import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
//import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
//import org.springframework.security.oauth2.server.authorization.authentication.OAuth2ClientAuthenticationToken;
//import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
//import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
//import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
//import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
//import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
//import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
//import org.springframework.security.oauth2.server.authorization.token.*;
//import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
//import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
//import org.springframework.security.web.SecurityFilterChain;
//import org.springframework.security.web.authentication.AuthenticationConverter;
//import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
//import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;
//import org.springframework.util.StringUtils;
//import org.springframework.web.cors.CorsConfiguration;
//import org.springframework.web.cors.CorsConfigurationSource;
//import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
//
//import java.security.KeyPair;
//import java.security.KeyPairGenerator;
//import java.security.interfaces.RSAPrivateKey;
//import java.security.interfaces.RSAPublicKey;
//import java.time.Clock;
//import java.time.Duration;
//import java.time.Instant;
//import java.util.*;
//
//@Configuration
//@EnableWebSecurity
//@RequiredArgsConstructor
//public class SecurityConfig {
//
//    private final AuthService authService;
//
//    @Value("${app.security.oauth2.token-expiration-min}")
//    private long tokenExpirationTime;
//
//    // =========================================================
//    // VALUES INJECTED FROM APPLICATION.YML
//    // =========================================================
//    @Value("${app.security.login-url}")
//    private String loginUrl;
//
//    @Value("${app.security.cors.allowed-origins}")
//    private List<String> allowedOrigins;
//
//    @Value("${app.security.oauth2.client.client-id}")
//    private String clientId;
//
//    @Value("${app.security.oauth2.client.redirect-uris}")
//    private List<String> redirectUris;
//
//    @Value("${app.security.oauth2.client.scopes}")
//    private List<String> scopes;
//
//
//    // =========================================================
//    // 1. AUTHORIZATION SERVER CHAIN
//    // =========================================================
//    @Bean
//    @Order(1)
//    public SecurityFilterChain authServerChain(
//            HttpSecurity http,
//            RegisteredClientRepository registeredClientRepository,
//            OAuth2TokenGenerator<?> tokenGenerator) throws Exception {
//
//        OAuth2AuthorizationServerConfigurer authorizationServerConfigurer = new OAuth2AuthorizationServerConfigurer();
//
//        http
//                .securityMatcher(authorizationServerConfigurer.getEndpointsMatcher())
//                .with(authorizationServerConfigurer, authorizationServer ->
//                        authorizationServer
//                                .clientAuthentication(authentication -> {
//                                    authentication.authenticationConverter(new PublicClientRefreshTokenAuthenticationConverter());
//                                    authentication.authenticationProvider(new PublicClientRefreshProvider(registeredClientRepository));
//                                })
//                                .tokenGenerator(tokenGenerator)
//                                .oidc(oidc -> oidc
//                                        .userInfoEndpoint(userInfo -> userInfo.userInfoMapper(context -> {
//                                            String principal = context.getAuthorization().getPrincipalName();
//                                            com.security.StandardSecurity.entity.User user = authService.getUserByUsername(principal);
//                                            Map<String, Object> claims = new HashMap<>();
//
//                                            Optional.ofNullable(user).ifPresent(u -> {
//                                                claims.put("exp_min", tokenExpirationTime);
//                                                claims.put("sub", principal);
//                                                claims.put("preferred_username", u.getUsername());
//                                                claims.put("email", u.getEmail());
//                                                claims.put("userTypeId", u.getUserTypeId());
//                                                claims.put("roles", authService.getRoles(u));
//                                                claims.put("features", authService.getFeatures(u));
//                                            });
//                                            return new OidcUserInfo(claims);
//                                        }))
//                                )
//                )
//                .authorizeHttpRequests(authorize -> authorize.anyRequest().authenticated())
//                .csrf(csrf -> csrf.ignoringRequestMatchers(authorizationServerConfigurer.getEndpointsMatcher()))
//                .cors(Customizer.withDefaults())
//                .exceptionHandling(exceptions -> exceptions
//                        .defaultAuthenticationEntryPointFor(
//                                new LoginUrlAuthenticationEntryPoint(loginUrl), // <-- Used injected URL
//                                new MediaTypeRequestMatcher(MediaType.TEXT_HTML)
//                        )
//                )
//                .oauth2ResourceServer(resourceServer -> resourceServer
//                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
//                );
//
//        return http.build();
//    }
//
//    // =========================================================
//    // 2. STANDARD APP SECURITY CHAIN
//    // =========================================================
//    @Bean
//    @Order(2)
//    public SecurityFilterChain defaultSecurityChain(HttpSecurity http) throws Exception {
//        http
//                .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))
//                .authorizeHttpRequests(authz -> authz
//                        .requestMatchers("/logout", "/error/**", "/js/**", "/css/**").permitAll()
//                        .anyRequest().authenticated()
//                )
//                .cors(Customizer.withDefaults())
//                .csrf(AbstractHttpConfigurer::disable)
//                .formLogin(form -> form
//                        .loginProcessingUrl("/login")
//                        .successHandler((request, response, authentication) -> response.setStatus(200))
//                        .failureHandler((request, response, exception) -> response.setStatus(401))
//                        .permitAll()
//                )
//                .exceptionHandling(exceptions -> exceptions
//                        .authenticationEntryPoint(new LoginUrlAuthenticationEntryPoint(loginUrl)) // <-- Used injected URL
//                )
//                .logout(Customizer.withDefaults())
//                .oauth2ResourceServer(resourceServer -> resourceServer
//                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
//                );
//
//        return http.build();
//    }
//
//    // =========================================================
//    // CORS CONFIGURATION
//    // =========================================================
//    @Bean
//    public CorsConfigurationSource corsConfigurationSource() {
//        CorsConfiguration config = new CorsConfiguration();
//        config.setAllowedOrigins(allowedOrigins); // <-- Used injected List
//        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
//        config.setAllowedHeaders(List.of("*"));
//        config.setAllowCredentials(true);
//
//        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
//        source.registerCorsConfiguration("/**", config);
//        return source;
//    }
//
//
//    // =========================================================
//    // OAUTH2 BEANS & CONFIGURATION
//    // =========================================================
////    @Bean
////    public RegisteredClientRepository registeredClientRepository() {
////        RegisteredClient.Builder clientBuilder = RegisteredClient.withId(UUID.randomUUID().toString())
////                .clientId(clientId) // <-- Used injected Client ID
////                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
////                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
////                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN);
////
////        // Dynamically append lists from application.yml
////        redirectUris.forEach(clientBuilder::redirectUri);
////        scopes.forEach(clientBuilder::scope);
////
////        RegisteredClient registeredClient = clientBuilder
////                .clientSettings(ClientSettings.builder()
////                        .requireAuthorizationConsent(true)
////                        .requireProofKey(true)   // PKCE REQUIRED
////                        .build())
////                .build();
////
////        return new InMemoryRegisteredClientRepository(registeredClient);
////    }
//
//
//
////    @Bean
////    public RegisteredClientRepository registeredClientRepository() {
////        RegisteredClient.Builder clientBuilder = RegisteredClient.withId(UUID.randomUUID().toString())
////                .clientId(clientId)
////                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
////                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
////                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN);
////
////        redirectUris.forEach(clientBuilder::redirectUri);
////        scopes.forEach(clientBuilder::scope);
////
////        RegisteredClient registeredClient = clientBuilder
////                .clientSettings(ClientSettings.builder()
////                        .requireAuthorizationConsent(true)
////                        .requireProofKey(true)
////                        .build())
////                // ✨ ADD THIS to actually change the token expiration time! ✨
////                .tokenSettings(TokenSettings.builder()
////                        .accessTokenTimeToLive(Duration.ofMinutes(Long.parseLong(tokenExpirationTime)))
////                        // You can also change Refresh Token time here if you want:
////                        // .refreshTokenTimeToLive(Duration.ofDays(30))
////                        .build())
////                .build();
////
////        return new InMemoryRegisteredClientRepository(registeredClient);
////    }
//
//
//    @Bean
//    public RegisteredClientRepository registeredClientRepository() {
//        RegisteredClient.Builder clientBuilder = RegisteredClient.withId(UUID.randomUUID().toString())
//                .clientId(clientId)
//                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
//                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
//                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN);
//
//        redirectUris.forEach(clientBuilder::redirectUri);
//        scopes.forEach(clientBuilder::scope);
//
//        RegisteredClient registeredClient = clientBuilder
//                .clientSettings(ClientSettings.builder()
//                        .requireAuthorizationConsent(true)
//                        .requireProofKey(true)
//                        .build())
//                .tokenSettings(TokenSettings.builder()
//                        // ✨ FIX 2: Pass the long variable directly!
//                        .accessTokenTimeToLive(Duration.ofMinutes(tokenExpirationTime))
//                        .build())
//                .build();
//
//        return new InMemoryRegisteredClientRepository(registeredClient);
//    }
//
//    @Bean
//    public JWKSource<SecurityContext> jwkSource() {
//        KeyPair keyPair = generateKeyPair();
//        RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
//        RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();
//
//        RSAKey build = new RSAKey.Builder(publicKey)
//                .privateKey(privateKey)
//                .keyID(UUID.randomUUID().toString())
//                .build();
//
//        return new ImmutableJWKSet<>(new JWKSet(build));
//    }
//
//    private static KeyPair generateKeyPair() {
//        try {
//            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
//            keyPairGenerator.initialize(2048);
//            return keyPairGenerator.generateKeyPair();
//        } catch (Exception exception) {
//            throw new RuntimeException("failed to generate keypair");
//        }
//    }
//
//    @Bean
//    public JwtDecoder jwtDecoder(JWKSource<SecurityContext> jwkSource) {
//        return OAuth2AuthorizationServerConfiguration.jwtDecoder(jwkSource);
//    }
//
//    @Bean
//    public AuthorizationServerSettings authorizationServerSettings() {
//        return AuthorizationServerSettings.builder().build();
//    }
//
//    // =========================================================
//    // TOKEN CUSTOMIZATION
//    // =========================================================
//    @Bean
//    public OAuth2TokenCustomizer<JwtEncodingContext> jwtCustomizer() {
//        return context -> {
//            if (context.getTokenType().getValue().equals("access_token") ||
//                    context.getTokenType().getValue().equals(OidcParameterNames.ID_TOKEN)) {
//
//                Authentication principal = context.getPrincipal();
//                String username = principal.getName();
//
//                Optional.ofNullable(authService.getUserByUsername(username)).ifPresent(user -> {
//                    JwtClaimsSet.Builder claims = context.getClaims();
//                    claims.claim("roles", authService.getRoles(user));
//                    claims.claim("features", authService.getFeatures(user));
//                    claims.claim("sub", username);
//                    claims.claim("preferred_username", user.getUsername());
//                    claims.claim("exp_min", tokenExpirationTime);
//                    if (user.getEmail() != null) {
//                        claims.claim("email", user.getEmail());
//                    }
//                });
//            }
//        };
//    }
//
//    @Bean
//    public OAuth2TokenGenerator<?> tokenGenerator(JWKSource<SecurityContext> jwkSource, OAuth2TokenCustomizer<JwtEncodingContext> jwtCustomizer) {
//        JwtGenerator jwtGenerator = new JwtGenerator(new NimbusJwtEncoder(jwkSource));
//        jwtGenerator.setJwtCustomizer(jwtCustomizer);
//
//        OAuth2TokenGenerator<OAuth2RefreshToken> refreshTokenOAuth2TokenGenerator = new CustomOAuth2RefreshTokenGenerator();
//
//        return new DelegatingOAuth2TokenGenerator(jwtGenerator, refreshTokenOAuth2TokenGenerator);
//    }
//
//    @Bean
//    public JwtAuthenticationConverter jwtAuthenticationConverter() {
//        JwtGrantedAuthoritiesConverter defaultConverter = new JwtGrantedAuthoritiesConverter();
//
//        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
//        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
//            Collection<GrantedAuthority> authorities = new ArrayList<>(defaultConverter.convert(jwt));
//            Object featuresClaim = jwt.getClaims().get("features");
//            if (featuresClaim instanceof Collection<?>) {
//                ((Collection<?>) featuresClaim).forEach(f -> authorities.add(new SimpleGrantedAuthority(f.toString())));
//            }
//            Object rolesClaim = jwt.getClaims().get("roles");
//            if (rolesClaim instanceof Collection<?>) {
//                ((Collection<?>) rolesClaim)
//                        .forEach(r -> authorities.add(new SimpleGrantedAuthority("ROLE_" + r.toString())));
//            }
//            return authorities;
//        });
//        return converter;
//    }
//
//    // =========================================================
//    // REFRESH TOKEN CUSTOM LOGIC
//    // =========================================================
//    public static final class CustomOAuth2RefreshTokenGenerator implements OAuth2TokenGenerator<OAuth2RefreshToken> {
//        private final StringKeyGenerator refreshTokenGenerator = new Base64StringKeyGenerator(Base64.getUrlEncoder().withoutPadding(), 96);
//        private final Clock clock = Clock.systemUTC();
//
//        public OAuth2RefreshToken generate(OAuth2TokenContext context) {
//            if (!OAuth2TokenType.REFRESH_TOKEN.equals(context.getTokenType())) {
//                return null;
//            } else {
//                Instant issuedAt = this.clock.instant();
//                Instant expiresAt = issuedAt.plus(context.getRegisteredClient().getTokenSettings().getRefreshTokenTimeToLive());
//                return new OAuth2RefreshToken(this.refreshTokenGenerator.generateKey(), issuedAt, expiresAt);
//            }
//        }
//    }
//
//    private static final class PublicClientRefreshTokenAuthentication extends OAuth2ClientAuthenticationToken {
//        public PublicClientRefreshTokenAuthentication(String clientId) {
//            super(clientId, ClientAuthenticationMethod.NONE, null, null);
//        }
//        public PublicClientRefreshTokenAuthentication(RegisteredClient registeredClient) {
//            super(registeredClient, ClientAuthenticationMethod.NONE, null);
//        }
//    }
//
//    private static final class PublicClientRefreshTokenAuthenticationConverter implements AuthenticationConverter {
//        @Override
//        public @org.jspecify.annotations.Nullable Authentication convert(HttpServletRequest request) {
//            String grantType = request.getParameter(OAuth2ParameterNames.GRANT_TYPE);
//            if (!AuthorizationGrantType.REFRESH_TOKEN.getValue().equals(grantType)) {
//                return null;
//            }
//            String clientId = request.getParameter(OAuth2ParameterNames.CLIENT_ID);
//            if (!StringUtils.hasText(clientId)) {
//                return null;
//            }
//            return new PublicClientRefreshTokenAuthentication(clientId);
//        }
//    }
//
//    private final class PublicClientRefreshProvider implements AuthenticationProvider {
//        private final RegisteredClientRepository registeredClientRepository;
//
//        public PublicClientRefreshProvider(RegisteredClientRepository registeredClientRepository) {
//            this.registeredClientRepository = registeredClientRepository;
//        }
//
//        @Override
//        public Authentication authenticate(@NonNull Authentication authentication) throws AuthenticationException {
//            PublicClientRefreshTokenAuthentication auth = (PublicClientRefreshTokenAuthentication) authentication;
//
//            if (!ClientAuthenticationMethod.NONE.equals(auth.getClientAuthenticationMethod())) {
//                return null;
//            }
//
//            String clientId = Objects.requireNonNull(auth.getPrincipal()).toString();
//            RegisteredClient registeredClient = registeredClientRepository.findByClientId(clientId);
//
//            if (registeredClient == null) {
//                throw new OAuth2AuthenticationException(new OAuth2Error(OAuth2ErrorCodes.INVALID_CLIENT, "client is not valid", null));
//            }
//            if (!registeredClient.getClientAuthenticationMethods().contains(auth.getClientAuthenticationMethod())) {
//                throw new OAuth2AuthenticationException(new OAuth2Error(OAuth2ErrorCodes.INVALID_CLIENT, "authentication method is not registered with client", null));
//            }
//            return new PublicClientRefreshTokenAuthentication(registeredClient);
//        }
//
//        @Override
//        public boolean supports(Class<?> authentication) {
//            return PublicClientRefreshTokenAuthentication.class.isAssignableFrom(authentication);
//        }
//    }
//
//    @Bean
//    public PasswordEncoder passwordEncoder() {
//        return new BCryptPasswordEncoder();
//    }
//}




//
//
//package com.cms.authentication_service.config;
//
//import com.cms.authentication_service.service.AuthService;
//import com.nimbusds.jose.jwk.JWKSet;
//import com.nimbusds.jose.jwk.RSAKey;
//import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
//import com.nimbusds.jose.jwk.source.JWKSource;
//import com.nimbusds.jose.proc.SecurityContext;
//import jakarta.servlet.http.HttpServletRequest;
//import lombok.RequiredArgsConstructor;
//import org.jspecify.annotations.NonNull;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.core.annotation.Order;
//import org.springframework.core.io.Resource;
//import org.springframework.http.MediaType;
//import org.springframework.security.authentication.AuthenticationProvider;
//import org.springframework.security.config.Customizer;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
//import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
//import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
//import org.springframework.security.config.annotation.web.configurers.oauth2.server.authorization.OAuth2AuthorizationServerConfigurer;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.AuthenticationException;
//import org.springframework.security.core.GrantedAuthority;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.keygen.Base64StringKeyGenerator;
//import org.springframework.security.crypto.keygen.StringKeyGenerator;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.oauth2.core.*;
//import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
//import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
//import org.springframework.security.oauth2.core.oidc.endpoint.OidcParameterNames;
//import org.springframework.security.oauth2.jwt.JwtClaimsSet;
//import org.springframework.security.oauth2.jwt.JwtDecoder;
//import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
//import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
//import org.springframework.security.oauth2.server.authorization.authentication.OAuth2ClientAuthenticationToken;
//import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
//import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
//import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
//import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
//import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
//import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
//import org.springframework.security.oauth2.server.authorization.token.*;
//import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
//import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
//import org.springframework.security.web.SecurityFilterChain;
//import org.springframework.security.web.authentication.AuthenticationConverter;
//import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
//import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;
//import org.springframework.util.StringUtils;
//import org.springframework.web.cors.CorsConfiguration;
//import org.springframework.web.cors.CorsConfigurationSource;
//import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
//
//import java.io.InputStream;
//import java.security.KeyStore;
//import java.security.cert.Certificate;
//import java.security.interfaces.RSAPrivateKey;
//import java.security.interfaces.RSAPublicKey;
//import java.time.Clock;
//import java.time.Duration;
//import java.time.Instant;
//import java.util.*;
//
//@Configuration
//@EnableWebSecurity
//@RequiredArgsConstructor
//public class SecurityConfig {
//
//    private final AuthService authService;
//
//    @Value("${app.security.oauth2.token-expiration-min}")
//    private long tokenExpirationTime;
//
//    // =========================================================
//    // VALUES INJECTED FROM APPLICATION.YML
//    // =========================================================
//    @Value("${app.security.login-url}")
//    private String loginUrl;
//
//    @Value("${app.security.cors.allowed-origins}")
//    private List<String> allowedOrigins;
//
//    @Value("${app.security.oauth2.client.client-id}")
//    private String clientId;
//
//    @Value("${app.security.oauth2.client.redirect-uris}")
//    private List<String> redirectUris;
//
//    @Value("${app.security.oauth2.client.scopes}")
//    private List<String> scopes;
//
//    @Value("${app.security.jwt.keystore-location}")
//    private Resource keyStoreLocation;
//
//    @Value("${app.security.jwt.keystore-password}")
//    private String keyStorePassword;
//
//    @Value("${app.security.jwt.key-alias}")
//    private String keyAlias;
//
//
//    // =========================================================
//    // 1. AUTHORIZATION SERVER CHAIN
//    // =========================================================
//    @Bean
//    @Order(1)
//    public SecurityFilterChain authServerChain(
//            HttpSecurity http,
//            RegisteredClientRepository registeredClientRepository,
//            OAuth2TokenGenerator<?> tokenGenerator) throws Exception {
//
//        OAuth2AuthorizationServerConfigurer authorizationServerConfigurer = new OAuth2AuthorizationServerConfigurer();
//
//        http
//                .securityMatcher(authorizationServerConfigurer.getEndpointsMatcher())
//                .with(authorizationServerConfigurer, authorizationServer ->
//                        authorizationServer
//                                .clientAuthentication(authentication -> {
//                                    authentication.authenticationConverter(new PublicClientRefreshTokenAuthenticationConverter());
//                                    authentication.authenticationProvider(new PublicClientRefreshProvider(registeredClientRepository));
//                                })
//                                .tokenGenerator(tokenGenerator)
//                                .oidc(oidc -> oidc
//                                        .userInfoEndpoint(userInfo -> userInfo.userInfoMapper(context -> {
//                                            String principal = context.getAuthorization().getPrincipalName();
//                                            com.cms.authentication_service.entity.User user = authService.getUserByUsername(principal);
//                                            Map<String, Object> claims = new HashMap<>();
//
//                                            Optional.ofNullable(user).ifPresent(u -> {
//                                                claims.put("exp_min", tokenExpirationTime);
//                                                claims.put("sub", principal);
//                                                claims.put("preferred_username", u.getUsername());
//                                                claims.put("email", u.getEmail());
//                                                claims.put("userTypeId", u.getUserTypeId());
//                                                claims.put("roles", authService.getRoles(u));
//                                                claims.put("features", authService.getFeatures(u));
//                                            });
//                                            return new OidcUserInfo(claims);
//                                        }))
//                                )
//                )
//                .authorizeHttpRequests(authorize -> authorize.anyRequest().authenticated())
//                .csrf(csrf -> csrf.ignoringRequestMatchers(authorizationServerConfigurer.getEndpointsMatcher()))
//                .cors(Customizer.withDefaults())
//                .exceptionHandling(exceptions -> exceptions
//                        .defaultAuthenticationEntryPointFor(
//                                new LoginUrlAuthenticationEntryPoint(loginUrl), // <-- Used injected URL
//                                new MediaTypeRequestMatcher(MediaType.TEXT_HTML)
//                        )
//                )
//                .oauth2ResourceServer(resourceServer -> resourceServer
//                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
//                );
//
//        return http.build();
//    }
//
//    // =========================================================
//    // 2. STANDARD APP SECURITY CHAIN
//    // =========================================================
//    @Bean
//    @Order(2)
//    public SecurityFilterChain defaultSecurityChain(HttpSecurity http) throws Exception {
//        http
//                .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))
//                .authorizeHttpRequests(authz -> authz
//                        .requestMatchers("/logout", "/error/**", "/js/**", "/css/**").permitAll()
//                        .anyRequest().authenticated()
//                )
//                .cors(Customizer.withDefaults())
//                .csrf(AbstractHttpConfigurer::disable)
//                .formLogin(form -> form
//                        .loginProcessingUrl("/login")
//                        .successHandler((request, response, authentication) -> response.setStatus(200))
//                        .failureHandler((request, response, exception) -> response.setStatus(401))
//                        .permitAll()
//                )
//                .exceptionHandling(exceptions -> exceptions
//                        .authenticationEntryPoint(new LoginUrlAuthenticationEntryPoint(loginUrl)) // <-- Used injected URL
//                )
//                .logout(Customizer.withDefaults())
//                .oauth2ResourceServer(resourceServer -> resourceServer
//                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
//                );
//
//        return http.build();
//    }
//
//    // =========================================================
//    // CORS CONFIGURATION
//    // =========================================================
//    @Bean
//    public CorsConfigurationSource corsConfigurationSource() {
//        CorsConfiguration config = new CorsConfiguration();
//        config.setAllowedOrigins(allowedOrigins); // <-- Used injected List
//        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
//        config.setAllowedHeaders(List.of("*"));
//        config.setAllowCredentials(true);
//
//        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
//        source.registerCorsConfiguration("/**", config);
//        return source;
//    }
//
//
//    // =========================================================
//    // OAUTH2 BEANS & CONFIGURATION
//    // =========================================================
////    @Bean
////    public RegisteredClientRepository registeredClientRepository() {
////        RegisteredClient.Builder clientBuilder = RegisteredClient.withId(UUID.randomUUID().toString())
////                .clientId(clientId) // <-- Used injected Client ID
////                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
////                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
////                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN);
////
////        // Dynamically append lists from application.yml
////        redirectUris.forEach(clientBuilder::redirectUri);
////        scopes.forEach(clientBuilder::scope);
////
////        RegisteredClient registeredClient = clientBuilder
////                .clientSettings(ClientSettings.builder()
////                        .requireAuthorizationConsent(true)
////                        .requireProofKey(true)   // PKCE REQUIRED
////                        .build())
////                .build();
////
////        return new InMemoryRegisteredClientRepository(registeredClient);
////    }
//
//
//
////    @Bean
////    public RegisteredClientRepository registeredClientRepository() {
////        RegisteredClient.Builder clientBuilder = RegisteredClient.withId(UUID.randomUUID().toString())
////                .clientId(clientId)
////                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
////                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
////                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN);
////
////        redirectUris.forEach(clientBuilder::redirectUri);
////        scopes.forEach(clientBuilder::scope);
////
////        RegisteredClient registeredClient = clientBuilder
////                .clientSettings(ClientSettings.builder()
////                        .requireAuthorizationConsent(true)
////                        .requireProofKey(true)
////                        .build())
////                // ✨ ADD THIS to actually change the token expiration time! ✨
////                .tokenSettings(TokenSettings.builder()
////                        .accessTokenTimeToLive(Duration.ofMinutes(Long.parseLong(tokenExpirationTime)))
////                        // You can also change Refresh Token time here if you want:
////                        // .refreshTokenTimeToLive(Duration.ofDays(30))
////                        .build())
////                .build();
////
////        return new InMemoryRegisteredClientRepository(registeredClient);
////    }
//
//
//    @Bean
//    public RegisteredClientRepository registeredClientRepository() {
//        RegisteredClient.Builder clientBuilder = RegisteredClient.withId(UUID.randomUUID().toString())
//                .clientId(clientId)
//                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
//                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
//                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN);
//
//        redirectUris.forEach(clientBuilder::redirectUri);
//        scopes.forEach(clientBuilder::scope);
//
//        RegisteredClient registeredClient = clientBuilder
//                .clientSettings(ClientSettings.builder()
//                        .requireAuthorizationConsent(true)
//                        .requireProofKey(true)
//                        .build())
//                .tokenSettings(TokenSettings.builder()
//                        // ✨ FIX 2: Pass the long variable directly!
//                        .accessTokenTimeToLive(Duration.ofMinutes(tokenExpirationTime))
//                        .build())
//                .build();
//
//        return new InMemoryRegisteredClientRepository(registeredClient);
//    }
//
//    @Bean
//    public JWKSource<SecurityContext> jwkSource() {
//        try {
//            // 1. Load the Keystore
//            KeyStore keyStore = KeyStore.getInstance("PKCS12");
//            try (InputStream inputStream = keyStoreLocation.getInputStream()) {
//                keyStore.load(inputStream, keyStorePassword.toCharArray());
//            }
//
//            // 2. Extract Private Key
//            RSAPrivateKey privateKey = (RSAPrivateKey) keyStore.getKey(keyAlias, keyStorePassword.toCharArray());
//
//            // 3. Extract Certificate and Public Key
//            Certificate cert = keyStore.getCertificate(keyAlias);
//            RSAPublicKey publicKey = (RSAPublicKey) cert.getPublicKey();
//
//            // 4. Build the RSA Key using the alias as a static Key ID
//            RSAKey rsaKey = new RSAKey.Builder(publicKey)
//                    .privateKey(privateKey)
//                    .keyID(keyAlias)
//                    .build();
//
//            return new ImmutableJWKSet<>(new JWKSet(rsaKey));
//
//        } catch (Exception e) {
//            throw new IllegalStateException("Failed to load Keystore and build JWK Source", e);
//        }
//    }
//
//    @Bean
//    public JwtDecoder jwtDecoder(JWKSource<SecurityContext> jwkSource) {
//        return OAuth2AuthorizationServerConfiguration.jwtDecoder(jwkSource);
//    }
//
////    @Bean
////    public AuthorizationServerSettings authorizationServerSettings() {
////        return AuthorizationServerSettings.builder().build();
////    }
//
//    @Bean
//    public AuthorizationServerSettings authorizationServerSettings(){
//        return AuthorizationServerSettings.builder()
//                .authorizationEndpoint("/oauth/authorize").build();
//    }
//
//
//    // =========================================================
//    // TOKEN CUSTOMIZATION
//    // =========================================================
//    @Bean
//    public OAuth2TokenCustomizer<JwtEncodingContext> jwtCustomizer() {
//        return context -> {
//            if (context.getTokenType().getValue().equals("access_token") ||
//                    context.getTokenType().getValue().equals(OidcParameterNames.ID_TOKEN)) {
//
//                Authentication principal = context.getPrincipal();
//                String username = principal.getName();
//
//                Optional.ofNullable(authService.getUserByUsername(username)).ifPresent(user -> {
//                    JwtClaimsSet.Builder claims = context.getClaims();
//                    claims.claim("roles", authService.getRoles(user));
//                    claims.claim("features", authService.getFeatures(user));
//                    claims.claim("sub", username);
//                    claims.claim("preferred_username", user.getUsername());
//                    claims.claim("exp_min", tokenExpirationTime);
//                    if (user.getEmail() != null) {
//                        claims.claim("email", user.getEmail());
//                    }
//                });
//            }
//        };
//    }
//
//    @Bean
//    public OAuth2TokenGenerator<?> tokenGenerator(JWKSource<SecurityContext> jwkSource, OAuth2TokenCustomizer<JwtEncodingContext> jwtCustomizer) {
//        JwtGenerator jwtGenerator = new JwtGenerator(new NimbusJwtEncoder(jwkSource));
//        jwtGenerator.setJwtCustomizer(jwtCustomizer);
//
//        OAuth2TokenGenerator<OAuth2RefreshToken> refreshTokenOAuth2TokenGenerator = new CustomOAuth2RefreshTokenGenerator();
//
//        return new DelegatingOAuth2TokenGenerator(jwtGenerator, refreshTokenOAuth2TokenGenerator);
//    }
//
//    @Bean
//    public JwtAuthenticationConverter jwtAuthenticationConverter() {
//        JwtGrantedAuthoritiesConverter defaultConverter = new JwtGrantedAuthoritiesConverter();
//
//        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
//        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
//            Collection<GrantedAuthority> authorities = new ArrayList<>(defaultConverter.convert(jwt));
//            Object featuresClaim = jwt.getClaims().get("features");
//            if (featuresClaim instanceof Collection<?>) {
//                ((Collection<?>) featuresClaim).forEach(f -> authorities.add(new SimpleGrantedAuthority(f.toString())));
//            }
//            Object rolesClaim = jwt.getClaims().get("roles");
//            if (rolesClaim instanceof Collection<?>) {
//                ((Collection<?>) rolesClaim)
//                        .forEach(r -> authorities.add(new SimpleGrantedAuthority("ROLE_" + r.toString())));
//            }
//            return authorities;
//        });
//        return converter;
//    }
//
//    // =========================================================
//    // REFRESH TOKEN CUSTOM LOGIC
//    // =========================================================
//    public static final class CustomOAuth2RefreshTokenGenerator implements OAuth2TokenGenerator<OAuth2RefreshToken> {
//        private final StringKeyGenerator refreshTokenGenerator = new Base64StringKeyGenerator(Base64.getUrlEncoder().withoutPadding(), 96);
//        private final Clock clock = Clock.systemUTC();
//
//        public OAuth2RefreshToken generate(OAuth2TokenContext context) {
//            if (!OAuth2TokenType.REFRESH_TOKEN.equals(context.getTokenType())) {
//                return null;
//            } else {
//                Instant issuedAt = this.clock.instant();
//                Instant expiresAt = issuedAt.plus(context.getRegisteredClient().getTokenSettings().getRefreshTokenTimeToLive());
//                return new OAuth2RefreshToken(this.refreshTokenGenerator.generateKey(), issuedAt, expiresAt);
//            }
//        }
//    }
//
//    private static final class PublicClientRefreshTokenAuthentication extends OAuth2ClientAuthenticationToken {
//        public PublicClientRefreshTokenAuthentication(String clientId) {
//            super(clientId, ClientAuthenticationMethod.NONE, null, null);
//        }
//        public PublicClientRefreshTokenAuthentication(RegisteredClient registeredClient) {
//            super(registeredClient, ClientAuthenticationMethod.NONE, null);
//        }
//    }
//
//    private static final class PublicClientRefreshTokenAuthenticationConverter implements AuthenticationConverter {
//        @Override
//        public @org.jspecify.annotations.Nullable Authentication convert(HttpServletRequest request) {
//            String grantType = request.getParameter(OAuth2ParameterNames.GRANT_TYPE);
//            if (!AuthorizationGrantType.REFRESH_TOKEN.getValue().equals(grantType)) {
//                return null;
//            }
//            String clientId = request.getParameter(OAuth2ParameterNames.CLIENT_ID);
//            if (!StringUtils.hasText(clientId)) {
//                return null;
//            }
//            return new PublicClientRefreshTokenAuthentication(clientId);
//        }
//    }
//
//    private final class PublicClientRefreshProvider implements AuthenticationProvider {
//        private final RegisteredClientRepository registeredClientRepository;
//
//        public PublicClientRefreshProvider(RegisteredClientRepository registeredClientRepository) {
//            this.registeredClientRepository = registeredClientRepository;
//        }
//
//        @Override
//        public Authentication authenticate(@NonNull Authentication authentication) throws AuthenticationException {
//            PublicClientRefreshTokenAuthentication auth = (PublicClientRefreshTokenAuthentication) authentication;
//
//            if (!ClientAuthenticationMethod.NONE.equals(auth.getClientAuthenticationMethod())) {
//                return null;
//            }
//
//            String clientId = Objects.requireNonNull(auth.getPrincipal()).toString();
//            RegisteredClient registeredClient = registeredClientRepository.findByClientId(clientId);
//
//            if (registeredClient == null) {
//                throw new OAuth2AuthenticationException(new OAuth2Error(OAuth2ErrorCodes.INVALID_CLIENT, "client is not valid", null));
//            }
//            if (!registeredClient.getClientAuthenticationMethods().contains(auth.getClientAuthenticationMethod())) {
//                throw new OAuth2AuthenticationException(new OAuth2Error(OAuth2ErrorCodes.INVALID_CLIENT, "authentication method is not registered with client", null));
//            }
//            return new PublicClientRefreshTokenAuthentication(registeredClient);
//        }
//
//        @Override
//        public boolean supports(Class<?> authentication) {
//            return PublicClientRefreshTokenAuthentication.class.isAssignableFrom(authentication);
//        }
//    }
//
//    @Bean
//    public PasswordEncoder passwordEncoder() {
//        return new BCryptPasswordEncoder();
//    }
//
//
//}





package com.cms.authentication_service.config;

import com.cms.authentication_service.service.AuthService;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.annotation.web.configurers.oauth2.server.authorization.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.keygen.Base64StringKeyGenerator;
import org.springframework.security.crypto.keygen.StringKeyGenerator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.oauth2.core.oidc.endpoint.OidcParameterNames;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2ClientAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.security.oauth2.server.authorization.token.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationConverter;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.io.InputStream;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.*;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final AuthService authService;

    @Value("${app.security.oauth2.token-expiration-min}")
    private long tokenExpirationTime;

    // =========================================================
    // VALUES INJECTED FROM APPLICATION.YML
    // =========================================================
    @Value("${app.security.login-url}")
    private String loginUrl;

//    @Value("${app.security.cors.allowed-origins}")
//    private List<String> allowedOrigins;

    @Value("${app.security.oauth2.client.client-id}")
    private String clientId;

    @Value("${app.security.oauth2.client.redirect-uris}")
    private List<String> redirectUris;

    @Value("${app.security.oauth2.client.scopes}")
    private List<String> scopes;

    @Value("${app.security.jwt.keystore-location}")
    private Resource keyStoreLocation;

    @Value("${app.security.jwt.keystore-password}")
    private String keyStorePassword;

    @Value("${app.security.jwt.key-alias}")
    private String keyAlias;


    // =========================================================
    // 1. AUTHORIZATION SERVER CHAIN
    // =========================================================
    @Bean
    @Order(1)
    public SecurityFilterChain authServerChain(
            HttpSecurity http,
            RegisteredClientRepository registeredClientRepository,
            OAuth2TokenGenerator<?> tokenGenerator) throws Exception {

        OAuth2AuthorizationServerConfigurer authorizationServerConfigurer = new OAuth2AuthorizationServerConfigurer();

        http
                .securityMatcher(authorizationServerConfigurer.getEndpointsMatcher())
                .with(authorizationServerConfigurer, authorizationServer ->
                        authorizationServer
                                .clientAuthentication(authentication -> {
                                    authentication.authenticationConverter(new PublicClientRefreshTokenAuthenticationConverter());
                                    authentication.authenticationProvider(new PublicClientRefreshProvider(registeredClientRepository));
                                })
                                .tokenGenerator(tokenGenerator)
                                .oidc(oidc -> oidc
                                        .userInfoEndpoint(userInfo -> userInfo.userInfoMapper(context -> {
                                            String principal = context.getAuthorization().getPrincipalName();
                                            com.cms.authentication_service.entity.User user = authService.getUserByUsername(principal);
                                            Map<String, Object> claims = new HashMap<>();

                                            Optional.ofNullable(user).ifPresent(u -> {
                                                claims.put("exp_min", tokenExpirationTime);
                                                claims.put("sub", principal);
                                                claims.put("preferred_username", u.getUsername());
                                                claims.put("email", u.getEmail());
                                                claims.put("userTypeId", u.getUserTypeId());
                                                claims.put("roles", authService.getRoles(u));
                                                claims.put("features", authService.getFeatures(u));
                                            });
                                            return new OidcUserInfo(claims);
                                        }))
                                )
                )
                .authorizeHttpRequests(authorize -> authorize.anyRequest().authenticated())
                .csrf(csrf -> csrf.ignoringRequestMatchers(authorizationServerConfigurer.getEndpointsMatcher()))
//                .cors(Customizer.withDefaults())
                .exceptionHandling(exceptions -> exceptions
                        .defaultAuthenticationEntryPointFor(
                                new LoginUrlAuthenticationEntryPoint(loginUrl), // <-- Used injected URL
                                new MediaTypeRequestMatcher(MediaType.TEXT_HTML)
                        )
                )
                .oauth2ResourceServer(resourceServer -> resourceServer
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                );

        return http.build();
    }

    // =========================================================
    // 2. STANDARD APP SECURITY CHAIN
    // =========================================================
    @Bean
    @Order(2)
    public SecurityFilterChain defaultSecurityChain(HttpSecurity http) throws Exception {
        http
                .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))
                .authorizeHttpRequests(authz -> authz
                        .requestMatchers("/logout", "/error/**", "/js/**", "/css/**").permitAll()
                        .anyRequest().authenticated()
                )
//                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(form -> form
                        .loginProcessingUrl("/login")
                        .successHandler((request, response, authentication) -> response.setStatus(200))
                        .failureHandler((request, response, exception) -> response.setStatus(401))
                        .permitAll()
                )
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(new LoginUrlAuthenticationEntryPoint(loginUrl)) // <-- Used injected URL
                )
                .logout(Customizer.withDefaults())
                .oauth2ResourceServer(resourceServer -> resourceServer
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                );

        return http.build();
    }

    // =========================================================
    // CORS CONFIGURATION
    // =========================================================
//    @Bean
//    public CorsConfigurationSource corsConfigurationSource() {
//        CorsConfiguration config = new CorsConfiguration();
//        config.setAllowedOrigins(allowedOrigins); // <-- Used injected List
//        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
//        config.setAllowedHeaders(List.of("*"));
//        config.setAllowCredentials(true);
//
//        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
//        source.registerCorsConfiguration("/**", config);
//        return source;
//    }


    // =========================================================
    // OAUTH2 BEANS & CONFIGURATION
    // =========================================================
//    @Bean
//    public RegisteredClientRepository registeredClientRepository() {
//        RegisteredClient.Builder clientBuilder = RegisteredClient.withId(UUID.randomUUID().toString())
//                .clientId(clientId) // <-- Used injected Client ID
//                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
//                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
//                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN);
//
//        // Dynamically append lists from application.yml
//        redirectUris.forEach(clientBuilder::redirectUri);
//        scopes.forEach(clientBuilder::scope);
//
//        RegisteredClient registeredClient = clientBuilder
//                .clientSettings(ClientSettings.builder()
//                        .requireAuthorizationConsent(true)
//                        .requireProofKey(true)   // PKCE REQUIRED
//                        .build())
//                .build();
//
//        return new InMemoryRegisteredClientRepository(registeredClient);
//    }



//    @Bean
//    public RegisteredClientRepository registeredClientRepository() {
//        RegisteredClient.Builder clientBuilder = RegisteredClient.withId(UUID.randomUUID().toString())
//                .clientId(clientId)
//                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
//                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
//                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN);
//
//        redirectUris.forEach(clientBuilder::redirectUri);
//        scopes.forEach(clientBuilder::scope);
//
//        RegisteredClient registeredClient = clientBuilder
//                .clientSettings(ClientSettings.builder()
//                        .requireAuthorizationConsent(true)
//                        .requireProofKey(true)
//                        .build())
//                // ✨ ADD THIS to actually change the token expiration time! ✨
//                .tokenSettings(TokenSettings.builder()
//                        .accessTokenTimeToLive(Duration.ofMinutes(Long.parseLong(tokenExpirationTime)))
//                        // You can also change Refresh Token time here if you want:
//                        // .refreshTokenTimeToLive(Duration.ofDays(30))
//                        .build())
//                .build();
//
//        return new InMemoryRegisteredClientRepository(registeredClient);
//    }


    @Bean
    public RegisteredClientRepository registeredClientRepository() {
        RegisteredClient.Builder clientBuilder = RegisteredClient.withId(UUID.randomUUID().toString())
                .clientId(clientId)
                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN);

        redirectUris.forEach(clientBuilder::redirectUri);
        scopes.forEach(clientBuilder::scope);

        RegisteredClient registeredClient = clientBuilder
                .clientSettings(ClientSettings.builder()
                        .requireAuthorizationConsent(true)
                        .requireProofKey(true)
                        .build())
                .tokenSettings(TokenSettings.builder()
                        // ✨ FIX 2: Pass the long variable directly!
                        .accessTokenTimeToLive(Duration.ofMinutes(tokenExpirationTime))
                        .build())
                .build();

        return new InMemoryRegisteredClientRepository(registeredClient);
    }

    @Bean
    public JWKSource<SecurityContext> jwkSource() {
        try {
            // 1. Load the Keystore
            KeyStore keyStore = KeyStore.getInstance("PKCS12");
            try (InputStream inputStream = keyStoreLocation.getInputStream()) {
                keyStore.load(inputStream, keyStorePassword.toCharArray());
            }

            // 2. Extract Private Key
            RSAPrivateKey privateKey = (RSAPrivateKey) keyStore.getKey(keyAlias, keyStorePassword.toCharArray());

            // 3. Extract Certificate and Public Key
            Certificate cert = keyStore.getCertificate(keyAlias);
            RSAPublicKey publicKey = (RSAPublicKey) cert.getPublicKey();

            // 4. Build the RSA Key using the alias as a static Key ID
            RSAKey rsaKey = new RSAKey.Builder(publicKey)
                    .privateKey(privateKey)
                    .keyID(keyAlias)
                    .build();

            return new ImmutableJWKSet<>(new JWKSet(rsaKey));

        } catch (Exception e) {
            throw new IllegalStateException("Failed to load Keystore and build JWK Source", e);
        }
    }

    @Bean
    public JwtDecoder jwtDecoder(JWKSource<SecurityContext> jwkSource) {
        return OAuth2AuthorizationServerConfiguration.jwtDecoder(jwkSource);
    }

//    @Bean
//    public AuthorizationServerSettings authorizationServerSettings() {
//        return AuthorizationServerSettings.builder().build();
//    }


    @Bean
    public AuthorizationServerSettings authorizationServerSettings() {
        return AuthorizationServerSettings.builder()
                // ✨ ADD THIS LINE: Tell the backend its public gateway URL
                .issuer("http://localhost:8080/api/auth")
                .build();
    }

//    @Bean
//    public AuthorizationServerSettings authorizationServerSettings(){
//        return AuthorizationServerSettings.builder()
//                .authorizationEndpoint("/oauth/authorize").build();
//    }


    // =========================================================
    // TOKEN CUSTOMIZATION
    // =========================================================
    @Bean
    public OAuth2TokenCustomizer<JwtEncodingContext> jwtCustomizer() {
        return context -> {
            if (context.getTokenType().getValue().equals("access_token") ||
                    context.getTokenType().getValue().equals(OidcParameterNames.ID_TOKEN)) {

                Authentication principal = context.getPrincipal();
                String username = principal.getName();

                Optional.ofNullable(authService.getUserByUsername(username)).ifPresent(user -> {
                    JwtClaimsSet.Builder claims = context.getClaims();
                    claims.claim("roles", authService.getRoles(user));
                    claims.claim("features", authService.getFeatures(user));
                    claims.claim("sub", username);
                    claims.claim("preferred_username", user.getUsername());
                    claims.claim("exp_min", tokenExpirationTime);
                    if (user.getEmail() != null) {
                        claims.claim("email", user.getEmail());
                    }
                });
            }
        };
    }

    @Bean
    public OAuth2TokenGenerator<?> tokenGenerator(JWKSource<SecurityContext> jwkSource, OAuth2TokenCustomizer<JwtEncodingContext> jwtCustomizer) {
        JwtGenerator jwtGenerator = new JwtGenerator(new NimbusJwtEncoder(jwkSource));
        jwtGenerator.setJwtCustomizer(jwtCustomizer);

        OAuth2TokenGenerator<OAuth2RefreshToken> refreshTokenOAuth2TokenGenerator = new CustomOAuth2RefreshTokenGenerator();

        return new DelegatingOAuth2TokenGenerator(jwtGenerator, refreshTokenOAuth2TokenGenerator);
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter defaultConverter = new JwtGrantedAuthoritiesConverter();

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Collection<GrantedAuthority> authorities = new ArrayList<>(defaultConverter.convert(jwt));
            Object featuresClaim = jwt.getClaims().get("features");
            if (featuresClaim instanceof Collection<?>) {
                ((Collection<?>) featuresClaim).forEach(f -> authorities.add(new SimpleGrantedAuthority(f.toString())));
            }
            Object rolesClaim = jwt.getClaims().get("roles");
            if (rolesClaim instanceof Collection<?>) {
                ((Collection<?>) rolesClaim)
                        .forEach(r -> authorities.add(new SimpleGrantedAuthority("ROLE_" + r.toString())));
            }
            return authorities;
        });
        return converter;
    }

    // =========================================================
    // REFRESH TOKEN CUSTOM LOGIC
    // =========================================================
    public static final class CustomOAuth2RefreshTokenGenerator implements OAuth2TokenGenerator<OAuth2RefreshToken> {
        private final StringKeyGenerator refreshTokenGenerator = new Base64StringKeyGenerator(Base64.getUrlEncoder().withoutPadding(), 96);
        private final Clock clock = Clock.systemUTC();

        public OAuth2RefreshToken generate(OAuth2TokenContext context) {
            if (!OAuth2TokenType.REFRESH_TOKEN.equals(context.getTokenType())) {
                return null;
            } else {
                Instant issuedAt = this.clock.instant();
                Instant expiresAt = issuedAt.plus(context.getRegisteredClient().getTokenSettings().getRefreshTokenTimeToLive());
                return new OAuth2RefreshToken(this.refreshTokenGenerator.generateKey(), issuedAt, expiresAt);
            }
        }
    }

    private static final class PublicClientRefreshTokenAuthentication extends OAuth2ClientAuthenticationToken {
        public PublicClientRefreshTokenAuthentication(String clientId) {
            super(clientId, ClientAuthenticationMethod.NONE, null, null);
        }
        public PublicClientRefreshTokenAuthentication(RegisteredClient registeredClient) {
            super(registeredClient, ClientAuthenticationMethod.NONE, null);
        }
    }

    private static final class PublicClientRefreshTokenAuthenticationConverter implements AuthenticationConverter {
        @Override
        public @org.jspecify.annotations.Nullable Authentication convert(HttpServletRequest request) {
            String grantType = request.getParameter(OAuth2ParameterNames.GRANT_TYPE);
            if (!AuthorizationGrantType.REFRESH_TOKEN.getValue().equals(grantType)) {
                return null;
            }
            String clientId = request.getParameter(OAuth2ParameterNames.CLIENT_ID);
            if (!StringUtils.hasText(clientId)) {
                return null;
            }
            return new PublicClientRefreshTokenAuthentication(clientId);
        }
    }

    private final class PublicClientRefreshProvider implements AuthenticationProvider {
        private final RegisteredClientRepository registeredClientRepository;

        public PublicClientRefreshProvider(RegisteredClientRepository registeredClientRepository) {
            this.registeredClientRepository = registeredClientRepository;
        }

        @Override
        public Authentication authenticate(@NonNull Authentication authentication) throws AuthenticationException {
            PublicClientRefreshTokenAuthentication auth = (PublicClientRefreshTokenAuthentication) authentication;

            if (!ClientAuthenticationMethod.NONE.equals(auth.getClientAuthenticationMethod())) {
                return null;
            }

            String clientId = Objects.requireNonNull(auth.getPrincipal()).toString();
            RegisteredClient registeredClient = registeredClientRepository.findByClientId(clientId);

            if (registeredClient == null) {
                throw new OAuth2AuthenticationException(new OAuth2Error(OAuth2ErrorCodes.INVALID_CLIENT, "client is not valid", null));
            }
            if (!registeredClient.getClientAuthenticationMethods().contains(auth.getClientAuthenticationMethod())) {
                throw new OAuth2AuthenticationException(new OAuth2Error(OAuth2ErrorCodes.INVALID_CLIENT, "authentication method is not registered with client", null));
            }
            return new PublicClientRefreshTokenAuthentication(registeredClient);
        }

        @Override
        public boolean supports(Class<?> authentication) {
            return PublicClientRefreshTokenAuthentication.class.isAssignableFrom(authentication);
        }
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


}
