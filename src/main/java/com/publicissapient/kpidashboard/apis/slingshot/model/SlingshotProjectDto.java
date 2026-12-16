package com.publicissapient.kpidashboard.apis.slingshot.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** A Slingshot project, reduced to the fields KnowHOW needs. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SlingshotProjectDto {

	private String id;

	private String name;

	@JsonProperty("giturl")
	private String gitUrl;
}
