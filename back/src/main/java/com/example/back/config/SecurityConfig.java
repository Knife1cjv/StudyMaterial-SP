package com.example.back.config;

import com.exam.common.LoginUser;
import com.exam.config.JwtAuthenticationFilter;
import com.exam.service.impl.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.csrf().disable()
            .cors()
            .and()
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            .authorizeRequests()
            .antMatchers("/auth/login", "/auth/register").permitAll()
            .antMatchers("/config/public").permitAll()
            .antMatchers("/uploads/**").permitAll()
            .antMatchers(HttpMethod.GET, "/material/**").permitAll()
            .antMatchers(HttpMethod.POST, "/material/download/**").permitAll()
            .antMatchers(HttpMethod.GET, "/category/**").permitAll()
            .antMatchers(HttpMethod.GET, "/subject/**").permitAll()
            .antMatchers(HttpMethod.GET, "/platform/**").permitAll()
            .antMatchers(HttpMethod.GET, "/announcement/**").permitAll()
            .antMatchers("/admin/**").hasRole("ADMIN")
            .antMatchers("/auditor/**").hasAnyRole("AUDITOR", "ADMIN")
            .anyRequest().authenticated()
            .and()
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
    }
}
