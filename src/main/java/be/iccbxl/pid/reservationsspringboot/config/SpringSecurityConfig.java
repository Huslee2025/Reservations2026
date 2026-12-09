package be.iccbxl.pid.reservationsspringboot.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder.BCryptVersion;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;

import be.iccbxl.pid.reservationsspringboot.repository.UserRepository;
import jakarta.servlet.DispatcherType;

@Configuration
@EnableMethodSecurity(prePostEnabled = true)
public class SpringSecurityConfig {

  @Bean
  public PasswordEncoder passwordEncoder() {

    return new BCryptPasswordEncoder(BCryptVersion.$2Y, 12);

  }

  @Bean
  public AuthenticationManager authenticationManager(
      final AuthenticationConfiguration authenticationConfiguration) throws Exception {
    return authenticationConfiguration.getAuthenticationManager();
  }

  @Bean
  public SecurityFilterChain configure(final HttpSecurity http, UserRepository userRepository) throws Exception {

    return http.cors(Customizer.withDefaults())
        .csrf(Customizer.withDefaults())
        .authorizeHttpRequests(auth -> { auth 

          //Autoriser les erreurs
          .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

          //Accès public aux images
          .requestMatchers(HttpMethod.GET,"/images/**").permitAll()

          //Pages accessibles à tous
          .requestMatchers("/").permitAll()
          .requestMatchers("/login","/login**","/css/**","/js/**","/forgot-password","/reset-password","/reset-success","/register").permitAll()

          //Création d'un artiste : ADMIN uniquement
          .requestMatchers("/artists/create").hasRole("ADMIN")

          //Consultation des artistes : publique
          .requestMatchers(HttpMethod.GET,"/artists","/artists/{id}").permitAll()

          //Consultation des types : publique
          .requestMatchers(HttpMethod.GET,"/types","/types/{id}").permitAll()

          //Consultation des localités : publique
          .requestMatchers(HttpMethod.GET, "/localities","/localities/{id}").permitAll()

          //Consultation des spectacles : publique
          .requestMatchers(HttpMethod.GET,"/shows").permitAll()
          .requestMatchers(HttpMethod.GET,"/shows/{id}").permitAll()

          //Consultation des représentations
          .requestMatchers(HttpMethod.GET,"/representations","/representations/{id}").permitAll()

          //Toutes les autres opérations sur les artistes : ADMIN
          .requestMatchers("/artists","/artists/**").hasRole("ADMIN")

          //Accès réservé aux utilisateurs selon leur rôle
          .requestMatchers("/admin","/admin/**").hasRole("ADMIN")
          .requestMatchers("/user").hasRole("MEMBER")

          //Consultation et gestion des rôles : ADMIN uniquement
          .requestMatchers("/roles","/roles/**").hasRole("ADMIN")

          //API : consultation publique des artistes
          .requestMatchers(HttpMethod.GET, "/api/artists","/api/artists/{id}").permitAll()

          //API : opérations réservées aux administrateurs
          .requestMatchers("/api/admin/**").hasRole("ADMIN")

          //Toutes les autres routes nécessitent une connexion
          .anyRequest().authenticated();
        })
        //Authentification HTTP Basic pour les test de l'API
        .httpBasic(Customizer.withDefaults())
        .formLogin(form -> form
            .loginPage("/login")
            .usernameParameter("login")
            .failureUrl("/login?loginError=true")
            .permitAll())
        .logout(logout -> logout
            .logoutSuccessUrl("/login?logoutSuccess=true")
            .deleteCookies("JSESSIONID")
            .permitAll())
        .exceptionHandling(exception -> exception
            .authenticationEntryPoint(
                new LoginUrlAuthenticationEntryPoint("/login?loginRequired=true")))
      .addFilterAfter(
         new DeletedAccountFilter(userRepository),
          AnonymousAuthenticationFilter.class)
        .build();
  }

}
