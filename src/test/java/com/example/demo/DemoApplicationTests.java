package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DemoApplicationTests {

	@Autowired
	private TestRestTemplate restTemplate;

	@Test
	void contextLoads() {
	}

	@Test
	void testEndpointIsPublic() {
		ResponseEntity<String> response =
				restTemplate.getForEntity("/api/v1/test", String.class);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(response.getBody()).isEqualTo("Tenant ID = null");
	}

	@Test
	void documentUploadAcceptsBearerToken() {
		String accessToken = createAccessToken("upload-test");

		ResponseEntity<Map> uploadResponse =
				uploadTextFile(
						accessToken,
						"test.txt",
						"hello");

		assertThat(uploadResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(uploadResponse.getBody().get("status"))
				.isEqualTo("PROCESSING");
	}

	@Test
	void keywordSearchReturnsUploadedTenantChunks() {
		String accessToken = createAccessToken("search-test");

		uploadTextFile(
				accessToken,
				"privacy.txt",
				"Private data search supports tenant isolation and privacy controls.");

		HttpHeaders headers = new HttpHeaders();
		headers.setBearerAuth(accessToken);
		headers.setContentType(MediaType.APPLICATION_JSON);

		ResponseEntity<Map> searchResponse =
				restTemplate.postForEntity(
						"/api/v1/search/keyword",
						new HttpEntity<>(
								Map.of("query", "tenant isolation", "topK", 5),
								headers),
						Map.class);

		assertThat(searchResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat((Integer) searchResponse.getBody().get("totalHits"))
				.isGreaterThan(0);
	}

	@Test
	void documentStatusEndpointsReturnTenantDocumentAndJob() {
		String accessToken = createAccessToken("status-test");

		ResponseEntity<Map> uploadResponse =
				uploadTextFile(
						accessToken,
						"status.txt",
						"status endpoint document content");

		String documentId =
				(String) uploadResponse.getBody().get("documentId");

		HttpHeaders headers = new HttpHeaders();
		headers.setBearerAuth(accessToken);

		ResponseEntity<Map[]> documentsResponse =
				restTemplate.exchange(
						"/api/v1/documents",
						org.springframework.http.HttpMethod.GET,
						new HttpEntity<>(headers),
						Map[].class);

		assertThat(documentsResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(documentsResponse.getBody()).isNotEmpty();

		ResponseEntity<Map> documentResponse =
				restTemplate.exchange(
						"/api/v1/documents/" + documentId,
						org.springframework.http.HttpMethod.GET,
						new HttpEntity<>(headers),
						Map.class);

		assertThat(documentResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(documentResponse.getBody().get("documentId"))
				.isEqualTo(documentId);

		ResponseEntity<Map> statusResponse =
				restTemplate.exchange(
						"/api/v1/documents/" + documentId + "/status",
						org.springframework.http.HttpMethod.GET,
						new HttpEntity<>(headers),
						Map.class);

		assertThat(statusResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(statusResponse.getBody().get("latestJob")).isNotNull();

		ResponseEntity<Map[]> jobsResponse =
				restTemplate.exchange(
						"/api/v1/admin/jobs",
						org.springframework.http.HttpMethod.GET,
						new HttpEntity<>(headers),
						Map[].class);

		assertThat(jobsResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(jobsResponse.getBody()).isNotEmpty();
	}

	private String createAccessToken(String tenantName) {
		ResponseEntity<Map> tenantResponse =
				restTemplate.postForEntity(
						"/api/v1/admin/tenants",
						Map.of("name", tenantName, "plan", "free"),
						Map.class);

		assertThat(tenantResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

		String apiKey =
				(String) tenantResponse.getBody().get("apiKey");

		ResponseEntity<Map> tokenResponse =
				restTemplate.postForEntity(
						"/api/v1/admin/token",
						Map.of("apiKey", apiKey),
						Map.class);

		assertThat(tokenResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

		return (String) tokenResponse.getBody().get("accessToken");
	}

	private ResponseEntity<Map> uploadTextFile(
			String accessToken,
			String filename,
			String text) {
		HttpHeaders headers = new HttpHeaders();
		headers.setBearerAuth(accessToken);
		headers.setContentType(MediaType.MULTIPART_FORM_DATA);

		ByteArrayResource file =
				new ByteArrayResource(
						text.getBytes(StandardCharsets.UTF_8)) {
					@Override
					public String getFilename() {
						return filename;
					}
				};

		MultiValueMap<String, Object> body =
				new LinkedMultiValueMap<>();
		body.add("file", file);

		return restTemplate.postForEntity(
				"/api/v1/documents/upload",
				new HttpEntity<>(body, headers),
				Map.class);
	}
}
