package com.shariq.shariqtech.model;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * A contact form submission. The table is created by Flyway
 * (db/migration/V1__create_contact_submission.sql, extended in V2), not by
 * Hibernate - any change here needs a matching migration or startup validation
 * will fail.
 *
 * <p>{@code name} holds the full name. Submissions made before V2 only have that,
 * so the split name, company, job title, country and consent columns are
 * nullable in the database even though the form requires them now.
 */
@Entity
@Table(name = "contact_submission")
public class ContactSubmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 130)
    private String name;

    @Column(name = "first_name", length = 60)
    private String firstName;

    @Column(name = "last_name", length = 60)
    private String lastName;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(length = 120)
    private String company;

    @Column(name = "job_title", length = 100)
    private String jobTitle;

    @Column(length = 100)
    private String country;

    @Column(nullable = false, length = 2000)
    private String message;

    @Column(name = "privacy_accepted_at")
    private Instant privacyAcceptedAt;

    @Column(name = "received_at", nullable = false)
    private Instant receivedAt;

    protected ContactSubmission() {}

    public ContactSubmission(String firstName, String lastName, String email, String company,
                             String jobTitle, String country, String message, Instant receivedAt) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.name = firstName + " " + lastName;
        this.email = email;
        this.company = company;
        this.jobTitle = jobTitle;
        this.country = country;
        this.message = message;
        // The form cannot be submitted without ticking the privacy box.
        this.privacyAcceptedAt = receivedAt;
        this.receivedAt = receivedAt;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getCompany() { return company; }
    public String getJobTitle() { return jobTitle; }
    public String getCountry() { return country; }
    public String getMessage() { return message; }
    public Instant getPrivacyAcceptedAt() { return privacyAcceptedAt; }
    public Instant getReceivedAt() { return receivedAt; }
}
