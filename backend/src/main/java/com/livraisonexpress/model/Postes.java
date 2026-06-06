package com.livraisonexpress.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "Postes")
public class Postes {

    @Id
    @Column(name = "codeposte")
    private Integer codeposte;

    @Column(name = "libelle")
    private String libelle;

    @Column(name = "indice")
    private Integer indice;

    public Postes() {
    }

    public Postes(Integer codeposte, String libelle, Integer indice) {
        this.codeposte = codeposte;
        this.libelle = libelle;
        this.indice = indice;
    }

    public Integer getCodeposte() {
        return codeposte;
    }

    public void setCodeposte(Integer codeposte) {
        this.codeposte = codeposte;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public Integer getIndice() {
        return indice;
    }

    public void setIndice(Integer indice) {
        this.indice = indice;
    }

    @Override
    public String toString() {
        return "Postes{" +
                "codeposte=" + codeposte +
                ", libelle='" + libelle + '\'' +
                ", indice=" + indice +
                '}';
    }
}
