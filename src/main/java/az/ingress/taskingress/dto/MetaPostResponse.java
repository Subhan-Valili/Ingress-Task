package az.ingress.taskingress.dto;

import lombok.Data;
import java.util.List;

@Data
public class MetaPostResponse {
    private List<PostData> data;
}