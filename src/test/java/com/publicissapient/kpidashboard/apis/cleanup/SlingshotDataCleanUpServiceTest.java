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

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.bson.types.ObjectId;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import com.publicissapient.kpidashboard.common.constant.ProcessorConstants;
import com.publicissapient.kpidashboard.common.repository.slingshot.SlingshotProjectRepository;
import com.publicissapient.kpidashboard.common.repository.slingshot.SlingshotTaskRepository;
import com.publicissapient.kpidashboard.common.repository.slingshot.SlingshotTaskRunRepository;
import com.publicissapient.kpidashboard.common.repository.slingshot.SlingshotWorkflowRepository;

@RunWith(MockitoJUnitRunner.class)
public class SlingshotDataCleanUpServiceTest {

	@Mock private SlingshotTaskRunRepository slingshotTaskRunRepository;

	@Mock private SlingshotTaskRepository slingshotTaskRepository;

	@Mock private SlingshotProjectRepository slingshotProjectRepository;

	@Mock private SlingshotWorkflowRepository slingshotWorkflowRepository;

	@InjectMocks private SlingshotDataCleanUpService slingshotDataCleanUpService;

	@Test
	public void getToolCategory() {
		assertEquals(ProcessorConstants.SLINGSHOT, slingshotDataCleanUpService.getToolCategory());
	}

	@Test
	public void clean() {
		ObjectId toolConfigId = new ObjectId("5e9e4593e4b0c8ece56710c3");
		slingshotDataCleanUpService.clean(toolConfigId.toHexString());
		verify(slingshotTaskRunRepository, times(1)).deleteByProjectToolConfigId(toolConfigId);
		verify(slingshotTaskRepository, times(1)).deleteByProjectToolConfigId(toolConfigId);
		verify(slingshotProjectRepository, times(1)).deleteByProjectToolConfigId(toolConfigId);
		verify(slingshotWorkflowRepository, times(1)).deleteByProjectToolConfigId(toolConfigId);
	}
}
