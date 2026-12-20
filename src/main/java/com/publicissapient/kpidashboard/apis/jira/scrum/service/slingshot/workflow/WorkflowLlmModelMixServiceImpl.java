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

/**
 * LLM Model Mix (kpi232): completed runs per model; the hover shows each model's share and cost.
 */
@Service
public class WorkflowLlmModelMixServiceImpl extends WorkflowUsageKpiService {

	@Override
	protected KPICode kpiCode() {
		return KPICode.WORKFLOW_LLM_MODEL_MIX;
	}

	@Override
	protected KPIExcelColumn excelColumn() {
		return KPIExcelColumn.WORKFLOW_LLM_MODEL_MIX;
	}

	@Override
	public Double calculateThresholdValue(FieldMapping fieldMapping) {
		return calculateThresholdValue(
				fieldMapping.getThresholdValueKPI232(), KPICode.WORKFLOW_LLM_MODEL_MIX.getKpiId());
	}

	/** Maturity: the completed runs per week over the periods. */
	@Override
	protected String maturityValue(List<Period> periods, int weeksPerPeriod) {
		return perWeek(
				periods.stream()
						.mapToLong(p -> p.runs().stream().filter(WorkflowUsageKpiService::isCompleted).count())
						.sum(),
				periods,
				weeksPerPeriod);
	}

	@Override
	protected DataCount point(Period period, Context context) {
		List<SlingshotTaskRun> completed =
				period.runs().stream().filter(WorkflowUsageKpiService::isCompleted).toList();
		Map<String, List<SlingshotTaskRun>> byModel =
				completed.stream().collect(Collectors.groupingBy(WorkflowUsageKpiService::modelName));

		Map<String, Object> value = new LinkedHashMap<>();
		context.modelSeries().forEach(model -> value.put(model, 0));
		Map<String, Object> hover = new LinkedHashMap<>();
		hover.put("Completed Runs", completed.size());
		byModel.forEach(
				(model, runs) -> {
					value.put(model, runs.size());
					hover.put(
							model,
							String.format("%.2f%% | %.2f", share(runs.size(), completed.size()), cost(runs)));
				});

		DataCount dc = new DataCount();
		dc.setDate(isoDate(period));
		dc.setSSprintName(period.label());
		dc.setValue(value);
		dc.setHoverValue(hover);
		return dc;
	}

	@Override
	protected void excelRows(Period week, Context context, List<KPIExcelData> rows) {
		List<SlingshotTaskRun> completed =
				week.runs().stream().filter(WorkflowUsageKpiService::isCompleted).toList();
		completed.stream()
				.collect(
						Collectors.groupingBy(
								WorkflowUsageKpiService::modelName, java.util.TreeMap::new, Collectors.toList()))
				.forEach(
						(model, runs) -> {
							KPIExcelData row = new KPIExcelData();
							row.setDaysWeeks(week.label());
							row.setModel(model);
							row.setCompletedRuns(String.valueOf(runs.size()));
							row.setSharePercentage(String.format("%.2f", share(runs.size(), completed.size())));
							row.setCost(String.format("%.2f", cost(runs)));
							rows.add(row);
						});
	}

	static double share(int part, int total) {
		return total == 0 ? 0.0 : round(100.0 * part / total);
	}

	static double cost(List<SlingshotTaskRun> runs) {
		return round(runs.stream().mapToDouble(r -> nz(r.getTotalCost())).sum());
	}
}
