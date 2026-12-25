package com.example.messagingredis;

import org.junit.jupiter.api.Test;

import org.springframework.data.redis.core.StringRedisTemplate;

import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MessagingRedisApplicationTests {

	private final StringRedisTemplate template = mock(StringRedisTemplate.class);

	private final Receiver receiver = new Receiver();

	@Test
	void stopsAfterReceivingAMessage() throws InterruptedException {
		receiveOnAttempt(2);
		MessagingRedisApplication.sendMessages(template, receiver, 0);
		verify(template, times(2)).convertAndSend("chat", "Hello from Redis!");
	}

	@Test
	void acceptsDeliveryOnTheLastAttempt() throws InterruptedException {
		receiveOnAttempt(20);
		MessagingRedisApplication.sendMessages(template, receiver, 0);
		verify(template, times(20)).convertAndSend("chat", "Hello from Redis!");
	}

	@Test
	void failsIfNoMessageIsReceived() {
		assertThatIllegalStateException()
				.isThrownBy(() -> MessagingRedisApplication.sendMessages(template, receiver, 0))
				.withMessageContaining("20 attempts");
		verify(template, times(20)).convertAndSend("chat", "Hello from Redis!");
	}

	private void receiveOnAttempt(int attempt) {
		int[] attempts = { 0 };
		when(template.convertAndSend("chat", "Hello from Redis!")).thenAnswer(call -> {
			if (++attempts[0] == attempt) {
				receiver.receiveMessage("Hello from Redis!");
			}
			return 1L;
		});
	}

}
