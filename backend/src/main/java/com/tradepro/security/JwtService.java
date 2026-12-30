package com.tradepro.security;
import io.jsonwebtoken.*; import io.jsonwebtoken.security.Keys; import org.springframework.beans.factory.annotation.Value; import org.springframework.stereotype.Service;
import javax.crypto.SecretKey; import java.util.*; import java.time.Instant;

@Service public class JwtService {

 private final SecretKey key; private final long minutes;
 public JwtService(@Value("${app.jwt.secret}") String secret,@Value("${app.jwt.expiration-minutes}") long minutes){
  try{byte[] decoded=Base64.getDecoder().decode(secret);if(decoded.length<32)throw new IllegalArgumentException("JWT secret must decode to 32+ bytes");key=Keys.hmacShaKeyFor(decoded);}
  catch(IllegalArgumentException e){throw new IllegalStateException("JWT_SECRET must be Base64 for at least 32 random bytes",e);}this.minutes=minutes;
 }
 
 public String generate(String email){Instant now=Instant.now();return Jwts.builder().subject(email).issuedAt(Date.from(now)).expiration(Date.from(now.plusSeconds(minutes*60))).signWith(key).compact();}
 public String subject(String token){return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject();}
}
