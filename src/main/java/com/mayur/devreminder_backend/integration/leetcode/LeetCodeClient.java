package com.mayur.devreminder_backend.integration.leetcode;



import com.mayur.devreminder_backend.integration.leetcode.dto.LeetCodeContestDto;
import com.mayur.devreminder_backend.integration.leetcode.dto.LeetCodeGraphQlRequest;
import com.mayur.devreminder_backend.integration.leetcode.dto.LeetCodeGraphQlResponse;
import com.mayur.devreminder_backend.integration.leetcode.exception.LeetCodeApiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class LeetCodeClient {

    private static final String TOP_TWO_CONTESTS_QUERY = """
            query topTwoContests {
                topTwoContests {
                    title
                    titleSlug
                    startTime
                    duration
                }
            }
            """;

    private final RestClient restClient;
    private final String graphqlPath;

    public LeetCodeClient(
            RestClient.Builder restClientBuilder,
            @Value("${app.leetcode.base-url}") String baseUrl,
            @Value("${app.leetcode.graphql-path}") String graphqlPath
    ) {

        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .build();

        this.graphqlPath = graphqlPath;
    }

    public List<LeetCodeContestDto> fetchTopTwoContests() {

        // 1. Construct GraphQL request
        LeetCodeGraphQlRequest request =
                new LeetCodeGraphQlRequest(
                        TOP_TWO_CONTESTS_QUERY,
                        "topTwoContests"
                );

        try {

            // 2. Send HTTP POST request
            LeetCodeGraphQlResponse response = restClient
                    .post()
                    .uri(graphqlPath)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(LeetCodeGraphQlResponse.class);

            // 3. Validate response
            if (response == null) {
                throw new LeetCodeApiException(
                        "LeetCode returned an empty response"
                );
            }

            // 4. Handle GraphQL errors
            if (response.errors() != null
                    && !response.errors().isEmpty()) {

                String errorMessages = response.errors()
                        .stream()
                        .map(LeetCodeGraphQlResponse.GraphQlError::message)
                        .collect(Collectors.joining("; "));

                throw new LeetCodeApiException(
                        "LeetCode GraphQL error: " + errorMessages
                );
            }

            // 5. Extract contest data
            if (response.data() == null
                    || response.data().topTwoContests() == null) {

                throw new LeetCodeApiException(
                        "Contest data is missing from LeetCode response"
                );
            }

            // 6. Return contest list
            return List.copyOf(response.data().topTwoContests());

        } catch (RestClientException ex) {

            throw new LeetCodeApiException(
                    "Failed to communicate with LeetCode",
                    ex
            );
        }
    }
}
