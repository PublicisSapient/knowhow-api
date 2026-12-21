package com.publicissapient.kpidashboard.apis.slingshot.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.publicissapient.kpidashboard.apis.config.CustomApiConfig;
import com.publicissapient.kpidashboard.apis.slingshot.model.SlingshotProjectDto;
import com.publicissapient.kpidashboard.apis.util.RestAPIUtils;
import com.publicissapient.kpidashboard.common.model.connection.Connection;
import com.publicissapient.kpidashboard.common.repository.connection.ConnectionRepository;

@ExtendWith(MockitoExtension.class)
class SlingshotProjectServiceTest {

	private static final String BASE_URL = "https://slingshot.test/api/v1";
	private static final String PROJECTS_RESPONSE =
			"""
			[
				{
					"id": "40e99128-7a65-40d2-b62d-d06c5853b18b",
					"client_id": "b97fbef7-cad9-4e56-9850-39e86c8fdf61",
					"name": "knowhow-test",
					"description": "",
					"giturl": "https://github.com/PublicisSapient/knowhow-auth-api.git",
					"credential_id": "a48e7bef-2a89-45f7-9ccc-272299bdcafb",
					"display_data": { "tags": [], "type": "user", "category": "slingshot" },
					"tasks_synced_at": null,
					"created_at": "2026-12-08T07:02:09.633Z",
					"sync_locked": false,
					"accessgroup": { "readaccess": { "users": [] } }
				},
				{
					"id": "ee3c4753-4792-401d-bf4a-240407c11058",
					"name": "Default Sustain Project",
					"giturl": "",
					"credential_id": null,
					"display_data": { "type": "user", "category": "sustain" }
				}
			]
			""";

	@Mock private ConnectionRepository connectionRepository;
	@Mock private RestAPIUtils restAPIUtils;
	@Mock private CustomApiConfig customApiConfig;

	private MockRestServiceServer server;
	private SlingshotProjectService service;
	private final String connectionId = new ObjectId().toHexString();

	@BeforeEach
	void setUp() {
		RestTemplate restTemplate = new RestTemplate();
		server = MockRestServiceServer.bindTo(restTemplate).build();
		service =
				new SlingshotProjectService(
						connectionRepository, restTemplate, restAPIUtils, customApiConfig);
	}

	private void givenConnectionWithToken() {
		givenConnectionWithToken("category=slingshot");
	}

	private void givenConnectionWithToken(String projectFilter) {
		Connection connection = new Connection();
		connection.setPassword("encrypted-token");
		when(connectionRepository.findById(new ObjectId(connectionId)))
				.thenReturn(Optional.of(connection));
		when(restAPIUtils.decryptPassword("encrypted-token")).thenReturn("plain-token");
		when(customApiConfig.getSlingshotBaseUrl()).thenReturn(BASE_URL);
		when(customApiConfig.getSlingshotProjectFilter()).thenReturn(projectFilter);
	}

	@Test
	void returnsAllProjectsWithOnlyIdNameAndGitUrl() throws Exception {
		givenConnectionWithToken();
		server
				.expect(requestTo(BASE_URL + "/projects?category=slingshot"))
				.andExpect(method(HttpMethod.GET))
				.andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer plain-token"))
				.andRespond(withSuccess(PROJECTS_RESPONSE, MediaType.APPLICATION_JSON));

		List<SlingshotProjectDto> projects = service.getProjects(connectionId);

		server.verify();
		assertEquals(2, projects.size());
		assertEquals(
				new SlingshotProjectDto(
						"40e99128-7a65-40d2-b62d-d06c5853b18b",
						"knowhow-test",
						"https://github.com/PublicisSapient/knowhow-auth-api.git"),
				projects.get(0));
		assertEquals("", projects.get(1).getGitUrl());

		List<Map<String, Object>> serialized =
				new ObjectMapper()
						.readValue(new ObjectMapper().writeValueAsString(projects), new TypeReference<>() {});
		assertEquals(List.of("id", "name", "giturl"), List.copyOf(serialized.get(0).keySet()));
	}

	@Test
	void usesTheConfiguredProjectFilter() {
		givenConnectionWithToken("category=sustain");
		server
				.expect(requestTo(BASE_URL + "/projects?category=sustain"))
				.andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

		assertTrue(service.getProjects(connectionId).isEmpty());
		server.verify();
	}

	@Test
	void sendsNoFilterWhenTheConfiguredFilterIsEmpty() {
		givenConnectionWithToken("");
		server
				.expect(requestTo(BASE_URL + "/projects"))
				.andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

		assertTrue(service.getProjects(connectionId).isEmpty());
		server.verify();
	}

	@Test
	void returnsEmptyListWhenConnectionDoesNotExist() {
		when(connectionRepository.findById(new ObjectId(connectionId))).thenReturn(Optional.empty());

		assertTrue(service.getProjects(connectionId).isEmpty());
	}

	@Test
	void returnsEmptyListWhenTheStoredTokenIsPlainTextAndCannotBeDecrypted() {
		Connection connection = new Connection();
		connection.setPassword("plain_token");
		when(connectionRepository.findById(new ObjectId(connectionId)))
				.thenReturn(Optional.of(connection));
		when(restAPIUtils.decryptPassword("plain_token"))
				.thenThrow(new IllegalArgumentException("Illegal base64 character 5f"));

		assertTrue(service.getProjects(connectionId).isEmpty());
		server.verify();
	}

	@Test
	void returnsEmptyListWhenSlingshotCallFails() {
		givenConnectionWithToken();
		server
				.expect(requestTo(BASE_URL + "/projects?category=slingshot"))
				.andRespond(withServerError());

		assertTrue(service.getProjects(connectionId).isEmpty());
		server.verify();
	}
}
