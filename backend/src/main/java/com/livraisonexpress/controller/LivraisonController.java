package com.livraisonexpress.controller;

import com.livraisonexpress.dto.ApiResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class LivraisonController {

    private final LivraisonService livraisonService;

    public LivraisonController(LivraisonService livraisonService) {
        this.livraisonService = livraisonService;
    }

    @GetMapping("/livraisons")
    @PreAuthorize("hasAnyRole('LIVREUR', 'CONTROLEUR')")
    public ResponseEntity<ApiResponse<List<LivraisonListDTO>>> getLivraisons(
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String etat,
            @RequestParam(required = false) String ville,
            @RequestParam(required = false) String search,
            Authentication authentication,
            Pageable pageable) {
        Page<LivraisonListDTO> page = livraisonService.getLivraisons(date, etat, ville, search, authentication.getName(), authentication.getAuthorities(), pageable);
        return ResponseEntity.ok(ApiResponse.success(page.getContent()));
    }

    @GetMapping("/livraisons/{id}")
    @PreAuthorize("hasAnyRole('LIVREUR', 'CONTROLEUR')")
    public ResponseEntity<ApiResponse<LivraisonDetailDTO>> getLivraisonDetail(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success(livraisonService.getLivraisonDetail(id, authentication.getName(), authentication.getAuthorities())));
    }

    @PatchMapping("/livraisons/{id}/status")
    @PreAuthorize("hasAnyRole('LIVREUR', 'CONTROLEUR')")
    public ResponseEntity<Void> updateStatus(
            @PathVariable Long id,
            @RequestBody StatusUpdateRequest request,
            Authentication authentication) {
        livraisonService.updateStatus(id, request.getNewStatus(), request.getRemark(), authentication.getName(), authentication.getAuthorities());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/stats/dashboard")
    @PreAuthorize("hasAnyRole('LIVREUR', 'CONTROLEUR')")
    public ResponseEntity<StatsDTO> getDashboardStats(Authentication authentication) {
        return ResponseEntity.ok(livraisonService.getStats(authentication.getName(), authentication.getAuthorities()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgument(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }

    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<String> handleSecurityException(SecurityException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
    }

    public interface LivraisonService {
        Page<LivraisonListDTO> getLivraisons(String date, String etat, String ville, String search, String username, java.util.Collection<? extends org.springframework.security.core.GrantedAuthority> authorities, Pageable pageable);
        LivraisonDetailDTO getLivraisonDetail(Long id, String username, java.util.Collection<? extends org.springframework.security.core.GrantedAuthority> authorities);
        void updateStatus(Long id, String newStatus, String remark, String username, java.util.Collection<? extends org.springframework.security.core.GrantedAuthority> authorities);
        StatsDTO getStats(String username, java.util.Collection<? extends org.springframework.security.core.GrantedAuthority> authorities);
    }

    public static class LivraisonListDTO {
        private Long id;
        private String commandeNumero;
        private String clientNom;
        private String ville;
        private String statut;
        private Double montant;
        private String livreurNom;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getCommandeNumero() { return commandeNumero; }
        public void setCommandeNumero(String commandeNumero) { this.commandeNumero = commandeNumero; }
        public String getClientNom() { return clientNom; }
        public void setClientNom(String clientNom) { this.clientNom = clientNom; }
        public String getVille() { return ville; }
        public void setVille(String ville) { this.ville = ville; }
        public String getStatut() { return statut; }
        public void setStatut(String statut) { this.statut = statut; }
        public Double getMontant() { return montant; }
        public void setMontant(Double montant) { this.montant = montant; }
        public String getLivreurNom() { return livreurNom; }
        public void setLivreurNom(String livreurNom) { this.livreurNom = livreurNom; }
    }

    public static class LivraisonDetailDTO {
        private Long id;
        private Map<String, String> client;
        private Map<String, Object> commande;
        private Map<String, String> livreur;
        private List<Map<String, String>> historique;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Map<String, String> getClient() { return client; }
        public void setClient(Map<String, String> client) { this.client = client; }
        public Map<String, Object> getCommande() { return commande; }
        public void setCommande(Map<String, Object> commande) { this.commande = commande; }
        public Map<String, String> getLivreur() { return livreur; }
        public void setLivreur(Map<String, String> livreur) { this.livreur = livreur; }
        public List<Map<String, String>> getHistorique() { return historique; }
        public void setHistorique(List<Map<String, String>> historique) { this.historique = historique; }
    }

    public static class StatusUpdateRequest {
        private String newStatus;
        private String remark;

        public String getNewStatus() { return newStatus; }
        public void setNewStatus(String newStatus) { this.newStatus = newStatus; }
        public String getRemark() { return remark; }
        public void setRemark(String remark) { this.remark = remark; }
    }

    public static class StatsDTO {
        private Integer totalJour;
        private Integer enCours;
        private Integer echecs;
        private Double tauxReussite;
        private Map<String, Integer> parVille;
        private Map<String, Integer> parLivreur;

        public Integer getTotalJour() { return totalJour; }
        public void setTotalJour(Integer totalJour) { this.totalJour = totalJour; }
        public Integer getEnCours() { return enCours; }
        public void setEnCours(Integer enCours) { this.enCours = enCours; }
        public Integer getEchecs() { return echecs; }
        public void setEchecs(Integer echecs) { this.echecs = echecs; }
        public Double getTauxReussite() { return tauxReussite; }
        public void setTauxReussite(Double tauxReussite) { this.tauxReussite = tauxReussite; }
        public Map<String, Integer> getParVille() { return parVille; }
        public void setParVille(Map<String, Integer> parVille) { this.parVille = parVille; }
        public Map<String, Integer> getParLivreur() { return parLivreur; }
        public void setParLivreur(Map<String, Integer> parLivreur) { this.parLivreur = parLivreur; }
    }
}
