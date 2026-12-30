package com.tradepro.security;
import com.tradepro.repo.UserRepository; import jakarta.servlet.*; import jakarta.servlet.http.*; import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder; import org.springframework.security.core.userdetails.UserDetails; import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.stereotype.Component; import org.springframework.web.filter.OncePerRequestFilter; import java.io.IOException;

@Component public class JwtAuthFilter extends OncePerRequestFilter {

 private final JwtService jwt; private final UserRepository users;
 public JwtAuthFilter(JwtService j,UserRepository u){jwt=j;users=u;}
 protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,IOException{
  String h=req.getHeader("Authorization");
  
  if(h!=null&&h.startsWith("Bearer ")&&SecurityContextHolder.getContext().getAuthentication()==null){
   try{String email=jwt.subject(h.substring(7));users.findByEmail(email).ifPresent(u->{var auth=new UsernamePasswordAuthenticationToken(u.getEmail(),null,AuthorityUtils.createAuthorityList("ROLE_USER"));SecurityContextHolder.getContext().setAuthentication(auth);});}
   catch(Exception ignored){SecurityContextHolder.clearContext();}
  } chain.doFilter(req,res);
 }
}
