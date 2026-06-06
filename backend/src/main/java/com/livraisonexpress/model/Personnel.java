package com.livraisonexpress.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "Personnel")
public class Personnel {

    @Id
    @Column(name = "codepers")
    private Long codepers;

    @Column(name = "nompers")
    private String nom;

    @Column(name = "login")
    private String login;

    @Column(name = "motp")
    private String motP;

    @ManyToOne
    @JoinColumn(name = "codeposte")
    private Postes poste;

    public Personnel() {
    }

    public Personnel(Long codepers, String nom, String login, String motP, Postes poste) {
        this.codepers = codepers;
        this.nom = nom;
        this.login = login;
        this.motP = motP;
        this.poste = poste;
    }

    public Long getCodepers() {
        return codepers;
    }

    public void setCodepers(Long codepers) {
        this.codepers = codepers;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getMotP() {
        return motP;
    }

    public void setMotP(String motP) {
        this.motP = motP;
    }

    public Postes getPoste() {
        return poste;
    }

    public void setPoste(Postes poste) {
        this.poste = poste;
    }

    @Override
    public String toString() {
        return "Personnel{" +
                "codepers=" + codepers +
                ", nom='" + nom + '\'' +
                ", login='" + login + '\'' +
                ", motP='" + motP + '\'' +
                ", poste=" + poste +
                '}';
    }
}
