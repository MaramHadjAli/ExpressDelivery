package com.livraisonexpress.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "Livraisons")
@Data
public class Livraison {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "commande_id")
    private Commande commande;

    @ManyToOne
    @JoinColumn(name = "livreur_id")
    private Personnel livreur;

    private String statut;
}
