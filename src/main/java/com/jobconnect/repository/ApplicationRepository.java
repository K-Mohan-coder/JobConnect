// ApplicationRepository.java
package com.jobconnect.repository;

import com.jobconnect.model.Application;
import com.jobconnect.model.Job;
import com.jobconnect.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByJob(Job job);
    List<Application> findBySeeker(User seeker);
    boolean existsBySeekerAndJob(User seeker, Job job);
}
