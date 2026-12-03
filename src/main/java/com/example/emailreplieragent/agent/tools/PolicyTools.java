package com.example.emailreplieragent.agent.tools;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class PolicyTools {

	private final EmbeddingModel policyEmbeddingModel;
	private final EmbeddingStore<TextSegment> policyEmbeddingStore;
	private final int maxResults;
	private final double minScore;

	public PolicyTools(
			EmbeddingModel policyEmbeddingModel,
			EmbeddingStore<TextSegment> policyEmbeddingStore,
			@Value("${app.rag.max-results:4}") int maxResults,
			@Value("${app.rag.min-score:0.5}") double minScore
	) {
		this.policyEmbeddingModel = policyEmbeddingModel;
		this.policyEmbeddingStore = policyEmbeddingStore;
		this.maxResults = maxResults;
		this.minScore = minScore;
	}

	@Tool("""
			Search Investment24 company policies and return the most relevant excerpts.
			Use this tool for questions about KYC, blocked accounts, source of funds, withdrawals,
			trading and order rejections, fees, processing times, complaints, and escalation.
			""")
	public List<PolicyExcerpt> companyPolicy(
			@P("A focused natural-language question, for example: Why can a withdrawal be rejected for a blocked account?") String query
	) {
		log.info("Tool call: companyPolicy(query={})", query);
		if (query == null || query.isBlank()) {
			throw new IllegalArgumentException("query is required");
		}
		Embedding queryEmbedding = policyEmbeddingModel.embed(query.trim()).content();
		EmbeddingSearchResult<TextSegment> result = policyEmbeddingStore.search(
				EmbeddingSearchRequest.builder()
						.queryEmbedding(queryEmbedding)
						.maxResults(maxResults)
						.minScore(minScore)
						.build()
		);
		return result.matches().stream()
				.map(match -> new PolicyExcerpt(
						match.embedded().metadata().getString(Document.FILE_NAME),
						match.score(),
						match.embedded().text()
				))
				.toList();
	}
}
