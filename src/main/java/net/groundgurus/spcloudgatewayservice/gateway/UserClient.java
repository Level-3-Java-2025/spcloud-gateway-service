package net.groundgurus.spcloudgatewayservice.gateway;

import net.groundgurus.spcloudgatewayservice.model.User;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class UserClient {
    private final WebClient.Builder webClientBuilder;

    public UserClient(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }

    public Mono<User> getUser(Long id) {
        return webClientBuilder.build()
                .get()
                .uri("lb://USER-SERVICE/users/{id}", id)
                .retrieve()
                .bodyToMono(User.class);
    }
}
