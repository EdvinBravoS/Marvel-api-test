package com.marvel.marvel_api.service;

import com.marvel.marvel_api.entity.ApiCallLog;
import com.marvel.marvel_api.repository.LogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LogService {
    private final LogRepository logRepository;

    public LogService(LogRepository logRepository){
        this.logRepository = logRepository;
    }

    public void saveLog(String endpoint){
        ApiCallLog newLog = new ApiCallLog();
        newLog.setEndpoint(endpoint);
        newLog.setTimestamp(LocalDateTime.now());
        logRepository.save(newLog);
    }

    public List<ApiCallLog> getAllLogs(){
        return logRepository.findAll();
    }
}
