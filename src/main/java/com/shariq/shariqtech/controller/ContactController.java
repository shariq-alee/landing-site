package com.shariq.shariqtech.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shariq.shariqtech.model.ContactSubmission;
import com.shariq.shariqtech.service.ContactService;
import com.shariq.shariqtech.service.ContactService.Upload;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.TransactionException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Handles the landing page's contact form. Submissions are stored in Postgres
 * and also written to the log as one JSON line tagged CONTACT_SUBMISSION.
 * Serialising through Jackson escapes newlines and quotes, which keeps a
 * multi-line message on a single log line and stops crafted input from forging
 * log entries.
 *
 * <p>The form posts multipart/form-data so it can carry an optional attachment.
 * The file goes to the database only; the log records its name and size.
 */
@RestController
@RequestMapping("/api")
public class ContactController {

    private static final Logger log = LoggerFactory.getLogger(ContactController.class);

    static final long MAX_ATTACHMENT_BYTES = 10L * 1024 * 1024;

    private static final Map<String, String> CONTENT_TYPES = Map.ofEntries(
            Map.entry("pdf", "application/pdf"),
            Map.entry("doc", "application/msword"),
            Map.entry("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
            Map.entry("ppt", "application/vnd.ms-powerpoint"),
            Map.entry("pptx", "application/vnd.openxmlformats-officedocument.presentationml.presentation"),
            Map.entry("xls", "application/vnd.ms-excel"),
            Map.entry("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"),
            Map.entry("txt", "text/plain"),
            Map.entry("png", "image/png"),
            Map.entry("jpg", "image/jpeg"),
            Map.entry("jpeg", "image/jpeg"));

    private static final Set<String> ALLOWED_EXTENSIONS = CONTENT_TYPES.keySet();

    private final ObjectMapper objectMapper;
    private final ContactService contactService;

    public ContactController(ObjectMapper objectMapper, ContactService contactService) {
        this.objectMapper = objectMapper;
        this.contactService = contactService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "ok",
                "time", Instant.now().toString()
        ));
    }

    @PostMapping(value = "/contact", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> submitContact(
            @Valid @ModelAttribute ContactRequest request,
            @RequestParam(value = "attachment", required = false) MultipartFile attachment) {

        Upload upload;
        try {
            upload = toUpload(attachment);
        } catch (InvalidAttachmentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    "status", "invalid",
                    "errors", Map.of("attachment", e.getMessage())));
        }

        Instant receivedAt = Instant.now();

        // Logged before the insert, so the details survive a database outage.
        log.info("CONTACT_SUBMISSION {}", objectMapper.valueToTree(new LoggedSubmission(
                receivedAt.toString(), request.firstName(), request.lastName(), request.email(),
                request.company(), request.jobTitle(), request.country(), request.message(),
                upload == null ? null : upload.fileName(),
                upload == null ? null : (long) upload.data().length)));

        try {
            contactService.save(new ContactSubmission(
                    request.firstName(), request.lastName(), request.email(), request.company(),
                    request.jobTitle(), request.country(), request.message(), receivedAt), upload);
        } catch (DataAccessException | TransactionException e) {
            // TransactionException covers an unreachable database, which surfaces as
            // CannotCreateTransactionException rather than a DataAccessException.
            // The log line above is the fallback record, so the sender is still told
            // the message went through rather than being asked to resend it.
            log.error("Could not persist contact submission from {}", request.email(), e);
        }

        return ResponseEntity.ok(Map.of(
                "status", "received",
                "message", "Thanks, " + request.firstName() + "! I'll read this and get back to you within a couple of days."
        ));
    }

    private static Upload toUpload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        if (file.getSize() > MAX_ATTACHMENT_BYTES) {
            throw new InvalidAttachmentException("That file is over 10 MB. Please attach a smaller one.");
        }
        String fileName = cleanFileName(file.getOriginalFilename());
        int dot = fileName.lastIndexOf('.');
        String extension = dot < 0 ? "" : fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new InvalidAttachmentException(
                    "That file type isn't supported. Please attach a PDF, Office document, text file or image.");
        }
        try {
            // The content type comes from the extension we allowed, not from the
            // browser, so a stored file is never labelled as something else.
            return new Upload(fileName, CONTENT_TYPES.get(extension), file.getBytes());
        } catch (IOException e) {
            throw new InvalidAttachmentException("The file couldn't be read. Please try attaching it again.");
        }
    }

    /** Keeps only the base name, drops control characters, and caps the length at 255. */
    static String cleanFileName(String original) {
        String name = original == null ? "" : original;
        name = name.substring(Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\')) + 1);
        name = name.replaceAll("[\\p{Cntrl}]", "").strip();
        if (name.isEmpty()) {
            name = "attachment";
        }
        if (name.length() > 255) {
            int dot = name.lastIndexOf('.');
            String ext = dot > 0 && name.length() - dot <= 10 ? name.substring(dot) : "";
            name = name.substring(0, 255 - ext.length()) + ext;
        }
        return name;
    }

    static class InvalidAttachmentException extends RuntimeException {
        InvalidAttachmentException(String message) { super(message); }
    }

    public record ContactRequest(
            @NotBlank(message = "Please add your first name.") @Size(max = 60) String firstName,
            @NotBlank(message = "Please add your last name.") @Size(max = 60) String lastName,
            @NotBlank(message = "Please add your work email.")
            @Email(message = "That email address doesn't look right.") @Size(max = 150) String email,
            @NotBlank(message = "Please add your company name.") @Size(max = 120) String company,
            @NotBlank(message = "Please add your job title.") @Size(max = 100) String jobTitle,
            @NotBlank(message = "Please choose your country.") @Size(max = 100) String country,
            @NotBlank(message = "Please add a short message.") @Size(max = 2000) String message,
            @NotNull(message = "Please agree to the privacy policy.")
            @AssertTrue(message = "Please agree to the privacy policy.") Boolean privacyAccepted
    ) {}

    public record LoggedSubmission(String receivedAt, String firstName, String lastName, String email,
                                   String company, String jobTitle, String country, String message,
                                   String attachmentName, Long attachmentBytes) {}
}
