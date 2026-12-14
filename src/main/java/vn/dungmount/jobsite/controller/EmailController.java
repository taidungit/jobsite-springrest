package vn.dungmount.jobsite.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import vn.dungmount.jobsite.service.SubscriberService;
import vn.dungmount.jobsite.util.annotation.ApiMessage;

@RestController
@RequestMapping("/api/v1")
public class EmailController {

    private final SubscriberService subscriberService;

    public EmailController(SubscriberService subscriberService) {
        this.subscriberService = subscriberService;
    }

    @PostMapping("/email")
    @ApiMessage("Publish subscriber job alert emails")
    public ResponseEntity<String> publishJobAlertEmails() {
        this.subscriberService.sendSubscribersEmailJobs();
        return ResponseEntity.accepted().body("Job alert email events queued");
    }
}
