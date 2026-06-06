package com.livraisonexpress.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.Date;

@Entity
@Table(name = "Commandes")
@Data
public class Commande {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String numero;
    private Date date;
    private Double montantTotal;
    private String statut;

    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;
}
