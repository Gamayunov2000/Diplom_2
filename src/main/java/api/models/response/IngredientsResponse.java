package api.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class IngredientsResponse {
    private boolean success;
    private List<Ingredient> data;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Ingredient {
        private String _id;
        private String name;
        private String type;
        private int proteins;
        private int fat;
        private int carbohydrates;
        private int calories;
        private int price;
        private String image;
        @JsonProperty("image_mobile")
        private String imageMobile;

        @JsonProperty("image_large")
        private String imageLarge;

        @JsonProperty("__v")
        private int v;
    }
}

