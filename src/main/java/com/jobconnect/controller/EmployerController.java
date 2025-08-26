package com.jobconnect.controller;

import com.jobconnect.model.Application;
import com.jobconnect.model.Job;
import com.jobconnect.model.User;
import com.jobconnect.service.ApplicationService;
import com.jobconnect.service.JobService;
import com.jobconnect.service.UserService;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/employer")
public class EmployerController {

    private static final String JOB2 = "job";

    @Autowired
    private JobService jobService;

    @Autowired
    private UserService userService;

    @Autowired
    private ApplicationService applicationService;

    // Employer Dashboard
    @GetMapping
    public String employerDashboard() {
        return "employer/dashboard";
    }

    // Show form to post new job
    @GetMapping("/job-post")
    public String showJobPostForm(Model model) {
        model.addAttribute(JOB2, new Job());
        return "employer/job-post";
    }

    // Handle job post form submission
    @PostMapping("/job-post")
    public String postJob(@Valid @ModelAttribute(JOB2) Job job, BindingResult result, Principal principal) {
        if (result.hasErrors()) {
            return "employer/job-post";
        }

        User employer = userService.findByUsername(principal.getName()).orElseThrow();

        job.setEmployer(employer);
        jobService.save(job);

        return "redirect:/employer/jobs";
    }

    // View all jobs posted by employer
    @GetMapping("/jobs")
    public String listJobs(Model model, Principal principal) {
        User employer = userService.findByUsername(principal.getName()).orElseThrow();
        List<Job> jobs = jobService.findJobsByEmployer(employer);
        model.addAttribute("jobs", jobs);
        return "employer/job-list";
    }

    // Delete a job post by id
    @PostMapping("/job-delete/{id}")
    public String deleteJob(@PathVariable Long id, Principal principal) {
        jobService.deleteById(id);
        return "redirect:/employer/jobs";
    }
    
    // New method to list applicants of a job
    @GetMapping("/job/{jobId}/applications")
    public String listApplicants(@PathVariable Long jobId, Model model, Principal principal) {
        Optional<Job> jobOptional = jobService.findById(jobId);
        if (!jobOptional.isPresent()) {
            return "redirect:/employer/jobs"; // Redirect only if job not found
        }
        Job job = jobOptional.get();
        List<Application> applications = applicationService.getApplicationsByJob(job);
        model.addAttribute("job", job);
        model.addAttribute("applications", applications);
        return "employer/applicant-list"; // Show applicant-list.html template
    }


}
