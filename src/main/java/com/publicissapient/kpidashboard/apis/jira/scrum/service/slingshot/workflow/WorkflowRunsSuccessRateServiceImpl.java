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

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.publicissapient.kpidashboard.apis.enums.KPICode;
import com.publicissapient.kpidashboard.apis.enums.KPIExcelColumn;
import com.publicissapient.kpidashboard.apis.model.KPIExcelData;
import com.publicissapient.kpidashboard.common.model.application.DataCount;
import com.publicissapient.kpidashboard.common.model.slingshot.SlingshotTaskRun;

/**
 * Workflow Runs &amp; Success Rate (kpi229): runs per period as columns, success rate as the line.
 * Success rate = completed / (completed + failed) of the runs that have finished.
 */
@Service
public class WorkflowRunsSuccessRateServiceImpl extends WorkflowUsageKpiService {

	@Override
	protected KPICode kpiCode() {
		return KPICode.WORKFLOW_RUNS_SUCCESS_RATE;
	}

	@Override
	protected KPIExcelColumn excelColumn() {
		return KPIExcelColumn.WORKFLOW_RUNS_SUCCESS_RATE;
	}

	@Override
	protected boolean wrapByProject() {
		return true;
	}

	@Override
	protected DataCount point(Period period, Context context) {
		List<SlingshotTaskRun> runs = period.runs();
		long completed = runs.stream().filter(WorkflowUsageKpiService::isCompleted).count();
		long failed = runs.stream().filter(WorkflowUsageKpiService::isFailed).count();
		double successRate = successRate(completed, failed);

		Map<String, Object> hover = new LinkedHashMap<>();
		hover.put("Total Runs", runs.size());
		hover.put("Completed Runs", completed);
		hover.put("Failed Runs", failed);
		hover.put("Success Rate %", String.format("%.2f", successRate));

		DataCount dc = new DataCount();
		dc.setSProjectName(context.projectName());
		dc.setSSprintID(period.label());
		dc.setSSprintName(period.label());
		dc.setData(String.valueOf(runs.size()));
		dc.setValue((double) runs.size());
		dc.setLineValue(successRate);
		dc.setHoverValue(hover);
		return dc;
	}

	@Override
	protected void excelRows(Period week, Context context, List<KPIExcelData> rows) {
		Map<String, List<SlingshotTaskRun>> byWorkflow =
				week.runs().stream()
						.collect(
								Collectors.groupingBy(
										r -> workflowName(r, context.workflowNames()),
										java.util.TreeMap::new,
										Collectors.toList()));
		byWorkflow.forEach(
				(workflow, runs) -> {
					long completed = runs.stream().filter(WorkflowUsageKpiService::isCompleted).count();
					long failed = runs.stream().filter(WorkflowUsageKpiService::isFailed).count();
					KPIExcelData row = new KPIExcelData();
					row.setDaysWeeks(week.label());
					row.setWorkflow(workflow);
					row.setTotalRuns(String.valueOf(runs.size()));
					row.setCompletedRuns(String.valueOf(completed));
					row.setFailedRuns(String.valueOf(failed));
					row.setSuccessRatePercentage(String.format("%.2f", successRate(completed, failed)));
					rows.add(row);
				});
	}

	static double successRate(long completed, long failed) {
		long finished = completed + failed;
		return finished == 0 ? 0.0 : round(100.0 * completed / finished);
	}
}
