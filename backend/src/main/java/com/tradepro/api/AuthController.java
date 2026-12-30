package com.tradepro.api;
import com.tradepro.domain.User; import com.tradepro.repo.UserRepository; import com.tradepro.security.JwtService;
import jakarta.validation.Valid; import jakarta.validation.constraints.*; import org.springframework.http.*; import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final UserRepository users;private final PasswordEncoder encoder;private final JwtService jwt;
 public AuthController(UserRepository u,PasswordEncoder e,JwtService j){users=u;encoder=e;jwt=j;}
 public record Register(@NotBlank @Size(max=100) String name,@Email @NotBlank String email,@NotBlank @Size(min=12,max=72) String password){}
 public record Login(@Email @NotBlank String email,@NotBlank String password){}
 @PostMapping("/register") public ResponseEntity<?> register(@Valid @RequestBody Register r){
  String email=r.email().trim().toLowerCase();if(users.existsByEmail(email))return ResponseEntity.status(409).body(Map.of("error","Email already registered"));
  User u=users.save(new User(r.name().trim(),email,encoder.encode(r.password())));return ResponseEntity.status(201).body(Map.of("token",jwt.generate(u.getEmail()),"name",u.getName(),"email",u.getEmail()));
 }
 
 @PostMapping("/login") public ResponseEntity<?> login(@Valid @RequestBody Login r){
  User u=users.findByEmail(r.email().trim().toLowerCase()).orElse(null);
  if(u==null||!encoder.matches(r.password(),u.getPasswordHash()))return ResponseEntity.status(401).body(Map.of("error","Invalid email or password"));
  return ResponseEntity.ok(Map.of("token",jwt.generate(u.getEmail()),"name",u.getName(),"email",u.getEmail()));
 }
}