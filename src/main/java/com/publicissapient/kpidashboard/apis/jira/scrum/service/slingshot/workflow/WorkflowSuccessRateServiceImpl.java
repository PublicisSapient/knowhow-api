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
import com.publicissapient.kpidashboard.apis.model.KpiElement;
import com.publicissapient.kpidashboard.common.model.application.DataCount;
import com.publicissapient.kpidashboard.common.model.application.FieldMapping;
import com.publicissapient.kpidashboard.common.model.slingshot.SlingshotTaskRun;

/**
 * Workflow Success Rate (kpi233): share of the runs that have finished in the period that
 * completed, completed / (completed + failed). A line with forecast and a maturity.
 */
@Service
public class WorkflowSuccessRateServiceImpl extends WorkflowUsageKpiService {

	@Override
	protected KPICode kpiCode() {
		return KPICode.WORKFLOW_SUCCESS_RATE;
	}

	@Override
	protected KPIExcelColumn excelColumn() {
		return KPIExcelColumn.WORKFLOW_SUCCESS_RATE;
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
				fieldMapping.getThresholdValueKPI233(), KPICode.WORKFLOW_SUCCESS_RATE.getKpiId());
	}

	@Override
	protected DataCount point(Period period, Context context) {
		long completed = period.runs().stream().filter(WorkflowUsageKpiService::isCompleted).count();
		long failed = period.runs().stream().filter(WorkflowUsageKpiService::isError).count();
		double rate = successRate(completed, failed);

		Map<String, Object> hover = new LinkedHashMap<>();
		hover.put("Completed Runs", completed);
		hover.put("Error Runs", failed);
		hover.put("Success Rate %", String.format("%.2f", rate));

		DataCount dc = new DataCount();
		dc.setSProjectName(context.projectName());
		dc.setSSprintID(period.label());
		dc.setSSprintName(period.label());
		dc.setData(String.format("%.2f", rate));
		dc.setValue(rate);
		dc.setHoverValue(hover);
		return dc;
	}

	/** Overall maturity from the success rate of all finished runs in the last 12 weeks. */
	@Override
	protected void onKpiBuilt(KpiElement kpiElement, List<Period> weeks) {
		long completed = 0;
		long failed = 0;
		for (Period week : weeks) {
			completed += week.runs().stream().filter(WorkflowUsageKpiService::isCompleted).count();
			failed += week.runs().stream().filter(WorkflowUsageKpiService::isError).count();
		}
		if (completed + failed == 0) {
			return;
		}
		String overall = String.valueOf(successRate(completed, failed));
		kpiElement.setOverallMaturity(maturityLevel(overall));
		kpiElement.setOverAllMaturityValue(overall);
	}

	/** Maturity of a series: the success rate of all runs that finished in its periods. */
	@Override
	protected String maturityValue(List<Period> periods, int weeksPerPeriod) {
		long completed = 0;
		long failed = 0;
		for (Period period : periods) {
			completed += period.runs().stream().filter(WorkflowUsageKpiService::isCompleted).count();
			failed += period.runs().stream().filter(WorkflowUsageKpiService::isError).count();
		}
		return completed + failed == 0 ? null : String.valueOf(successRate(completed, failed));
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
					long completed = runs.stream().filter(WorkflowUsageKpiService::isCompleted).count();
					long failed = runs.stream().filter(WorkflowUsageKpiService::isError).count();
					KPIExcelData row = new KPIExcelData();
					row.setDaysWeeks(week.label());
					row.setWorkflow(workflow);
					row.setCompletedRuns(String.valueOf(completed));
					row.setErrorRuns(String.valueOf(failed));
					row.setSuccessRatePercentage(String.format("%.2f", successRate(completed, failed)));
					rows.add(row);
				});
	}
}
