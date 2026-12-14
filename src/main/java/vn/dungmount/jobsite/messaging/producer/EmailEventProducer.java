package vn.dungmount.jobsite.messaging.producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

import vn.dungmount.jobsite.domain.event.JobAlertEmailEvent;

@Component
public class EmailEventProducer {
    public static final String TOPIC = "jobsite.email.job-alerts";

    private static final Logger log = LoggerFactory.getLogger(EmailEventProducer.class);

    private final KafkaTemplate<String, JobAlertEmailEvent> kafkaTemplate;

    public EmailEventProducer(KafkaTemplate<String, JobAlertEmailEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendJobAlertEvent(JobAlertEmailEvent event) {
        CompletableFuture<SendResult<String, JobAlertEmailEvent>> sendResult =
                kafkaTemplate.send(TOPIC, event.getTo(), event);
        sendResult.whenComplete((result, error) -> {
                    if (error != null) {
                        log.error("Failed to publish job alert event for recipient {}", event.getTo(), error);
                        return;
                    }

                    log.info("Published job alert event for recipient {} to topic {} partition {} offset {}",
                            event.getTo(),
                            result.getRecordMetadata().topic(),
                            result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset());
                });
        // Wait for the broker acknowledgement so a failed publish is visible to the caller.
        sendResult.join();
    }
}
