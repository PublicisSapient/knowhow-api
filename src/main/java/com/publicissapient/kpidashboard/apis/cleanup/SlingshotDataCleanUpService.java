/*******************************************************************************
 * Copyright 2014 CapitalOne, LLC.
 * Further development Copyright 2022 Sapient Corporation.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 ******************************************************************************/

package com.publicissapient.kpidashboard.apis.cleanup;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.publicissapient.kpidashboard.common.constant.ProcessorConstants;
import com.publicissapient.kpidashboard.common.repository.slingshot.SlingshotProjectRepository;
import com.publicissapient.kpidashboard.common.repository.slingshot.SlingshotTaskRepository;
import com.publicissapient.kpidashboard.common.repository.slingshot.SlingshotTaskRunRepository;
import com.publicissapient.kpidashboard.common.repository.slingshot.SlingshotWorkflowRepository;

/** Deletes the data the Slingshot processor collected for a tool config. */
@Service
public class SlingshotDataCleanUpService implements ToolDataCleanUpService {

	@Autowired private SlingshotTaskRunRepository slingshotTaskRunRepository;

	@Autowired private SlingshotTaskRepository slingshotTaskRepository;

	@Autowired private SlingshotProjectRepository slingshotProjectRepository;

	@Autowired private SlingshotWorkflowRepository slingshotWorkflowRepository;

	@Override
	public String getToolCategory() {
		return ProcessorConstants.SLINGSHOT;
	}

	@Override
	public void clean(String projectToolConfigId) {
		ObjectId toolConfigId = new ObjectId(projectToolConfigId);
		slingshotTaskRunRepository.deleteByProjectToolConfigId(toolConfigId);
		slingshotTaskRepository.deleteByProjectToolConfigId(toolConfigId);
		slingshotProjectRepository.deleteByProjectToolConfigId(toolConfigId);
		slingshotWorkflowRepository.deleteByProjectToolConfigId(toolConfigId);
	}
}
