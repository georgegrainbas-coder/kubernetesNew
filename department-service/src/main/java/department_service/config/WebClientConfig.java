package department_service.config;


import department_service.client.EmployeeClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.reactive.LoadBalancedExchangeFilterFunction;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.support.WebClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
public class WebClientConfig {


    @Bean
    public WebClient employeeWebClient(@Value("${EMPLOYEE_SERVICE_URL:http:localhost:8082}") String employeeServiceUrl) {
        return WebClient.builder()
                .baseUrl(employeeServiceUrl)
                .build();

    }

    @Bean
    public EmployeeClient employeeClient(WebClient employeeWebClient){
        HttpServiceProxyFactory httpServiceProxyFactory =
                HttpServiceProxyFactory
                        .builderFor(WebClientAdapter.create(employeeWebClient))
                        .build();
        return httpServiceProxyFactory.createClient(EmployeeClient.class);
    }
}