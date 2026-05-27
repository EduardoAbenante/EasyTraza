package cat.copernic.backendeasytraza;

import java.net.URI;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.function.RequestPredicates;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerResponse;

@SpringBootApplication
public class BackendeasytrazaApplication {

    public static void main(String[] args) {
        SpringApplication.run(BackendeasytrazaApplication.class, args);
    }

    @Bean
    public RouterFunction<ServerResponse> rootRedirect() {
        return RouterFunctions.route(
                RequestPredicates.GET("/"),
                request -> ServerResponse.temporaryRedirect(URI.create("/login")).build()
        );
    }

}
