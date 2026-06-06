package com.livraisonexpress;

import com.livraisonexpress.model.Personnel;
import com.livraisonexpress.model.Postes;
import com.livraisonexpress.repository.PersonnelRepository;
import com.livraisonexpress.repository.PostesRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class LivraisonExpressApplication {

    public static void main(String[] args) {
        SpringApplication.run(LivraisonExpressApplication.class, args);
    }

    @Bean
    public CommandLineRunner initData(PersonnelRepository personnelRepo, PostesRepository postesRepo, PasswordEncoder encoder) {
        return args -> {
            // Création des postes
            if (postesRepo.count() == 0) {
                postesRepo.save(new Postes(1, "CONTROLEUR", 1));
                postesRepo.save(new Postes(2, "LIVREUR", 2));
            }

            // Création/Mise à jour de l'admin
            Personnel admin = personnelRepo.findByLogin("admin").orElse(null);
            Postes adminPoste = postesRepo.findById(1).orElse(null);
            
            if (admin == null) {
                admin = new Personnel();
                admin.setCodepers(1L);
                admin.setNom("Admin Test");
                admin.setLogin("admin");
            }
            admin.setMotP(encoder.encode("password"));
            admin.setPoste(adminPoste);
            personnelRepo.save(admin);
            System.out.println(">>> Utilisateur 'admin' prêt (mdp: password)");

            // Création/Mise à jour du livreur
            Personnel livreur = personnelRepo.findByLogin("livreur").orElse(null);
            Postes livreurPoste = postesRepo.findById(2).orElse(null);
            
            if (livreur == null) {
                livreur = new Personnel();
                livreur.setCodepers(2L);
                livreur.setNom("Jean Livreur");
                livreur.setLogin("livreur");
            }
            livreur.setMotP(encoder.encode("password"));
            livreur.setPoste(livreurPoste);
            personnelRepo.save(livreur);
            System.out.println(">>> Utilisateur 'livreur' prêt (mdp: password)");
        };
    }
}