package vn.dungmount.jobsite.messaging.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;

import vn.dungmount.jobsite.domain.event.JobAlertEmailEvent;
import vn.dungmount.jobsite.messaging.producer.EmailEventProducer;
import vn.dungmount.jobsite.service.EmailService;

@Component
public class EmailEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(EmailEventConsumer.class);

    private final EmailService emailService;

    public EmailEventConsumer(EmailService emailService) {
        this.emailService = emailService;
    }

    @RetryableTopic(
            attempts = "3",
            backoff = @Backoff(delay = 2000, multiplier = 2.0),
            dltTopicSuffix = "-dlt")
    @KafkaListener(topics = EmailEventProducer.TOPIC, groupId = "jobsite-email-group")
    public void consume(JobAlertEmailEvent event) {
        emailService.sendEmailFromTemplateOrThrow(event);
    }

    @DltHandler
    public void handleDlt(JobAlertEmailEvent event) {
        log.error("Job alert email for {} failed after retries and was sent to the DLT", event.getTo());
    }
}
