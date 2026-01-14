package com.internship.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/api/attestation")
@Tag(name = "Attestation", description = "Internship attestation template endpoints")
public class AttestationController {

    @GetMapping("/template")
    @Operation(summary = "Get the internship attestation template (HTML format)")
    public ResponseEntity<Resource> getAttestationTemplate() throws IOException {
        Resource resource = new ClassPathResource("static/attestation-stage-template.html");

        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"attestation-stage-template.html\"")
                .body(resource);
    }

    @GetMapping("/download")
    @Operation(summary = "Download the internship attestation template")
    public ResponseEntity<Resource> downloadAttestationTemplate() throws IOException {
        Resource resource = new ClassPathResource("static/attestation-stage-template.html");

        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"attestation-stage-template.html\"")
                .body(resource);
    }
}
