package com.mathmate.app.rag;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mathmate.app.contract.rag.LearnFilterPayload;
import com.mathmate.app.contract.rag.RetrievalRequest;
import com.mathmate.app.domain.EmbeddingDimensions;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("integration")
@Testcontainers
@Tag("docker")
class RagRetrievalIntegrationTest {

	@Container
	@ServiceConnection
	static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
			DockerImageName.parse("pgvector/pgvector:pg16"))
			.withDatabaseName("mathmate")
			.withUsername("rag")
			.withPassword("ragpass");

	@Autowired
	MockMvc mockMvc;

	@Autowired
	ObjectMapper objectMapper;

	@Autowired
	JdbcTemplate jdbcTemplate;

	@MockBean
	EmbeddingModel embeddingModel;

	private static float[] unitVector(int axis) {
		float[] v = new float[EmbeddingDimensions.DIMENSION];
		v[axis] = 1f;
		return v;
	}

	@BeforeEach
	void setUp() {
		jdbcTemplate.update("DELETE FROM tb_math_problem_template");
		when(embeddingModel.embed(anyString())).thenReturn(unitVector(0));
	}

	@Test
	void retrieval_withoutToken_returns401() throws Exception {
		mockMvc.perform(post("/api/rag/retrieval")
						.contentType(APPLICATION_JSON)
						.content("{}"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void retrieval_ordersByCosine_closestFirst() throws Exception {
		String lit0 = PgVectorFormats.toLiteral(unitVector(0));
		String lit1 = PgVectorFormats.toLiteral(unitVector(1));
		jdbcTemplate.update(
				"""
				INSERT INTO tb_math_problem_template
				(source_data_name, school, grade, semester, subject, revision_year,
				 level_of_difficulty, types_of_problems, stem, embedding)
				VALUES (?, '초등학교', '5', '1', '수학', '2022', '중', '객관식', ?, CAST(? AS vector)),
				       (?, '초등학교', '5', '1', '수학', '2022', '중', '객관식', ?, CAST(? AS vector))
				""",
				"it-src-b", "stem-far", lit1,
				"it-src-a", "stem-near", lit0
		);

		String token = obtainAccessToken();
		RetrievalRequest req = new RetrievalRequest(
				"분수",
				new LearnFilterPayload("초등학교", "5", "1", "수학", "2022", null, null, null, null),
				5
		);

		mockMvc.perform(post("/api/rag/retrieval")
						.header("Authorization", "Bearer " + token)
						.contentType(APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(req)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results.length()").value(2))
				.andExpect(jsonPath("$.results[0].stem").value("stem-near"))
				.andExpect(jsonPath("$.results[1].stem").value("stem-far"))
				.andExpect(jsonPath("$.results[0].cosineDistance").exists());
	}

	@Test
	void retrieval_filterMismatch_returnsEmptyResults() throws Exception {
		String lit0 = PgVectorFormats.toLiteral(unitVector(0));
		jdbcTemplate.update(
				"""
				INSERT INTO tb_math_problem_template
				(source_data_name, school, grade, semester, subject, revision_year,
				 level_of_difficulty, types_of_problems, stem, embedding)
				VALUES (?, '초등학교', '5', '1', '수학', '2022', '중', '객관식', 'x', CAST(? AS vector))
				""",
				"it-src-only", lit0
		);

		String token = obtainAccessToken();
		RetrievalRequest req = new RetrievalRequest(
				"분수",
				new LearnFilterPayload("초등학교", "6", "1", "수학", "2022", null, null, null, null),
				5
		);

		mockMvc.perform(post("/api/rag/retrieval")
						.header("Authorization", "Bearer " + token)
						.contentType(APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(req)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results").isEmpty());
	}

	private String obtainAccessToken() throws Exception {
		MvcResult login = mockMvc.perform(post("/api/auth/login")
						.contentType(APPLICATION_JSON)
						.content("{\"username\":\"demo\",\"password\":\"demo\"}"))
				.andExpect(status().isOk())
				.andReturn();
		JsonNode root = objectMapper.readTree(login.getResponse().getContentAsString());
		return root.get("accessToken").asText();
	}
}
