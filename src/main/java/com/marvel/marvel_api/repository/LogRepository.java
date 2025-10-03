package com.marvel.marvel_api.repository;

import com.marvel.marvel_api.entity.ApiCallLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LogRepository extends JpaRepository<ApiCallLog, Long> {
}
