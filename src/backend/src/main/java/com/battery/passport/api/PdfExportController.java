package com.battery.passport.api;

import com.battery.passport.service.PdfExportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/export")
public class PdfExportController {

    private final PdfExportService pdfExportService;

    public PdfExportController(PdfExportService pdfExportService) {
        this.pdfExportService = pdfExportService;
    }

    @GetMapping("/battery/{batteryId}/text")
    public ResponseEntity<byte[]> exportText(@PathVariable Long batteryId) {
        byte[] data = pdfExportService.generateTextArchive(batteryId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=battery-" + batteryId + "-archive.txt")
                .contentType(MediaType.TEXT_PLAIN)
                .body(data);
    }

    @GetMapping("/batch/{batchId}/csv")
    public ResponseEntity<byte[]> exportCsv(@PathVariable Long batchId) {
        byte[] data = pdfExportService.generateCsvExport(batchId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=batch-" + batchId + ".csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(data);
    }

    @GetMapping("/all/csv")
    public ResponseEntity<byte[]> exportAllCsv() {
        byte[] data = pdfExportService.generateCsvExport(null);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=all-batteries.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(data);
    }
}
