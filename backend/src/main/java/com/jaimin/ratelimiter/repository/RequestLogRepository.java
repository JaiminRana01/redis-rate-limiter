package com.jaimin.ratelimiter.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jaimin.ratelimiter.model.RequestLog;

public interface RequestLogRepository extends JpaRepository<RequestLog, Long>{
    
}
