package com.mathmate.app.api.rag;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mathmate.app.contract.rag.LearnFilterPayload;
import com.mathmate.app.contract.rag.ProblemTemplateCard;
import com.mathmate.app.contract.rag.RetrievalRequest;
import com.mathmate.app.rag.RagRetrievalService;

@WebMvcTest(controllers = RagRetrievalController.class)
@AutoConfigureMockMvc(addFilters = false)
class RagRetrievalControllerWebMvcTest {

	@Autowired
	MockMvc mockMvc;

	@Autowired
	ObjectMapper objectMapper;

	@MockBean
	RagRetrievalService ragRetrievalService;

	@Test
	void postRetrieval_returnsResults() throws Exception {
		var card = new ProblemTemplateCard(
				1L,
				"초등학교",
				"5",
				"1",
				"수학",
				"2022",
				null,
				null,
				"중",
				"객관식",
				"stem-1",
				0.25
		);
		when(ragRetrievalService.retrieve(any())).thenReturn(List.of(card));

		var req = new RetrievalRequest(
				"분수 더하기",
				new LearnFilterPayload("초등학교", "5", "1", "수학", "2022", null, null, null, null),
				5
		);

		mockMvc.perform(post("/api/rag/retrieval")
						.contentType(APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(req)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results.length()").value(1))
				.andExpect(jsonPath("$.results[0].stem").value("stem-1"))
				.andExpect(jsonPath("$.results[0].cosineDistance").value(0.25));
	}
}
