package com.ai.qaAi.service;

import com.ai.qaAi.dto.AIRequest;
import com.ai.qaAi.dto.AIResponse;
import com.ai.qaAi.dto.AIServiceResponse;
import com.ai.qaAi.util.AIRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static com.ai.qaAi.util.ApplicationConstants.API_KEY;
import static com.ai.qaAi.util.ApplicationConstants.GEMINI_API_URL;

@Service
public class AiService {

    // Retrieve API Key from DB
    private static final String apiKey = AIRepository.getInstance().retrieveAIInformation(API_KEY);

    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Establish communication with Gemini API
     * @param input User prompt
     * @throws Exception
     */
    public static AIServiceResponse openConnection(String input) throws Exception {
        String url = GEMINI_API_URL.concat(apiKey);
        String finalRequest = objectMapper.writeValueAsString(updateRequest(input));

        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        HttpResponse<String> response = client.send(
                createHttpRequest(url, finalRequest),
                HttpResponse.BodyHandlers.ofString()
        );

        return extractResponse(response.body());
    }

    private static HttpRequest createHttpRequest(String url, String finalRequest) {
        return HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/json")
                .header("key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(finalRequest))
                .build();
    }

    /**
     * Creating request with all the required fields
     * @param input User prompt
     * @return AI Request object
     */
    private static AIRequest updateRequest(String input) {
        AIRequest aiRequest = new AIRequest();

        AIRequest.Part part = new AIRequest.Part();
        part.setText(input);

        AIRequest.Content content = new AIRequest.Content();
        List<AIRequest.Part> parts = new ArrayList<>();
        parts.add(part);
        content.setParts(parts);

        List<AIRequest.Content> contents = new ArrayList<>();
        contents.add(content);
        aiRequest.setContents(contents);

        return aiRequest;
    }

    /**
     * Converting raw json into java class -> then extracting certain data from fields
     * @param rawJSONResponse
     */
    private static AIServiceResponse extractResponse(String rawJSONResponse) {
        String answer = "";
        List<String> sources = new ArrayList<>();

        try {
            AIResponse aiResponse = objectMapper.readValue(rawJSONResponse, AIResponse.class);

            if (aiResponse.candidates != null && !aiResponse.candidates.isEmpty()) {
                AIResponse.Candidate candidate = aiResponse.candidates.get(0);

                // Extract main answer
                if (candidate.content != null &&
                        candidate.content.parts != null &&
                        !candidate.content.parts.isEmpty()) {
                    answer = candidate.content.parts.get(0).text;
                }

                // Extract sources if available
                if (candidate.citationMetadata != null &&
                        candidate.citationMetadata.citationSources != null) {
                    for (AIResponse.CitationSource source : candidate.citationMetadata.citationSources) {
                        if (source != null && source.uri != null) {
                            sources.add(source.uri);
                        }
                    }
                }
            }

        } catch (Exception e) {
            answer = "Error extracting response: " + e.getMessage();
        }

        return new AIServiceResponse(answer, sources);
    }


}
