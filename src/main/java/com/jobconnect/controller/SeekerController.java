package com.jobconnect.controller;

import com.jobconnect.model.Job;
import com.jobconnect.model.User;
import com.jobconnect.service.ApplicationService;
import com.jobconnect.service.JobService;
import com.jobconnect.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
public class SeekerController {

    @Autowired
    private JobService jobService;

    @Autowired
    private UserService userService;

    @Autowired
    private ApplicationService applicationService;

    @GetMapping("/seeker")
    public String seekerDashboard() {
        return "seeker/dashboard";
    }

    @GetMapping("/seeker/jobs")
    public String listJobs(Model model) {
        List<Job> jobs = jobService.findAll();  // List all jobs
        model.addAttribute("jobs", jobs);
        return "seeker/job-list";
    }

    @GetMapping("/seeker/job/{id}")
    public String jobDetails(@PathVariable Long id, Model model, Principal principal) {
        Job job = jobService.findById(id).orElseThrow();
        model.addAttribute("job", job);

        boolean alreadyApplied = false;
        if (principal != null) {
            User seeker = userService.findByUsername(principal.getName()).orElseThrow();
            alreadyApplied = applicationService.hasAlreadyApplied(seeker, job);
        }
        model.addAttribute("alreadyApplied", alreadyApplied);

        return "seeker/job-details";
    }

	@PostMapping("/seeker/job/{id}/apply")
	public String applyToJob(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
	    try {
	        Job job = jobService.findById(id).orElseThrow();
	        User seeker = userService.findByUsername(principal.getName()).orElseThrow();
	
	        applicationService.applyToJob(seeker, job);
	        redirectAttributes.addFlashAttribute("successMessage", "Application submitted successfully!");
	    } catch (IllegalStateException ex) {
	        // Duplicate application case
	        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
	    } catch (Exception e) {
	        redirectAttributes.addFlashAttribute("errorMessage", "Error submitting application. Please try again.");
	    }
	    return "redirect:/seeker/job/" + id;
	}

}
