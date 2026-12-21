package com.publicissapient.kpidashboard.apis.slingshot.service;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.bson.types.ObjectId;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.publicissapient.kpidashboard.apis.config.CustomApiConfig;
import com.publicissapient.kpidashboard.apis.slingshot.model.SlingshotProjectDto;
import com.publicissapient.kpidashboard.apis.util.RestAPIUtils;
import com.publicissapient.kpidashboard.common.model.connection.Connection;
import com.publicissapient.kpidashboard.common.repository.connection.ConnectionRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class SlingshotProjectService {

	private static final String PROJECTS_PATH = "/projects";
	private static final ParameterizedTypeReference<List<SlingshotProjectDto>> PROJECT_LIST_TYPE =
			new ParameterizedTypeReference<>() {};

	private final ConnectionRepository connectionRepository;
	private final RestTemplate restTemplate;
	private final RestAPIUtils restAPIUtils;
	private final CustomApiConfig customApiConfig;

	/**
	 * Fetches the Slingshot projects visible to the token stored on the given connection.
	 *
	 * @param connectionId id of a Slingshot connection
	 * @return the projects, or an empty list if the connection is missing, its token cannot be read
	 *     or the call fails
	 */
	public List<SlingshotProjectDto> getProjects(String connectionId) {
		Connection connection = connectionRepository.findById(new ObjectId(connectionId)).orElse(null);
		if (connection == null || StringUtils.isBlank(connection.getPassword())) {
			log.warn("Slingshot connection {} not found or has no token", connectionId);
			return List.of();
		}

		String token = decryptToken(connection.getPassword());
		if (StringUtils.isBlank(token)) {
			log.error(
					"Slingshot connection {} has no readable token; edit the connection and save its token again",
					connectionId);
			return List.of();
		}

		HttpHeaders headers = new HttpHeaders();
		headers.setBearerAuth(token);
		headers.setAccept(List.of(MediaType.APPLICATION_JSON));

		String filter = customApiConfig.getSlingshotProjectFilter();
		String url =
				customApiConfig.getSlingshotBaseUrl()
						+ PROJECTS_PATH
						+ (StringUtils.isBlank(filter) ? "" : "?" + filter);
		try {
			List<SlingshotProjectDto> projects =
					restTemplate
							.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), PROJECT_LIST_TYPE)
							.getBody();
			return projects == null ? List.of() : projects;
		} catch (RestClientException ex) {
			log.error(
					"Error while fetching slingshot projects for connection {}: {}",
					connectionId,
					ex.getMessage());
			return List.of();
		}
	}

	/**
	 * The token is stored AES-encrypted. A connection saved before that was the case holds the plain
	 * token, which is not valid base64, so decrypting it fails.
	 */
	private String decryptToken(String storedToken) {
		try {
			return restAPIUtils.decryptPassword(storedToken);
		} catch (IllegalArgumentException ex) {
			return null;
		}
	}
}
