package com.tradepro.service;
import com.tradepro.domain.User; import com.tradepro.repo.UserRepository; import org.springframework.security.core.context.SecurityContextHolder; import org.springframework.stereotype.Component;
@Component public class CurrentUser {
 private final UserRepository repo; public CurrentUser(UserRepository r){repo=r;}
 public User get(){String email=(String)SecurityContextHolder.getContext().getAuthentication().getPrincipal();return repo.findByEmail(email).orElseThrow();}
}
