package com.jaimin.ratelimiter.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jaimin.ratelimiter.model.RequestLog;

public interface RequestLogRepository extends JpaRepository<RequestLog, Long>{
    List<RequestLog> findTop50ByOrderByRequestedAtDesc();
}
