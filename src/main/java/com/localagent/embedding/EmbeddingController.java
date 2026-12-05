package com.localagent.embedding;

import com.localagent.constants.ApiPath;
import com.localagent.dto.EmbeddingRequest;
import com.localagent.dto.EmbeddingResult;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("${base.api}")
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class EmbeddingController {
    EmbeddingService embeddingService;

    @PostMapping(value = ApiPath.EMBEDDING)
    public EmbeddingResult embed(
            @RequestBody EmbeddingRequest request) {

        List<Double> vector =
                embeddingService.embed(request.getText());
        String model = "bge-m3";
        return new EmbeddingResult(
                vector,
                vector.size(),
                model
        );
    }


}
