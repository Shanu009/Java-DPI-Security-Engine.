import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;

public class DPIEngine {
    // This map stores the "Bad Words" we find in signatures.conf
    private final Map<String, String> signatures = new HashMap<>();

    public void startAnalysis() {
        System.out.println("📂 Loading threat database...");
        loadSignatures();

        // Simulated network traffic "Payloads"
        String[] capturedPackets = {
            "IP: 192.168.1.45 | DATA: GET /home/index.html HTTP/1.1",
            "IP: 10.0.0.12 | DATA: admin' OR '1'='1 --", 
            "IP: 192.168.1.45 | DATA: <script>alert('XSS_HACK')</script>",
            "IP: 172.16.0.5 | DATA: PAYROLL_CONFIDENTIAL_OCTOBER.pdf",
            "IP: 10.0.0.12 | DATA: cat /etc/passwd",
            "IP: 192.168.1.99 | DATA: eval(base64_decode('...'))"
        };

        Map<String, Integer> threatTracker = new HashMap<>();

        try (PrintWriter writer = new PrintWriter(new FileWriter("security_report.txt", true))) {
            writer.println("\n--- 🛡️ DPI SECURITY AUDIT: " + LocalDateTime.now() + " ---");

            for (String packet : capturedPackets) {
                // Extract IP address for the report
                String ip = packet.contains(" | ") ? packet.split(" \\| ")[0] : "Unknown IP";
                boolean malicious = false;

                // DEEP PACKET INSPECTION LOGIC
                for (String pattern : signatures.keySet()) {
                    if (packet.contains(pattern)) {
                        String alertMessage = signatures.get(pattern);
                        System.out.println("🚨 ALERT [" + ip + "]: " + alertMessage);
                        writer.println("[" + ip + "] MATCH: " + pattern + " -> " + alertMessage);
                        
                        threatTracker.put(ip, threatTracker.getOrDefault(ip, 0) + 1);
                        malicious = true;
                        break; 
                    }
                }

                if (!malicious) {
                    System.out.println("✅ CLEAN [" + ip + "]");
                }
            }

            // Generate Statistics Summary
            System.out.println("\n📊 SUMMARY REPORT:");
            writer.println("\n--- SUMMARY ---");
            if (threatTracker.isEmpty()) {
                System.out.println("No threats detected in this session.");
            } else {
                threatTracker.forEach((ip, count) -> {
                    String stat = "IP " + ip + " flagged " + count + " suspicious events.";
                    System.out.println(stat);
                    writer.println(stat);
                });
            }
            System.out.println("\n📄 Full audit log saved to: security_report.txt");

        } catch (IOException e) {
            System.out.println("❌ Critical Error: Could not write to report file.");
        }
    }

    /**
     * Reads threat patterns from signatures.conf in the project root
     */
    private void loadSignatures() {
        try {
            List<String> lines = Files.readAllLines(Paths.get("signatures.conf"));
            for (String line : lines) {
                // Skip comments or empty lines
                if (line.startsWith("#") || line.trim().isEmpty()) continue;
                
                String[] parts = line.split(":");
                if (parts.length == 3) {
                    // Store as Pattern -> Description [Severity]
                    signatures.put(parts[0], parts[1] + " [SEVERITY: " + parts[2] + "]");
                }
            }
            System.out.println("✅ Successfully loaded " + signatures.size() + " signatures.");
        } catch (IOException e) {
            System.out.println("⚠️ Warning: signatures.conf not found. Using internal failsafe.");
            signatures.put("' OR '1'='1", "SQL Injection [CRITICAL]");
        }
    }
}