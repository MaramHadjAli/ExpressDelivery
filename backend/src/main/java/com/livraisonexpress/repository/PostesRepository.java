package com.livraisonexpress.repository;

import com.livraisonexpress.model.Postes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PostesRepository extends JpaRepository<Postes, Integer> {
}
