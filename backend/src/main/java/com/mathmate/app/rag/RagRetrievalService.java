package com.mathmate.app.rag;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mathmate.app.contract.rag.ProblemTemplateCard;
import com.mathmate.app.contract.rag.RetrievalRequest;
import com.mathmate.app.domain.EmbeddingDimensions;

@Service
@Profile("!test")
public class RagRetrievalService {

	private static final Logger log = LoggerFactory.getLogger(RagRetrievalService.class);
	private static final int DEFAULT_TOP_K = 8;
	private static final int MAX_TOP_K = 50;

	private final ObjectProvider<EmbeddingModel> embeddingModelProvider;
	private final MathProblemTemplateVectorSearch vectorSearch;

	public RagRetrievalService(
			ObjectProvider<EmbeddingModel> embeddingModelProvider,
			MathProblemTemplateVectorSearch vectorSearch
	) {
		this.embeddingModelProvider = embeddingModelProvider;
		this.vectorSearch = vectorSearch;
	}

	@Transactional(readOnly = true)
	public List<ProblemTemplateCard> retrieve(RetrievalRequest request) {
		EmbeddingModel embeddingModel = embeddingModelProvider.getIfAvailable();
		if (embeddingModel == null) {
			throw new IllegalStateException("EmbeddingModel 빈이 없습니다. OPENAI_API_KEY 와 spring.ai.openai 설정을 확인하세요.");
		}
		float[] queryVector = embeddingModel.embed(request.query());
		if (queryVector.length != EmbeddingDimensions.DIMENSION) {
			throw new IllegalStateException("쿼리 임베딩 차원 불일치: 기대 "
					+ EmbeddingDimensions.DIMENSION + " 실제 " + queryVector.length);
		}
		int topK = request.topK() != null ? request.topK() : DEFAULT_TOP_K;
		topK = Math.min(Math.max(topK, 1), MAX_TOP_K);
		log.debug("RAG retrieval topK={} grade={} semester={}", topK, request.filter().grade(), request.filter().semester());
		return vectorSearch.search(queryVector, request.filter(), topK);
	}
}
