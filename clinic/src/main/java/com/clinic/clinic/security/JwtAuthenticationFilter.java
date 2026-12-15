package com.clinic.clinic.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtService jwtService,CustomUserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }
// مثال توكين
// Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJtb2hhbWVkQGdtYWlsLmNvbSJ9.signature123
//     Authorization
// اسم الـ Header اللي بنبعت فيه بيانات المصادقة.
// Bearer
// نوع المصادقة، ومعناه إن الطلب بيقدم Token كوسيلة لإثبات الهوية.
// eyJhbGciOiJIUzI1NiJ9...
// قيمة الـ JWT Token نفسه، وده اللي السيرفر بيتحقق منه.

    @Override
    protected void doFilterInternal( 
        HttpServletRequest request,   //ده الطلب اللي جاي من المستخدم للسيرفر.
        HttpServletResponse response, //ده الـ رد اللي السيرفر هيبعته للمستخدم
        FilterChain filterChain       //- ده المسؤول عن تمرير الطلب للفلتر اللي بعده أو للمرحلة التالية في النظام.
    )
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }
        //token
        //  Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJtb2hhbWVkQGdtYWlsLmNvbSJ9.signature123

        String token = header.substring(7);
        // eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJtb2hhbWVkQGdtYWlsLmNvbSJ9.signature123

        if (jwtService.isTokenValid(token)
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                String email = jwtService.extractEmail(token);
                UserDetails userDetails = userDetailsService.loadUserByUsername(email);

                UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken( userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authToken);
            } catch (UsernameNotFoundException e) {
                // المستخدم اتحذف: نكمّل من غير مصادقة
            }
        }

        filterChain.doFilter(request, response);
    }
}