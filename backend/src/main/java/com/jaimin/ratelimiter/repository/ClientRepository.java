package com.jaimin.ratelimiter.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jaimin.ratelimiter.model.Client;


public interface ClientRepository extends JpaRepository<Client, Long>{
    Optional<Client> findByApiKey(String apiKey);
}
