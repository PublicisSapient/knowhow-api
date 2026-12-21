package com.publicissapient.kpidashboard.apis.slingshot.controller;

import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.publicissapient.kpidashboard.apis.model.ServiceResponse;
import com.publicissapient.kpidashboard.apis.slingshot.model.SlingshotProjectDto;
import com.publicissapient.kpidashboard.apis.slingshot.service.SlingshotProjectService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/slingshot/projects")
@RequiredArgsConstructor
@Tag(name = "Slingshot Controller", description = "APIs for Slingshot Tool Configurations")
public class SlingshotProjectController {

	private final SlingshotProjectService slingshotProjectService;

	@Operation(
			summary = "Get Slingshot Projects",
			description =
					"Fetches the Slingshot projects (id, name, giturl) accessible with the given connection.")
	@GetMapping(value = "/{connectionId}", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ServiceResponse> getSlingshotProjects(
			@Parameter(
							description = "Slingshot Connection ID",
							required = true,
							example = "64b0c7f5e1b2c3d4e5f67890")
					@PathVariable("connectionId")
					String connectionId) {
		if (!ObjectId.isValid(connectionId)) {
			return ResponseEntity.badRequest()
					.body(new ServiceResponse(false, "Invalid connection id", null));
		}

		List<SlingshotProjectDto> projects = slingshotProjectService.getProjects(connectionId);
		ServiceResponse response =
				projects.isEmpty()
						? new ServiceResponse(
								false,
								"No Slingshot workspaces found. Check the token of this connection; if the connection"
										+ " was saved earlier, edit it and save the token again.",
								null)
						: new ServiceResponse(true, "Fetched successfully", projects);
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}
}
