package vn.dungmount.jobsite.domain.event;

import java.util.List;

import vn.dungmount.jobsite.domain.response.email.ResEmailJob;

public class JobAlertEmailEvent {
    private String to;
    private String subject;
    private String templateName;
    private String username;
    private List<ResEmailJob> jobs;

    public JobAlertEmailEvent() {
    }

    public JobAlertEmailEvent(
            String to,
            String subject,
            String templateName,
            String username,
            List<ResEmailJob> jobs) {
        this.to = to;
        this.subject = subject;
        this.templateName = templateName;
        this.username = username;
        this.jobs = jobs;
    }

    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getTemplateName() {
        return templateName;
    }

    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public List<ResEmailJob> getJobs() {
        return jobs;
    }

    public void setJobs(List<ResEmailJob> jobs) {
        this.jobs = jobs;
    }
}
