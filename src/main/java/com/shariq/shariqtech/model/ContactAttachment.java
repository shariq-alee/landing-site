package com.shariq.shariqtech.model;

import jakarta.persistence.*;

/**
 * The optional file sent with a contact submission, stored in Postgres
 * (table created by db/migration/V2__expand_contact_submission.sql).
 *
 * <p>To download one: {@code SELECT file_name, data FROM contact_attachment
 * WHERE submission_id = ?} and write {@code data} to a file of that name.
 */
@Entity
@Table(name = "contact_attachment")
public class ContactAttachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "submission_id", nullable = false, unique = true)
    private Long submissionId;

    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    @Column(name = "content_type", nullable = false, length = 150)
    private String contentType;

    @Column(name = "size_bytes", nullable = false)
    private long sizeBytes;

    @Column(nullable = false)
    private byte[] data;

    protected ContactAttachment() {}

    public ContactAttachment(Long submissionId, String fileName, String contentType, byte[] data) {
        this.submissionId = submissionId;
        this.fileName = fileName;
        this.contentType = contentType;
        this.sizeBytes = data.length;
        this.data = data;
    }

    public Long getId() { return id; }
    public Long getSubmissionId() { return submissionId; }
    public String getFileName() { return fileName; }
    public String getContentType() { return contentType; }
    public long getSizeBytes() { return sizeBytes; }
    public byte[] getData() { return data; }
}
