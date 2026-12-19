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
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.publicissapient.kpidashboard.apis.enums.KPICode;
import com.publicissapient.kpidashboard.apis.enums.KPIExcelColumn;
import com.publicissapient.kpidashboard.apis.model.KPIExcelData;
import com.publicissapient.kpidashboard.common.model.application.DataCount;
import com.publicissapient.kpidashboard.common.model.application.FieldMapping;
import com.publicissapient.kpidashboard.common.model.slingshot.SlingshotTaskRun;

/**
 * Workflow Runs (kpi229): number of workflow runs started in the period, as a line with forecast.
 */
@Service
public class WorkflowRunsServiceImpl extends WorkflowUsageKpiService {

	@Override
	protected KPICode kpiCode() {
		return KPICode.WORKFLOW_RUNS;
	}

	@Override
	protected KPIExcelColumn excelColumn() {
		return KPIExcelColumn.WORKFLOW_RUNS;
	}

	@Override
	protected boolean wrapByProject() {
		return true;
	}

	@Override
	protected boolean forecast() {
		return true;
	}

	@Override
	public Double calculateThresholdValue(FieldMapping fieldMapping) {
		return calculateThresholdValue(
				fieldMapping.getThresholdValueKPI229(), KPICode.WORKFLOW_RUNS.getKpiId());
	}

	/** Maturity of a series: the runs started per week over the periods of the series. */
	@Override
	protected String maturityValue(List<Period> periods, int weeksPerPeriod) {
		long runs = periods.stream().mapToLong(p -> p.runs().size()).sum();
		return periods.isEmpty()
				? null
				: String.valueOf(round((double) runs / (periods.size() * weeksPerPeriod)));
	}

	@Override
	protected DataCount point(Period period, Context context) {
		List<SlingshotTaskRun> runs = period.runs();
		Map<String, Object> hover = new LinkedHashMap<>();
		hover.put("Total Runs", runs.size());
		hover.put("Completed Runs", runs.stream().filter(WorkflowUsageKpiService::isCompleted).count());
		hover.put("Error Runs", runs.stream().filter(WorkflowUsageKpiService::isError).count());

		DataCount dc = new DataCount();
		dc.setSProjectName(context.projectName());
		dc.setSSprintID(period.label());
		dc.setSSprintName(period.label());
		dc.setData(String.valueOf(runs.size()));
		dc.setValue((double) runs.size());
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
										TreeMap::new,
										Collectors.toList()));
		byWorkflow.forEach(
				(workflow, runs) -> {
					KPIExcelData row = new KPIExcelData();
					row.setDaysWeeks(week.label());
					row.setWorkflow(workflow);
					row.setCompletedRuns(
							String.valueOf(runs.stream().filter(WorkflowUsageKpiService::isCompleted).count()));
					row.setErrorRuns(
							String.valueOf(runs.stream().filter(WorkflowUsageKpiService::isError).count()));
					row.setTotalRuns(String.valueOf(runs.size()));
					rows.add(row);
				});
	}
}
