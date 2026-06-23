package az.ingress.taskingress.service;

import az.ingress.taskingress.dto.MetaPostResponse;
import az.ingress.taskingress.dto.PostData;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MetaGraphService {

    private final RestTemplate restTemplate;

    @Value("${meta.api.accessToken}")
    private String accessToken;

    @Value("${meta.api.pageId}")
    private String pageId;

    public MetaPostResponse fetchLatestPosts() {
        try {
            String url = String.format(
                    "https://graph.facebook.com/v25.0/%s/feed?fields=id,message,created_time,likes.summary(true).limit(0),comments.summary(true).limit(0)&access_token=%s",
                    pageId, accessToken
            );

            MetaPostResponse response = restTemplate.getForObject(url, MetaPostResponse.class);

            if (response == null) {
                throw new RuntimeException("Meta API-dən boş cavab qayıtdı.");
            }

            return response;
        } catch (Exception e) {
            throw new RuntimeException("Real Meta datası API vasitəsilə alınarkən xəta baş verdi: " + e.getMessage());
        }
    }

    public void analyzeEngagement(MetaPostResponse response) {
        if (response == null || response.getData() == null || response.getData().isEmpty()) {
            System.out.println("Analiz etmək üçün heç bir post tapılmadı.");
            return;
        }

        List<PostData> posts = response.getData();

        System.out.println("=== REAL APİ ANALİZ HESABATI ===");
        System.out.println("Ümumi təhlil olunan post sayı: " + posts.size());
        System.out.println("----------------------------------------");

        List<PostData> top3Posts = posts.stream()
                .sorted((p1, p2) -> Integer.compare(getEngagement(p2), getEngagement(p1)))
                .limit(3)
                .collect(Collectors.toList());

        System.out.println("🚀 Ən yüksək engagement əldə edən TOP 3 POST:");
        for (int i = 0; i < top3Posts.size(); i++) {
            PostData post = top3Posts.get(i);
            System.out.printf("%d. Post ID: %s | Engagement: %d (Likes: %d, Comments: %d) | Mətn: %s%n",
                    (i + 1),
                    post.getId(),
                    getEngagement(post),
                    getLikeCount(post),
                    getCommentCount(post),
                    post.getMessage() != null ? post.getMessage() : "[Mətn yoxdur]");
        }
        System.out.println("----------------------------------------");

        Map<String, Integer> dayLikesMap = new HashMap<>();

        for (PostData post : posts) {
            if (post.getCreatedTime() != null) {
                ZonedDateTime dateTime = ZonedDateTime.parse(post.getCreatedTime(), DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssZ"));
                String dayOfWeek = dateTime.getDayOfWeek().toString();

                int currentLikes = getLikeCount(post);
                dayLikesMap.put(dayOfWeek, dayLikesMap.getOrDefault(dayOfWeek, 0) + currentLikes);
            }
        }

        System.out.println("📅 Günlər üzrə toplanan ümumi LİKE sayları:");
        dayLikesMap.forEach((day, totalLikes) -> System.out.printf("- %s: %d like%n", day, totalLikes));
        System.out.println("----------------------------------------");

        String enAktivGun = dayLikesMap.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Təyin edilə bilmədi");

        System.out.println("📝 ENGAGEMENT ÜZRƏ QISA NƏTİCƏ:");
        System.out.printf("Aparılan analizə əsasən, izləyicilər ən çox '%s' günlərində paylaşılan postlara reaksiya (Like) veribhər. %n", enAktivGun);
        System.out.println("=======================================");
    }

    private int getLikeCount(PostData post) {
        if (post.getLikes() != null && post.getLikes().getSummary() != null) {
            return post.getLikes().getSummary().getTotalCount();
        }
        return 0;
    }

    private int getCommentCount(PostData post) {
        if (post.getComments() != null && post.getComments().getSummary() != null) {
            return post.getComments().getSummary().getTotalCount();
        }
        return 0;
    }

    private int getEngagement(PostData post) {
        return getLikeCount(post) + getCommentCount(post);
    }
}