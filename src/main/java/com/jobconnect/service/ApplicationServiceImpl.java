package com.jobconnect.service;

import com.jobconnect.model.Application;
import com.jobconnect.model.Job;
import com.jobconnect.model.User;
import com.jobconnect.repository.ApplicationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ApplicationServiceImpl implements ApplicationService {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Override
    public Application applyToJob(User seeker, Job job) {
        // Prevent duplicate applications
        if (hasAlreadyApplied(seeker, job)) {
            throw new IllegalStateException("You have already applied for this job.");
        }
        Application application = new Application();
        application.setSeeker(seeker);
        application.setJob(job);
        application.setAppliedAt(LocalDateTime.now());
        application.setStatus("APPLIED");
        return applicationRepository.save(application);
    }

    @Override
    public List<Application> getApplicationsByJob(Job job) {
        return applicationRepository.findByJob(job);
    }

    @Override
    public List<Application> getApplicationsBySeeker(User seeker) {
        return applicationRepository.findBySeeker(seeker);
    }
    
    @Override
    public boolean hasAlreadyApplied(User seeker, Job job) {
        return applicationRepository.existsBySeekerAndJob(seeker, job);
    }

	@Override
	public List<Application> getApplicationsByJob(Optional<Job> job) {
		// TODO Auto-generated method stub
		return null;
	}
}
