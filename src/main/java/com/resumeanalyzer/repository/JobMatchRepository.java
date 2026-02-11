package com.resumeanalyzer.repository;

import com.resumeanalyzer.model.entity.JobMatch;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JobMatchRepository extends MongoRepository<JobMatch, String> {
}
