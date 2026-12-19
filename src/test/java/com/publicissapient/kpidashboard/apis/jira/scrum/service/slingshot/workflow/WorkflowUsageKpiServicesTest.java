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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.publicissapient.kpidashboard.apis.forecast.ForecastingManager;
import com.publicissapient.kpidashboard.apis.jira.scrum.service.slingshot.workflow.WorkflowUsageKpiService.Context;
import com.publicissapient.kpidashboard.apis.model.KPIExcelData;
import com.publicissapient.kpidashboard.apis.model.KpiElement;
import com.publicissapient.kpidashboard.common.model.application.DataCount;
import com.publicissapient.kpidashboard.common.model.application.DataCountGroup;
import com.publicissapient.kpidashboard.common.model.application.FieldMapping;
import com.publicissapient.kpidashboard.common.model.slingshot.SlingshotTaskRun;

class WorkflowUsageKpiServicesTest {

	// Saturday; its calendar week is Mon 14-Dec-2026 to Sun 20-Dec-2026
	private static final LocalDate TODAY = LocalDate.of(2026, 12, 19);
	private static final Context CONTEXT =
			new Context(
					"Demo",
					Map.of("wf-notes", "Release Notes Writer", "wf-tests", "Test Case Generator"),
					List.of("Release Notes Writer", "Test Case Generator"),
					List.of("gpt-a", "gpt-b"));

	private final WorkflowRunsServiceImpl runsKpi = new WorkflowRunsServiceImpl();
	private final WorkflowSuccessRateServiceImpl successKpi = new WorkflowSuccessRateServiceImpl();
	private final WorkflowTokensPerRunServiceImpl tokensKpi = new WorkflowTokensPerRunServiceImpl();
	private final WorkflowAiCostServiceImpl costKpi = new WorkflowAiCostServiceImpl();
	private final WorkflowLlmModelMixServiceImpl modelKpi = new WorkflowLlmModelMixServiceImpl();

	@Test
	void weeklyBiWeeklyAndMonthlyGroupsAreBucketedFromCalendarWeeks() {
		// one run in each of the last four weeks
		List<SlingshotTaskRun> runs =
				List.of(
						run("completed", TODAY.minusDays(3)),
						run("completed", TODAY.minusDays(10)),
						run("error", TODAY.minusDays(17)),
						run("completed", TODAY.minusDays(24)));

		List<DataCountGroup> groups = runsKpi.buildGroups(TODAY, runs, CONTEXT);

		assertEquals(
				List.of("Weekly", "Bi-Weekly", "Monthly"),
				groups.stream().map(DataCountGroup::getFilter).toList());
		List<DataCount> weekly = points(groups.get(0));
		List<DataCount> biWeekly = points(groups.get(1));
		List<DataCount> monthly = points(groups.get(2));
		assertEquals(12, weekly.size());
		assertEquals(12, biWeekly.size());
		assertEquals(6, monthly.size());
		// oldest first: the newest period is last
		assertEquals(1.0, (double) weekly.get(11).getValue());
		assertEquals("14-Dec-2026 to 20-Dec-2026", weekly.get(11).getsSprintName());
		assertEquals(0.0, (double) weekly.get(0).getValue());
		assertEquals(2.0, (double) biWeekly.get(11).getValue());
		assertEquals("07-Dec-2026 to 20-Dec-2026", biWeekly.get(11).getsSprintName());
		assertEquals(4.0, (double) monthly.get(5).getValue());
	}

	@Test
	void noRunsGivesEmptyPeriodsAndNoErrors() {
		for (WorkflowUsageKpiService kpi : List.of(runsKpi, successKpi, tokensKpi, costKpi, modelKpi)) {
			List<DataCountGroup> groups = kpi.buildGroups(TODAY, List.of(), CONTEXT);
			assertEquals(3, groups.size());
		}
		DataCount point = points(runsKpi.buildGroups(TODAY, List.of(), CONTEXT).get(0)).get(11);
		assertEquals(0.0, (double) point.getValue());
		assertEquals(
				0.0,
				(double)
						points(successKpi.buildGroups(TODAY, List.of(), CONTEXT).get(0)).get(11).getValue());
	}

	@Test
	void workflowRunsCountsAllRunsAndShowsCompletedAndFailedInTheHover() {
		List<SlingshotTaskRun> runs =
				List.of(
						run("completed", TODAY),
						run("completed", TODAY),
						run("completed", TODAY),
						run("error", TODAY),
						run("running", TODAY));

		DataCount point = points(runsKpi.buildGroups(TODAY, runs, CONTEXT).get(0)).get(11);

		assertEquals(5.0, (double) point.getValue());
		assertEquals(3L, point.getHoverValue().get("Completed Runs"));
		assertEquals(1L, point.getHoverValue().get("Failed Runs"));
	}

	@Test
	void successRateIsCompletedOverFinishedRuns() {
		List<SlingshotTaskRun> runs =
				List.of(
						run("completed", TODAY),
						run("completed", TODAY),
						run("completed", TODAY),
						run("error", TODAY),
						run("running", TODAY));

		DataCount point = points(successKpi.buildGroups(TODAY, runs, CONTEXT).get(0)).get(11);

		assertEquals(75.0, (double) point.getValue());
		assertEquals("75.00", point.getHoverValue().get("Success Rate %"));
		assertEquals(1L, point.getHoverValue().get("Failed Runs"));
	}

	@Test
	void lineKpisGetForecastsOnEverySeriesAndAreaKpisDoNot() {
		ForecastingManager manager = mock(ForecastingManager.class);
		ReflectionTestUtils.setField(runsKpi, "forecastingManager", manager);
		ReflectionTestUtils.setField(successKpi, "forecastingManager", manager);
		ReflectionTestUtils.setField(costKpi, "forecastingManager", manager);

		runsKpi.addForecasts(runsKpi.buildGroups(TODAY, List.of(), CONTEXT));
		successKpi.addForecasts(successKpi.buildGroups(TODAY, List.of(), CONTEXT));
		costKpi.addForecasts(costKpi.buildGroups(TODAY, List.of(), CONTEXT));

		// Weekly, Bi-Weekly and Monthly series for each of the two line KPIs, nothing
		// for the area KPI
		verify(manager, times(3))
				.addForecastsToDataCount(any(DataCount.class), anyList(), eq("kpi229"));
		verify(manager, times(3))
				.addForecastsToDataCount(any(DataCount.class), anyList(), eq("kpi233"));
		verifyNoMoreInteractions(manager);
	}

	@Test
	void thresholdComesFromTheFieldMappingWhenSet() {
		FieldMapping fieldMapping = new FieldMapping();
		fieldMapping.setThresholdValueKPI229("30");
		fieldMapping.setThresholdValueKPI233("92.5");

		assertEquals(30.0, runsKpi.calculateThresholdValue(fieldMapping));
		assertEquals(92.5, successKpi.calculateThresholdValue(fieldMapping));
		assertNull(costKpi.calculateThresholdValue(fieldMapping));
	}

	@Test
	void noMaturityWhenNoRunHasFinished() {
		KpiElement element = new KpiElement();
		WorkflowUsageKpiService.Period week =
				new WorkflowUsageKpiService.Period("w", TODAY, List.of(run("running", TODAY)));

		successKpi.onKpiBuilt(element, List.of(week));

		assertNull(element.getOverallMaturity());
	}

	@Test
	void tokensPerRunAveragesCompletedRunsAndSplitsOutReasoning() {
		SlingshotTaskRun a = completed("wf-notes", "gpt-a", 0.01, 100, 50, 20);
		SlingshotTaskRun b = completed("wf-notes", "gpt-a", 0.01, 300, 150, 60);
		SlingshotTaskRun failed = run("error", TODAY);
		failed.setPromptTokens(9999L);

		DataCount point =
				points(tokensKpi.buildGroups(TODAY, List.of(a, b, failed), CONTEXT).get(0)).get(11);

		Map<?, ?> value = (Map<?, ?>) point.getValue();
		assertEquals(200.0, value.get("Prompt"));
		assertEquals(100.0, value.get("Completion"));
		assertEquals(40.0, value.get("Reasoning"));
		assertEquals(340.0, point.getHoverValue().get("Avg Tokens per Run"));
		assertEquals(2, point.getHoverValue().get("Completed Runs"));
	}

	@Test
	void costIsPerWorkflowRoundedToTwoDecimalsAndIgnoresFailedRuns() {
		SlingshotTaskRun a = completed("wf-notes", "gpt-a", 0.004, 10, 5, 0);
		SlingshotTaskRun b = completed("wf-notes", "gpt-a", 0.003, 10, 5, 0);
		SlingshotTaskRun failed = run("error", TODAY);
		failed.setWorkflowId("wf-tests");
		failed.setTotalCost(5.0);

		DataCount point =
				points(costKpi.buildGroups(TODAY, List.of(a, b, failed), CONTEXT).get(0)).get(11);

		Map<?, ?> value = (Map<?, ?>) point.getValue();
		assertEquals(0.01, value.get("Release Notes Writer"));
		assertEquals(0.0, value.get("Test Case Generator"));
		assertEquals(0.01, point.getHoverValue().get("Cost (USD)"));
	}

	@Test
	void modelMixCountsCompletedRunsPerModelWithShareAndCost() {
		List<SlingshotTaskRun> runs =
				List.of(
						completed("wf-notes", "gpt-a", 0.10, 1, 1, 0),
						completed("wf-notes", "gpt-a", 0.20, 1, 1, 0),
						completed("wf-tests", "gpt-a", 0.30, 1, 1, 0),
						completed("wf-tests", "gpt-b", 1.00, 1, 1, 0));

		DataCount point = points(modelKpi.buildGroups(TODAY, runs, CONTEXT).get(0)).get(11);

		Map<?, ?> value = (Map<?, ?>) point.getValue();
		assertEquals(3, value.get("gpt-a"));
		assertEquals(1, value.get("gpt-b"));
		assertEquals("75.00% | USD 0.60", point.getHoverValue().get("gpt-a"));
		assertEquals("25.00% | USD 1.00", point.getHoverValue().get("gpt-b"));
	}

	@Test
	void areaChartPointsUseIsoDatesOfThePeriodStart() {
		DataCount point = points(costKpi.buildGroups(TODAY, List.of(), CONTEXT).get(0)).get(11);
		assertTrue(point.getDate().startsWith("2026-12-14"), point.getDate());
	}

	@Test
	void exportRowsFollowTheColumnsOfEachKpi() {
		SlingshotTaskRun a = completed("wf-notes", "gpt-a", 0.10, 100, 50, 20);
		SlingshotTaskRun failed = run("error", TODAY);
		failed.setWorkflowId("wf-notes");
		WorkflowUsageKpiService.Period week =
				WorkflowUsageKpiService.weeks(TODAY, List.of(a, failed)).get(0);

		List<KPIExcelData> runsRows = new java.util.ArrayList<>();
		runsKpi.excelRows(week, CONTEXT, runsRows);
		assertEquals(1, runsRows.size());
		assertEquals("Release Notes Writer", runsRows.get(0).getWorkflow());
		assertEquals("2", runsRows.get(0).getTotalRuns());
		assertEquals("1", runsRows.get(0).getCompletedRuns());
		assertEquals("1", runsRows.get(0).getFailedRuns());

		List<KPIExcelData> rateRows = new java.util.ArrayList<>();
		successKpi.excelRows(week, CONTEXT, rateRows);
		assertEquals("50.00", rateRows.get(0).getSuccessRatePercentage());

		List<KPIExcelData> modelRows = new java.util.ArrayList<>();
		modelKpi.excelRows(week, CONTEXT, modelRows);
		assertEquals("gpt-a", modelRows.get(0).getModel());
		assertEquals("100.00", modelRows.get(0).getSharePercentage());
		assertEquals("0.10", modelRows.get(0).getCostUsd());
	}

	@SuppressWarnings("unchecked")
	private static List<DataCount> points(DataCountGroup group) {
		List<DataCount> value = (List<DataCount>) group.getValue();
		if (value.size() == 1 && value.get(0).getValue() instanceof List<?> inner) {
			return (List<DataCount>) inner;
		}
		return value;
	}

	private static SlingshotTaskRun run(String status, LocalDate day) {
		SlingshotTaskRun run = new SlingshotTaskRun();
		run.setStatus(status);
		run.setStartedAt(instant(day));
		return run;
	}

	private static SlingshotTaskRun completed(
			String workflowId, String model, double cost, long prompt, long completion, long reasoning) {
		SlingshotTaskRun run = run("completed", TODAY);
		run.setWorkflowId(workflowId);
		run.setModel(model);
		run.setTotalCost(cost);
		run.setPromptTokens(prompt);
		run.setCompletionTokens(completion + reasoning);
		run.setReasoningTokens(reasoning);
		run.setTotalTokens(prompt + completion + reasoning);
		return run;
	}

	private static Instant instant(LocalDate day) {
		return day.atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant();
	}
}
