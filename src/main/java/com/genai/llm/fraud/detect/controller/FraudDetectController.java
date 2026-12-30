/*

package com.genai.llm.fraud.detect.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.genai.llm.fraud.detect.service.RetrievalService;
import com.genai.llm.fraud.detect.service.VectorDataStoreService;

@RestController
@RequestMapping(value = "/gen-ai/v1/llm")
public class FraudDetectController {

    @Autowired
    private RetrievalService retrievalSvc;

    @Autowired
    private VectorDataStoreService vectorDataSvc;

    @Value("${vector.db.name:elasticsearch}")
    private String vectorDbName;

    @Value("${training.data.genuine.pdf.1:}")
    private String genuinePdf1;

    @Value("${training.data.genuine.pdf.2:}")
    private String genuinePdf2;

    *//*
     * endpoint to load newer contexts provided by the user
     * example:
     *  POST /gen-ai/v1/llm/context?file=training-docs/creditcard-txn-fraud-train-set-2.txt
     *//*
    @PostMapping("/context")
    public ResponseEntity<String> loadContext(@RequestParam("file") String fileNameWithFullPath) {
        if (fileNameWithFullPath == null || fileNameWithFullPath.trim().isEmpty()) {
            return new ResponseEntity<>("File is empty. Nothing to load", HttpStatus.BAD_REQUEST);
        }

        vectorDataSvc.load(fileNameWithFullPath.trim(), vectorDbName);
        return new ResponseEntity<>("Vector DB new context loaded", HttpStatus.OK);
    }

    *//*
     * endpoint to load customer genuine transaction pattern contexts from PDFs
     * configured in application.properties
     *//*
    @PostMapping("/contextWithGenuineTxns")
    public ResponseEntity<String> loadContextWithGenuineTxns() {

        if (genuinePdf1 == null || genuinePdf1.isBlank() || genuinePdf2 == null || genuinePdf2.isBlank()) {
            return new ResponseEntity<>(
                    "Missing properties: training.data.genuine.pdf.1 and/or training.data.genuine.pdf.2",
                    HttpStatus.BAD_REQUEST
            );
        }

        vectorDataSvc.loadWithGenuineTxns(genuinePdf1.trim(), vectorDbName);
        vectorDataSvc.loadWithGenuineTxns(genuinePdf2.trim(), vectorDbName);

        return new ResponseEntity<>("Vector DB genuine transaction contexts loaded", HttpStatus.OK);
    }

    *//*
     * endpoint to get a response from the local LLM inference engine
     *//*
    @GetMapping("/retrieve")
    public ResponseEntity<String> retrieve(
            @RequestParam("text") String text,
            @RequestParam(defaultValue = "-1") int maxLimit,
            @RequestParam(defaultValue = "-1") double minScore) {

        String response = retrievalSvc.orchestrate(text, maxLimit, minScore);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}*/

package com.genai.llm.fraud.detect.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.genai.llm.fraud.detect.service.RetrievalService;
import com.genai.llm.fraud.detect.service.VectorDataStoreService;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


import java.nio.file.Files;
import java.nio.file.Path;

@RestController
@RequestMapping(value = "/gen-ai/v1/llm")
public class FraudDetectController {

    @Autowired
    private RetrievalService retrievalSvc;

    @Autowired
    private VectorDataStoreService vectorDataSvc;

    @Value("${vector.db.name:elasticsearch}")
    private String vectorDbName;

    @Value("${training.data.genuine.pdf.1:}")
    private String genuinePdf1;

    @Value("${training.data.genuine.pdf.2:}")
    private String genuinePdf2;

    /*
     * ===============================================
     * Upload user training file (Multipart support)
     * ===============================================
     */
    @PostMapping(value = "/context", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> loadContext(
            @RequestParam("file") MultipartFile file) {

        try {

            if (file == null || file.isEmpty()) {
                return new ResponseEntity<>(
                        "File is empty. Nothing to load",
                        HttpStatus.BAD_REQUEST);
            }

            // Save file temporarily
            Path tempFile = Files.createTempFile("upload-", file.getOriginalFilename());
            file.transferTo(tempFile.toFile());

            // Load into Vector DB
            vectorDataSvc.load(tempFile.toString(), vectorDbName);

            // Delete temp file after processing
            Files.deleteIfExists(tempFile);

            return new ResponseEntity<>(
                    "Vector DB new context loaded successfully",
                    HttpStatus.OK);

        } catch (Exception e) {
            return new ResponseEntity<>(
                    "Error processing file: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /*
     * ===============================================
     * Load genuine transaction PDFs from properties
     * ===============================================
     */
    @PostMapping("/contextWithGenuineTxns")
    public ResponseEntity<String> loadContextWithGenuineTxns() {

        if (genuinePdf1 == null || genuinePdf1.isBlank()
                || genuinePdf2 == null || genuinePdf2.isBlank()) {

            return new ResponseEntity<>(
                    "Missing properties: training.data.genuine.pdf.1 and/or training.data.genuine.pdf.2",
                    HttpStatus.BAD_REQUEST);
        }

        vectorDataSvc.loadWithGenuineTxns(genuinePdf1.trim(), vectorDbName);
        vectorDataSvc.loadWithGenuineTxns(genuinePdf2.trim(), vectorDbName);

        return new ResponseEntity<>(
                "Vector DB genuine transaction contexts loaded",
                HttpStatus.OK);
    }

    /*
     * ===============================================
     * RAG Retrieval Endpoint
     * ===============================================
     */
    @GetMapping("/retrieve")
    public ResponseEntity<String> retrieve(
            @RequestParam("text") String text,
            @RequestParam(defaultValue = "-1") int maxLimit,
            @RequestParam(defaultValue = "-1") double minScore) {

        if (text == null || text.trim().isEmpty()) {
            return new ResponseEntity<>(
                    "Text cannot be empty",
                    HttpStatus.BAD_REQUEST);
        }

        String response = retrievalSvc.orchestrate(text, maxLimit, minScore);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}

