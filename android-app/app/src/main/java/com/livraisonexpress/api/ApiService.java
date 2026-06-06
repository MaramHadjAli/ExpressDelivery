package com.livraisonexpress.api;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    @POST("auth/login")
    Call<AuthResponse> login(@Body AuthRequest request);

    @GET("livraisons")
    Call<ApiResponse<List<LivraisonDTO>>> getLivraisons(
            @Header("Authorization") String token,
            @Query("page") int page,
            @Query("size") int size,
            @Query("date") String date,
            @Query("etat") String etat,
            @Query("search") String search
    );

    @GET("livraisons/{id}")
    Call<ApiResponse<LivraisonDetailDTO>> getLivraisonDetail(
            @Header("Authorization") String token,
            @Path("id") int id
    );

    @PATCH("livraisons/{id}/status")
    Call<ApiResponse<Void>> updateStatus(
            @Header("Authorization") String token,
            @Path("id") int id,
            @Body StatusUpdateRequest request
    );

    @GET("stats/dashboard")
    Call<ApiResponse<StatsDTO>> getDashboardStats(
            @Header("Authorization") String token,
            @Query("date") String date
    );

    @GET("messages/{commandeId}")
    Call<ApiResponse<List<MessageDTO>>> getMessages(
            @Header("Authorization") String token,
            @Path("commandeId") int commandeId
    );

    class AuthRequest {
        public String login;
        public String password;
    }

    class AuthResponse {
        public String token;
        public int userId;
        public String role;
        public String nom;
        public String photo;
    }

    class ApiResponse<T> {
        public boolean success;
        public T data;
        public String message;
    }

    class LivraisonDTO {
        public int id;
        public String commandeNumero;
        public String clientNom;
        public String ville;
        public String statut;
        public double montant;
    }

    class LivraisonDetailDTO {
        public int id;
        public Map<String, String> client;
        public Map<String, Object> commande;
        public Map<String, String> livreur;
        public List<Map<String, String>> historique;
    }

    class StatusUpdateRequest {
        public String newStatus;
        public String remark;
    }

    class StatsDTO {
        public int totalJour;
        public int enCours;
        public int echecs;
        public double tauxReussite;
        public int totalLivraisons;
        public int livrees;
        public int problemes;
        public List<CityStatDTO> parVille;
    }

    class CityStatDTO {
        public String ville;
        public int total;
        public int livrees;
    }

    class MessageDTO {
        public long id;
        public int senderId;
        public int receiverId;
        public int commandeId;
        public String content;
        public boolean isUrgence;
        public String timestamp;
    }
}
