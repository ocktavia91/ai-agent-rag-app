package com.mathmate.app.api.rag;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mathmate.app.contract.rag.RetrievalRequest;
import com.mathmate.app.contract.rag.RetrievalResponse;
import com.mathmate.app.rag.RagRetrievalService;

import jakarta.validation.Valid;

/**
 * F001 하이브리드 Retrieval. 인증된 사용자만 호출; 빈 검색은 200 + 빈 배열.
 */
@RestController
@RequestMapping("/api/rag")
@Profile("!test")
public class RagRetrievalController {

	private final RagRetrievalService ragRetrievalService;

	public RagRetrievalController(RagRetrievalService ragRetrievalService) {
		this.ragRetrievalService = ragRetrievalService;
	}

	@PostMapping("/retrieval")
	public RetrievalResponse retrieve(@Valid @RequestBody RetrievalRequest body) {
		return new RetrievalResponse(ragRetrievalService.retrieve(body));
	}
}
