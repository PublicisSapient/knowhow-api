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
import com.publicissapient.kpidashboard.common.model.application.FieldMapping;
import com.publicissapient.kpidashboard.common.model.slingshot.SlingshotTaskRun;

/** AI Cost (kpi231): cost Slingshot reports for the completed runs, one series per workflow. */
@Service
public class WorkflowAiCostServiceImpl extends WorkflowUsageKpiService {

	@Override
	protected KPICode kpiCode() {
		return KPICode.WORKFLOW_AI_COST;
	}

	@Override
	protected KPIExcelColumn excelColumn() {
		return KPIExcelColumn.WORKFLOW_AI_COST;
	}

	@Override
	public Double calculateThresholdValue(FieldMapping fieldMapping) {
		return calculateThresholdValue(
				fieldMapping.getThresholdValueKPI231(), KPICode.WORKFLOW_AI_COST.getKpiId());
	}

	/** Maturity: the cost of the completed runs per week over the periods (as reported). */
	@Override
	protected String maturityValue(List<Period> periods, int weeksPerPeriod) {
		if (periods.isEmpty()) {
			return null;
		}
		double cost =
				periods.stream()
						.flatMap(p -> p.runs().stream())
						.filter(WorkflowUsageKpiService::isCompleted)
						.mapToDouble(r -> nz(r.getTotalCost()))
						.sum();
		return String.valueOf(round(cost / (periods.size() * weeksPerPeriod)));
	}

	@Override
	protected DataCount point(Period period, Context context) {
		Map<String, Object> value = new LinkedHashMap<>();
		context.workflowSeries().forEach(workflow -> value.put(workflow, 0.0));
		double total = 0;
		int completed = 0;
		for (SlingshotTaskRun run : period.runs()) {
			if (!isCompleted(run)) {
				continue;
			}
			completed++;
			total += nz(run.getTotalCost());
			value.merge(
					workflowName(run, context.workflowNames()),
					nz(run.getTotalCost()),
					(a, b) -> (double) a + (double) b);
		}
		value.replaceAll((k, v) -> round((double) v));

		Map<String, Object> hover = new LinkedHashMap<>();
		hover.put("Completed Runs", completed);
		hover.put("Cost", round(total));

		DataCount dc = new DataCount();
		dc.setDate(isoDate(period));
		dc.setSSprintName(period.label());
		dc.setValue(value);
		dc.setHoverValue(hover);
		return dc;
	}

	@Override
	protected void excelRows(Period week, Context context, List<KPIExcelData> rows) {
		week.runs().stream()
				.filter(WorkflowUsageKpiService::isCompleted)
				.collect(
						Collectors.groupingBy(
								r -> workflowName(r, context.workflowNames()),
								java.util.TreeMap::new,
								Collectors.toList()))
				.forEach(
						(workflow, runs) -> {
							KPIExcelData row = new KPIExcelData();
							row.setDaysWeeks(week.label());
							row.setWorkflow(workflow);
							row.setCompletedRuns(String.valueOf(runs.size()));
							row.setCost(
									String.format(
											"%.2f", round(runs.stream().mapToDouble(r -> nz(r.getTotalCost())).sum())));
							rows.add(row);
						});
	}
}
