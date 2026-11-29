package com.example.emailreplieragent.agent;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/agent")
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class AgentController {

	private final AgentService agentService;

	@PostMapping("/reply")
	ResponseEntity<AgentResponse> reply(@RequestBody AgentRequest request) {
		return ResponseEntity.ok(agentService.handleInquiry(request));
	}
}
