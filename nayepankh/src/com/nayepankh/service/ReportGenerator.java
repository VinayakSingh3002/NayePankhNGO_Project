package com.nayepankh.service;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;


public class ReportGenerator {

    private final BeneficiaryService beneficiaryService;
    private final DonorService donorService;
    private final VolunteerService volunteerService;
    private final EventService eventService;

    public ReportGenerator(BeneficiaryService b, DonorService d, VolunteerService v, EventService e) {
        this.beneficiaryService = b;
        this.donorService = d;
        this.volunteerService = v;
        this.eventService = e;
    }

    /** Builds the full report as a String, for display in the GUI or console. */
    public String buildSummaryReport() {
        StringBuilder sb = new StringBuilder();
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));

        sb.append("============================================================\n");
        sb.append("        NAYEPANKH FOUNDATION - IMPACT SUMMARY REPORT\n");
        sb.append("        Generated on: ").append(now).append("\n");
        sb.append("============================================================\n\n");

        sb.append("-- OVERVIEW --------------------------------------------------\n");
        sb.append(String.format("%-32s : %d%n", "Total Beneficiaries", beneficiaryService.findAll().size()));
        sb.append(String.format("%-32s : %d%n", "Active Beneficiaries", beneficiaryService.countActive()));
        sb.append(String.format("%-32s : %d%n", "Total Donors", donorService.findAll().size()));
        sb.append(String.format("%-32s : Rs. %.2f%n", "Total Funds Raised", donorService.totalRaised()));
        sb.append(String.format("%-32s : %d%n", "Active Volunteers", volunteerService.countActive()));
        sb.append(String.format("%-32s : %d%n", "Total Volunteer Hours", volunteerService.totalHours()));
        sb.append(String.format("%-32s : %d%n", "Total Events", eventService.findAll().size()));
        sb.append(String.format("%-32s : %d%n", "Completed Events", eventService.countCompleted()));
        sb.append(String.format("%-32s : %d%n", "Beneficiaries Served at Events", eventService.totalBeneficiariesServed()));

        sb.append("\n-- BENEFICIARIES BY AID CATEGORY ------------------------------\n");
        for (Map.Entry<String, Long> e : beneficiaryService.countByCategory().entrySet()) {
            sb.append(String.format("%-25s : %d%n", e.getKey(), e.getValue()));
        }

        sb.append("\n-- BENEFICIARIES BY CITY --------------------------------------\n");
        for (Map.Entry<String, Long> e : beneficiaryService.countByCity().entrySet()) {
            sb.append(String.format("%-25s : %d%n", e.getKey(), e.getValue()));
        }

        sb.append("\n-- DONATIONS BY TYPE -------------------------------------------\n");
        Map<String, Long> donCount = donorService.countByType();
        Map<String, Double> donTotal = donorService.totalByType();
        for (String type : donCount.keySet()) {
            sb.append(String.format("%-15s : %d donor(s), Rs. %.2f total%n",
                    type, donCount.get(type), donTotal.getOrDefault(type, 0.0)));
        }

        sb.append("\n-- VOLUNTEERS BY ROLE -------------------------------------------\n");
        for (Map.Entry<String, Long> e : volunteerService.countByRole().entrySet()) {
            sb.append(String.format("%-25s : %d%n", e.getKey(), e.getValue()));
        }

        sb.append("\n============================================================\n");
        sb.append(" NayePankh Foundation | UP Govt. Reg. NGO | 80G & 12A Certified\n");
        sb.append("============================================================\n");

        return sb.toString();
    }

    /** Writes the report to reports/report_<timestamp>.txt and returns the file path. */
    public String exportToFile() throws IOException {
        Path dir = Paths.get("reports");
        Files.createDirectories(dir);
        String fileName = "report_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt";
        Path file = dir.resolve(fileName);
        Files.write(file, buildSummaryReport().getBytes());
        return file.toAbsolutePath().toString();
    }
}
