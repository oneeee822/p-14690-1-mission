package com.example.springai;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.springai.faq.entity.Faq;
import com.example.springai.faq.repository.FaqRepository;
import com.example.springai.faq.service.ChatService;
import com.example.springai.faq.service.FaqService;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureWebTestClient(timeout="120s")
class SpringaiApplicationTests {
	@Autowired
	private FaqRepository faqRepository;
	@Autowired
	private FaqService faqService;

	@Autowired
	private WebTestClient webTestClient;
	@Autowired
	private ChatService chatService;

	@Test
	@DisplayName("FAQ 게시글 초기화 테스트")
	void t1(){
		long count = faqRepository.count();
		System.out.println("FAQ 게시글 수: " + count);
		assert(count >= 1);
	}

	@Test
	@DisplayName("PGroonga FTS 검색 테스트")
	void t2() {
		List<Faq> results = faqService.searchFaq("배송");
		assertFalse(results.isEmpty());
		assertTrue(results.stream()
				.anyMatch(faq -> faq.getQuestion().contains("배송") || faq.getAnswer().contains("배송")));
		System.out.println("FTS 검색 결과:");
		results.forEach(System.out::println);
	}

	@Test
	@DisplayName("Ai Controller 테스트")
	void t3(){
		webTestClient.get()
				.uri(uri->
						uri.path("/api/v1/ai/chat")
								.queryParam("message","배송은 얼마나 걸리나요?")
								.build())
				.accept(MediaType.TEXT_EVENT_STREAM)
				.exchange()
				.expectStatus().isOk()
				.returnResult(String.class)
				.getResponseBody()
				.collectList()
				.map(list->String.join("",list))
				.doOnNext(response->{
					assertNotNull(response);
					assertFalse(response.isEmpty());
					System.out.println("AI 응답: " + response);
				})
				.block();

	}


	@Test
	@DisplayName("FAQ 기반 AI 챗봇 테스트")
	void t4(){
		// given
		String userMessage = "배송은 얼마나 걸려요?";

		// when & then
		String response = chatService.streamChatResponse(userMessage)
				.collectList()
				.map(list -> String.join("", list))
				.block();

		assertNotNull(response);
		assertFalse(response.isEmpty());
		System.out.println("AI 응답: " + response);
	}

	@Test
	@DisplayName("SSE 스트리밍 API 테스트")
	void t5(){
		webTestClient.get()
				.uri(uriBuilder -> uriBuilder
						.path("/api/v1/ai/chat")
						.queryParam("message", "환불 방법을 알려주세요")
						.build())
				.accept(MediaType.TEXT_EVENT_STREAM)
				.exchange()
				.expectStatus().isOk()
				.returnResult(String.class)
				.getResponseBody()
				.collectList()
				.map(list -> String.join("", list))
				.doOnNext(response -> {
					assertNotNull(response);
					assertFalse(response.isEmpty());
					System.out.println("SSE 응답: " + response);
				})
				.block();
	}
}