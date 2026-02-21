public class Main {
    public static void main(String[] args) {
        System.out.println("🚀 Initializing DPI Multi-threaded Service...");
        
        // Simulating a background thread for monitoring
        Thread dpiThread = new Thread(() -> {
            DPIEngine engine = new DPIEngine();
            engine.startAnalysis();
        });

        dpiThread.start();
        
        try {
            dpiThread.join(); // Wait for it to finish
        } catch (InterruptedException e) {
            System.out.println("Service Interrupted.");
        }
    }
}