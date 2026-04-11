package io.github.shinyruo.hellocucumber.agent;

import io.restassured.http.Method;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import lombok.Getter;
import lombok.Setter;

import java.util.Properties;

import static io.restassured.RestAssured.given;

public class WebRequestAgent extends AbstractAgent {
    @Setter
    @Getter
    private Response response;
    private RequestSpecification request;

    public WebRequestAgent(String agentName, Properties properties) {
        super(agentName, properties);
        this.request = given();
    }

    public void setHeader(String header, String value) {
        this.request.header(header, value);
    }

    public void setBody(String body) {
        this.request.body(body);
    }

    public void sendRequest(Method method, String url) {
        setResponse(request.baseUri(url).request(method));
    }

    public void sendRequest(Method method) {
        if (response == null) {
            throw new IllegalStateException("No URL set. Use sendRequest(Method, String url) instead.");
        }
        setResponse(request.request(method));
    }
}
