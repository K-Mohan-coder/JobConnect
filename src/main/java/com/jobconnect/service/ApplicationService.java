// ApplicationService.java
package com.jobconnect.service;

import com.jobconnect.model.Application;
import com.jobconnect.model.Job;
import com.jobconnect.model.User;

import java.util.List;
import java.util.Optional;

public interface ApplicationService {
//    Application applyToJob(User seeker, Job job);
    List<Application> getApplicationsByJob(Optional<Job> job);
    List<Application> getApplicationsBySeeker(User seeker);
	Application applyToJob(User seeker, Job job);
	 boolean hasAlreadyApplied(User seeker, Job job);
	List<Application> getApplicationsByJob(Job job);

}
