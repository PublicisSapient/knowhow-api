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
 * Tokens per Run (kpi230): average tokens of a completed run, split into prompt, completion and
 * reasoning. Reasoning tokens are part of the model's completion tokens, so "Completion" here is
 * the completion without the reasoning part and the three add up to the run's total tokens.
 */
@Service
public class WorkflowTokensPerRunServiceImpl extends WorkflowUsageKpiService {

	private static final String PROMPT = "Prompt";
	private static final String COMPLETION = "Completion";
	private static final String REASONING = "Reasoning";

	@Override
	protected KPICode kpiCode() {
		return KPICode.WORKFLOW_TOKENS_PER_RUN;
	}

	@Override
	protected KPIExcelColumn excelColumn() {
		return KPIExcelColumn.WORKFLOW_TOKENS_PER_RUN;
	}

	@Override
	protected DataCount point(Period period, Context context) {
		List<SlingshotTaskRun> completed =
				period.runs().stream().filter(WorkflowUsageKpiService::isCompleted).toList();
		Map<String, Double> avg = averages(completed);

		Map<String, Object> value = new LinkedHashMap<>(avg);
		Map<String, Object> hover = new LinkedHashMap<>();
		hover.put("Completed Runs", completed.size());
		hover.put("Avg Tokens per Run", round(avg.values().stream().mapToDouble(d -> d).sum()));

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
							Map<String, Double> avg = averages(runs);
							KPIExcelData row = new KPIExcelData();
							row.setDaysWeeks(week.label());
							row.setWorkflow(workflow);
							row.setCompletedRuns(String.valueOf(runs.size()));
							row.setAvgPromptTokens(String.format("%.2f", avg.get(PROMPT)));
							row.setAvgCompletionTokens(String.format("%.2f", avg.get(COMPLETION)));
							row.setAvgReasoningTokens(String.format("%.2f", avg.get(REASONING)));
							row.setAvgTokensPerRun(
									String.format("%.2f", avg.values().stream().mapToDouble(d -> d).sum()));
							rows.add(row);
						});
	}

	/** Average prompt, completion (without reasoning) and reasoning tokens, 2 decimals. */
	static Map<String, Double> averages(List<SlingshotTaskRun> completedRuns) {
		double prompt = 0;
		double completion = 0;
		double reasoning = 0;
		for (SlingshotTaskRun run : completedRuns) {
			double reasoningTokens = nz(run.getReasoningTokens());
			prompt += nz(run.getPromptTokens());
			completion += Math.max(0, nz(run.getCompletionTokens()) - reasoningTokens);
			reasoning += reasoningTokens;
		}
		int n = Math.max(1, completedRuns.size());
		Map<String, Double> avg = new LinkedHashMap<>();
		avg.put(PROMPT, round(prompt / n));
		avg.put(COMPLETION, round(completion / n));
		avg.put(REASONING, round(reasoning / n));
		return avg;
	}
}
