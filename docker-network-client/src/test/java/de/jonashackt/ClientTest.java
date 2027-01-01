package de.jonashackt;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ContextConfiguration;
import org.testcontainers.containers.DockerComposeContainer;
import org.testcontainers.containers.wait.strategy.Wait;

import java.io.File;

import static io.restassured.RestAssured.when;
import static org.hamcrest.Matchers.containsString;

@ContextConfiguration()
public class ClientTest {

	private static DockerComposeContainer services =
			new DockerComposeContainer(new File("../docker-compose.yml"))
					.withExposedService("server-alice", 8443,Wait.forListeningPort())
					.withExposedService("server-tom", 8443, Wait.forListeningPort())
					.withExposedService("client-bob", 8080, Wait.forHttp("/swagger-ui.html").forStatusCode(200));

	@BeforeAll
	public static void startServices() {
		services.start();
	}

	@AfterAll
	public static void stopServices() {
		services.stop();
	}

	@Test
	public void is_client_bob_able_to_call_all_servers_with_client_certs() {

		when()
			.get("http://localhost:8080/secretservers")
		.then()
			.statusCode(200)
			.assertThat()
				.body(containsString("Both Servers called - Alice said 'Alice answering!' & Tom replied 'Tom answering!'."));
	}
}
