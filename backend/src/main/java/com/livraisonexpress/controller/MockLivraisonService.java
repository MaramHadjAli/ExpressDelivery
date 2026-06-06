package com.livraisonexpress.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;

@Service
public class MockLivraisonService implements LivraisonController.LivraisonService {

    @Override
    public Page<LivraisonController.LivraisonListDTO> getLivraisons(String date, String etat, String ville, String search, String username, Collection<? extends GrantedAuthority> authorities, Pageable pageable) {
        return new PageImpl<>(Collections.emptyList(), pageable, 0);
    }

    @Override
    public LivraisonController.LivraisonDetailDTO getLivraisonDetail(Long id, String username, Collection<? extends GrantedAuthority> authorities) {
        return new LivraisonController.LivraisonDetailDTO();
    }

    @Override
    public void updateStatus(Long id, String newStatus, String remark, String username, Collection<? extends GrantedAuthority> authorities) {
        // Mock implementation
    }

    @Override
    public LivraisonController.StatsDTO getStats(String username, Collection<? extends GrantedAuthority> authorities) {
        return new LivraisonController.StatsDTO();
    }
}
