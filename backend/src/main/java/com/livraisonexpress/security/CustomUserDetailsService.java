package com.livraisonexpress.security;

import com.livraisonexpress.model.Personnel;
import com.livraisonexpress.repository.PersonnelRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final PersonnelRepository personnelRepository;

    public CustomUserDetailsService(PersonnelRepository personnelRepository) {
        this.personnelRepository = personnelRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        Personnel personnel = personnelRepository.findByLogin(login)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé avec le login : " + login));

        String role = "ROLE_USER";
        if (personnel.getPoste() != null && personnel.getPoste().getLibelle() != null) {
            String libelle = personnel.getPoste().getLibelle();
            if ("LIVREUR".equals(libelle)) {
                role = "ROLE_LIVREUR";
            } else if ("CONTROLEUR".equals(libelle)) {
                role = "ROLE_CONTROLEUR";
            }
        }

        return new User(
                personnel.getLogin(),
                personnel.getMotP(),
                Collections.singletonList(new SimpleGrantedAuthority(role))
        );
    }
}
