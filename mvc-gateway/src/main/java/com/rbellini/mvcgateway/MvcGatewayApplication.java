package com.rbellini.mvcgateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import java.net.URI;

import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.*;
import static org.springframework.cloud.gateway.server.mvc.filter.LoadBalancerFilterFunctions.lb;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.predicate.GatewayRequestPredicates.path;

@SpringBootApplication
public class MvcGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(MvcGatewayApplication.class, args);
    }

    @Bean
    public RouterFunction<ServerResponse> apiRoute() {
        return route("sse")
                .route(path("/stream-sse-mvc"),
                        HandlerFunctions.http())
                .before(uri(URI.create("http://localhost:8781")))
                .build();
    }
}
