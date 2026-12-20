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
 * Tokens Per Run (kpi230): average of the token counts Slingshot reports for a completed run, shown
 * as reported, as a line with the project target. In the stored runs Slingshot's total equals
 * prompt + completion; the prompt and completion counts are in the hover and the export as
 * reported.
 */
@Service
public class WorkflowTokensPerRunServiceImpl extends WorkflowUsageKpiService {

	private static final String PROMPT = "Prompt";
	private static final String COMPLETION = "Completion";
	private static final String TOTAL = "Total";

	@Override
	protected KPICode kpiCode() {
		return KPICode.WORKFLOW_TOKENS_PER_RUN;
	}

	@Override
	protected KPIExcelColumn excelColumn() {
		return KPIExcelColumn.WORKFLOW_TOKENS_PER_RUN;
	}

	@Override
	protected boolean wrapByProject() {
		return true;
	}

	@Override
	protected boolean forecast() {
		return true;
	}

	/** Maturity: the tokens Slingshot reports per completed run over the periods. */
	@Override
	protected String maturityValue(List<Period> periods, int weeksPerPeriod) {
		List<SlingshotTaskRun> completed =
				periods.stream()
						.flatMap(p -> p.runs().stream())
						.filter(WorkflowUsageKpiService::isCompleted)
						.toList();
		return completed.isEmpty() ? null : String.valueOf(averages(completed).get(TOTAL));
	}

	@Override
	public Double calculateThresholdValue(FieldMapping fieldMapping) {
		return calculateThresholdValue(
				fieldMapping.getThresholdValueKPI230(), KPICode.WORKFLOW_TOKENS_PER_RUN.getKpiId());
	}

	@Override
	protected DataCount point(Period period, Context context) {
		List<SlingshotTaskRun> completed =
				period.runs().stream().filter(WorkflowUsageKpiService::isCompleted).toList();
		Map<String, Double> avg = averages(completed);

		Map<String, Object> hover = new LinkedHashMap<>();
		hover.put("Completed Runs", completed.size());
		hover.put("Prompt Tokens", avg.get(PROMPT));
		hover.put("Completion Tokens", avg.get(COMPLETION));
		hover.put("Tokens Per Run", avg.get(TOTAL));

		DataCount dc = new DataCount();
		dc.setSProjectName(context.projectName());
		dc.setSSprintID(period.label());
		dc.setSSprintName(period.label());
		dc.setData(String.format("%.2f", avg.get(TOTAL)));
		dc.setValue(avg.get(TOTAL));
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
							Map<String, Double> avg = averages(runs);
							KPIExcelData row = new KPIExcelData();
							row.setDaysWeeks(week.label());
							row.setWorkflow(workflow);
							row.setCompletedRuns(String.valueOf(runs.size()));
							row.setPromptTokens(String.format("%.2f", avg.get(PROMPT)));
							row.setCompletionTokens(String.format("%.2f", avg.get(COMPLETION)));
							row.setTokensPerRun(String.format("%.2f", avg.get(TOTAL)));
							rows.add(row);
						});
	}

	/**
	 * Average of the token counts Slingshot reports per run, as they are (2 decimals): prompt,
	 * completion and the run's total.
	 */
	static Map<String, Double> averages(List<SlingshotTaskRun> completedRuns) {
		double prompt = 0;
		double completion = 0;
		double total = 0;
		for (SlingshotTaskRun run : completedRuns) {
			prompt += nz(run.getPromptTokens());
			completion += nz(run.getCompletionTokens());
			total += nz(run.getTotalTokens());
		}
		int n = Math.max(1, completedRuns.size());
		Map<String, Double> avg = new LinkedHashMap<>();
		avg.put(PROMPT, round(prompt / n));
		avg.put(COMPLETION, round(completion / n));
		avg.put(TOTAL, round(total / n));
		return avg;
	}
}
