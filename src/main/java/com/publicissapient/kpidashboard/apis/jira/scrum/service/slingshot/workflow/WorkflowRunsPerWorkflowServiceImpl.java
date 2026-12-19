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

package com.publicissapient.kpidashboard.apis.jira.scrum.service.slingshot.workflow;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.publicissapient.kpidashboard.apis.enums.KPICode;
import com.publicissapient.kpidashboard.apis.enums.KPIExcelColumn;
import com.publicissapient.kpidashboard.apis.model.KPIExcelData;
import com.publicissapient.kpidashboard.common.model.application.DataCount;
import com.publicissapient.kpidashboard.common.model.slingshot.SlingshotTaskRun;

/**
 * Runs per Workflow (kpi234): the workflow runs started in the period, one series per workflow.
 * Every run counts, whatever its status, like the total of Workflow Runs; the hover shows how many
 * of them completed and how many ended in error.
 */
@Service
public class WorkflowRunsPerWorkflowServiceImpl extends WorkflowUsageKpiService {

	@Override
	protected KPICode kpiCode() {
		return KPICode.WORKFLOW_RUNS_PER_WORKFLOW;
	}

	@Override
	protected KPIExcelColumn excelColumn() {
		return KPIExcelColumn.WORKFLOW_RUNS_PER_WORKFLOW;
	}

	@Override
	protected DataCount point(Period period, Context context) {
		Map<String, List<SlingshotTaskRun>> byWorkflow =
				period.runs().stream()
						.collect(Collectors.groupingBy(r -> workflowName(r, context.workflowNames())));

		List<DataCount> parts = new ArrayList<>();
		for (String workflow : context.startedWorkflowSeries()) {
			parts.add(part(workflow, byWorkflow.getOrDefault(workflow, List.of()).size()));
		}
		Map<String, Object> hover = new LinkedHashMap<>();
		hover.put("Total Runs", period.runs().size());
		byWorkflow.forEach(
				(workflow, runs) ->
						hover.put(
								workflow,
								String.format(
										"%d completed | %d error",
										runs.stream().filter(WorkflowUsageKpiService::isCompleted).count(),
										runs.stream().filter(WorkflowUsageKpiService::isError).count())));

		DataCount dc = new DataCount();
		dc.setDate(isoDate(period));
		dc.setSSprintName(period.label());
		dc.setData(String.valueOf(period.runs().size()));
		dc.setValue(parts);
		dc.setHoverValue(hover);
		return dc;
	}

	@Override
	protected void excelRows(Period week, Context context, List<KPIExcelData> rows) {
		week.runs().stream()
				.collect(
						Collectors.groupingBy(
								r -> workflowName(r, context.workflowNames()), TreeMap::new, Collectors.toList()))
				.forEach(
						(workflow, runs) -> {
							KPIExcelData row = new KPIExcelData();
							row.setDaysWeeks(week.label());
							row.setWorkflow(workflow);
							row.setCompletedRuns(
									String.valueOf(
											runs.stream().filter(WorkflowUsageKpiService::isCompleted).count()));
							row.setErrorRuns(
									String.valueOf(runs.stream().filter(WorkflowUsageKpiService::isError).count()));
							row.setTotalRuns(String.valueOf(runs.size()));
							rows.add(row);
						});
	}
}
