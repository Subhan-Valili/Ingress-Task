package az.ingress.taskingress.runner;

import az.ingress.taskingress.dto.MetaPostResponse;
import az.ingress.taskingress.service.MetaGraphService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AnalysisRunner implements CommandLineRunner {
    private final MetaGraphService metaGraphService;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("▶️ Meta Post Performans Analizi başladılır...");

        try {
            MetaPostResponse response = metaGraphService.fetchLatestPosts();

            metaGraphService.analyzeEngagement(response);

        } catch (Exception e) {
            System.err.println("❌ Analiz zamanı xəta baş verdi: " + e.getMessage());
            System.out.println("⚠️ İpucu: .env faylında düzgün və aktiv bir Meta Access Token və Page ID olduğundan əmin olun.");
        }
    }
}