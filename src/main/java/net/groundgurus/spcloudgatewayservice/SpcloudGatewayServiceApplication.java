package net.groundgurus.spcloudgatewayservice;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import net.groundgurus.spcloudgatewayservice.gateway.UserClient;
import net.groundgurus.spcloudgatewayservice.model.Order;
import net.groundgurus.spcloudgatewayservice.model.User;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@SpringBootApplication
@EnableDiscoveryClient
@RestController
@RequiredArgsConstructor
public class SpcloudGatewayServiceApplication {
    private final UserClient userClient;

    public static void main(String[] args) {
        SpringApplication.run(SpcloudGatewayServiceApplication.class, args);
    }

    @GetMapping("/gateway/orders/{id}")
    public Mono<Order> getOrder(@PathVariable Long id) {
        return userClient.getUser(id)
                .map(user -> new Order(id, user))
                .onErrorResume(e -> Mono.just(fallback(id, e)));
    }
    
    @GetMapping("/gateway/users/{id}")
    public Mono<User> getUser(@PathVariable Long id) {
        return userClient.getUser(id)
                .onErrorResume(e -> Mono.just(userFallback(id, e)));
    }

    public Order fallback(@PathVariable Long id, Throwable throwable) {
        return new Order(id, new User(id, "Fallback User"));
    }
    
    public User userFallback(@PathVariable Long id, Throwable throwable) {
        return new User(id, "Fallback User");
    }
}
