package com.example.emailreplieragent.agent.rag;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.ClassPathDocumentLoader;
import dev.langchain4j.data.document.parser.apache.tika.ApacheTikaDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.bgesmallenv15q.BgeSmallEnV15QuantizedEmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Slf4j
@Configuration
class PolicyRagConfiguration {

	@Bean
	EmbeddingModel policyEmbeddingModel() {
		return new BgeSmallEnV15QuantizedEmbeddingModel();
	}

	@Bean
	EmbeddingStore<TextSegment> policyEmbeddingStore(
			EmbeddingModel policyEmbeddingModel,
			@Value("${app.rag.policy-location:company-policy}") String policyLocation,
			@Value("${app.rag.chunk-size:500}") int chunkSize,
			@Value("${app.rag.chunk-overlap:100}") int chunkOverlap
	) {
		List<Document> documents = ClassPathDocumentLoader.loadDocumentsRecursively(
				policyLocation,
				new ApacheTikaDocumentParser()
		);
		EmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();
		EmbeddingStoreIngestor.builder()
				.documentSplitter(DocumentSplitters.recursive(chunkSize, chunkOverlap))
				.embeddingModel(policyEmbeddingModel)
				.embeddingStore(embeddingStore)
				.build()
				.ingest(documents);
		log.info("Ingested {} company policy documents from '{}'", documents.size(), policyLocation);
		return embeddingStore;
	}
}
