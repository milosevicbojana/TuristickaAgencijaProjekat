package com.example.demo.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http.authorizeHttpRequests(requests -> requests
				.requestMatchers("/", "/index.jsp", "/filter", "/index", "/korisnici/**", "/logIn/register.jsp", "/logIn/login.jsp").permitAll()
				.requestMatchers("/korisnikRez/**", "/korisnik/**").hasRole("USER")
				.requestMatchers("/admin/", "/admin/statistika", "/korisnici/admin", "/admin/obrisiAranzman/", "/admin/izmeniAranzman/", 
						"/admin/sacuvajIzmeneAranzmana", "/dodajAranzman", "/admin/sacuvajAranzman").hasRole("ADMIN")
				.anyRequest().authenticated())

				.formLogin(form -> form
						.loginPage("/logIn/login.jsp")
						.loginProcessingUrl("/login")
						.defaultSuccessUrl("/korisnici/login1")
						.permitAll()
				)
				.logout(logout -> logout
						.logoutSuccessUrl("/korisnici/logout")
						.permitAll()
				)
				.exceptionHandling(handling -> handling
						.accessDeniedPage("/jsp/access_denied.jsp"))
				.csrf(csrf -> csrf.disable());
		return http.build();

	}

	@Bean
	public AuthenticationManager authenticationManager(CustomUserDetailsService userDetailsService,
			PasswordEncoder passwordEncoder) {
		DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
		provider.setUserDetailsService(userDetailsService);
		provider.setPasswordEncoder(passwordEncoder);
		return new ProviderManager(provider);
	}

	@Bean
	PasswordEncoder getPasswordEncoder() {
		return new BCryptPasswordEncoder();
	}

}