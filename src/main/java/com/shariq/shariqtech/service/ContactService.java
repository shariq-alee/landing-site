package com.shariq.shariqtech.service;

import com.shariq.shariqtech.model.ContactAttachment;
import com.shariq.shariqtech.model.ContactSubmission;
import com.shariq.shariqtech.repository.ContactAttachmentRepository;
import com.shariq.shariqtech.repository.ContactSubmissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Stores a submission and its optional attachment together, so a failed file
 * insert never leaves a submission behind without the file it mentions.
 */
@Service
public class ContactService {

    private final ContactSubmissionRepository submissions;
    private final ContactAttachmentRepository attachments;

    public ContactService(ContactSubmissionRepository submissions, ContactAttachmentRepository attachments) {
        this.submissions = submissions;
        this.attachments = attachments;
    }

    public record Upload(String fileName, String contentType, byte[] data) {}

    @Transactional
    public ContactSubmission save(ContactSubmission submission, Upload upload) {
        ContactSubmission saved = submissions.save(submission);
        if (upload != null) {
            attachments.save(new ContactAttachment(
                    saved.getId(), upload.fileName(), upload.contentType(), upload.data()));
        }
        return saved;
    }
}
