package vn.dungmount.jobsite.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import vn.dungmount.jobsite.service.SubscriberService;

@Component
public class EmailScheduler {
    private static final Logger log = LoggerFactory.getLogger(EmailScheduler.class);

    private final SubscriberService subscriberService;

    public EmailScheduler(SubscriberService subscriberService) {
        this.subscriberService = subscriberService;
    }

    // For local testing, use: @Scheduled(cron = "0 * * * * *")
    @Scheduled(cron = "0 0 8 * * *", zone = "Asia/Ho_Chi_Minh")
    public void sendDailyJobAlerts() {
        log.info("Starting scheduled subscriber job alert publication");
        subscriberService.sendSubscribersEmailJobs();
    }
}
