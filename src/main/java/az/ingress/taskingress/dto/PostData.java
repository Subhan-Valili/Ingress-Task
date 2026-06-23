package az.ingress.taskingress.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class PostData {
    private String id;

    @JsonProperty("message")
    private String message;

    @JsonProperty("created_time")
    private String createdTime;

    private LikeInfo likes;
    private CommentInfo comments;

    @Data
    public static class LikeInfo {
        private SummaryInfo summary;
    }

    @Data
    public static class CommentInfo {
        private SummaryInfo summary;
    }

    @Data
    public static class SummaryInfo {
        @JsonProperty("total_count")
        private int totalCount;
    }
}