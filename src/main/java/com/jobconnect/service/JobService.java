package com.jobconnect.service;

import com.jobconnect.model.Job;
import com.jobconnect.model.User;
import com.jobconnect.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class JobService {
    @Autowired
    private JobRepository jobRepository;

    public Job save(Job job) {
        return jobRepository.save(job);
    }

    public List<Job> findJobsByEmployer(User employer) {
        return jobRepository.findAll()
                            .stream()
                            .filter(job -> job.getEmployer().equals(employer))
                            .toList();
    }

    public void deleteById(Long id) {
        jobRepository.deleteById(id);
    }
    
    public List<Job> findAll() {
        return jobRepository.findAll();
    }

    public Optional<Job> findById(Long id) {
        return jobRepository.findById(id);
    }
}
