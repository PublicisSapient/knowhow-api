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

package com.publicissapient.kpidashboard.apis.mongock.upgrade.release_1710;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;

import com.mongodb.client.model.ReplaceOptions;

import io.mongock.api.annotations.ChangeUnit;
import io.mongock.api.annotations.Execution;
import io.mongock.api.annotations.RollbackExecution;

/**
 * Adds the four Slingshot "Workflow" usage KPIs (kpi229 - kpi232) and moves the Sandbox tab from 5
 * to 6 so Workflow sits between Quality (4) and Sandbox.
 *
 * <p>defaultOrder follows the position in the Slingshot metrics deck (runs 1, runs per workflow 2,
 * success rate 3, tokens 4, cost 5, model mix 6), so the KPIs still to come slot in without
 * renumbering. kpi229 already carries the success rate, so 2 and 3 stay free.
 *
 * <p>The KPIs are served through the Jenkins KPI route (kpiSource Jenkins) and are shown for
 * projects that have the Slingshot tool (combinedKpiSource Slingshot).
 */
@ChangeUnit(
		id = "slingshot_workflow_usage_kpis",
		order = "17218",
		author = "knowhow",
		systemVersion = "17.1.0")
public class WorkflowUsageKpisChangeUnit {

	private static final String KPI_MASTER = "kpi_master";
	private static final String KPI_COLUMN_CONFIGS = "kpi_column_configs";
	private static final String KPI_ID = "kpiId";
	private static final String SLINGSHOT = "Slingshot";
	private static final int WORKFLOW_TAB_ORDER = 5;
	private static final int SANDBOX_TAB_ORDER = 6;
	private static final int OLD_SANDBOX_TAB_ORDER = 5;
	private static final List<String> KPI_IDS = List.of("kpi229", "kpi230", "kpi231", "kpi232");

	@Execution
	public void execution(MongoTemplate mongoTemplate) {
		upsertKpi(
				mongoTemplate,
				"kpi229",
				"Workflow Runs & Success Rate",
				1,
				"grouped_column_plus_line",
				"",
				"Count",
				"sum",
				319,
				"Number of Slingshot workflow runs started in the period (columns) and the share of"
						+ " finished runs that completed (line). Success rate = completed runs / (completed"
						+ " + failed runs).",
				Arrays.asList(
						"Days/Weeks",
						"Workflow",
						"Total Runs",
						"Completed Runs",
						"Failed Runs",
						"Success Rate %"));
		upsertKpi(
				mongoTemplate,
				"kpi230",
				"Tokens per Run",
				4,
				"stacked-area",
				"Tokens",
				"Tokens",
				"average",
				320,
				"Average tokens used by a completed workflow run in the period, split into prompt,"
						+ " completion and reasoning tokens. Failed runs carry no usage and are not counted.",
				Arrays.asList(
						"Days/Weeks",
						"Workflow",
						"Completed Runs",
						"Avg Prompt Tokens",
						"Avg Completion Tokens",
						"Avg Reasoning Tokens",
						"Avg Tokens per Run"));
		upsertKpi(
				mongoTemplate,
				"kpi231",
				"AI Cost",
				5,
				"stacked-area",
				"USD",
				"Cost (USD)",
				"sum",
				321,
				"Cost in USD of the completed workflow runs in the period, split by workflow. It is the"
						+ " sum of the model cost Slingshot reports for each run.",
				Arrays.asList("Days/Weeks", "Workflow", "Completed Runs", "Cost (USD)"));
		upsertKpi(
				mongoTemplate,
				"kpi232",
				"LLM Model Mix",
				6,
				"stacked-area",
				"Runs",
				"Runs",
				"sum",
				322,
				"Number of completed workflow runs per LLM model in the period. The hover shows each"
						+ " model's share of the runs and its cost in USD.",
				Arrays.asList("Days/Weeks", "Model", "Completed Runs", "Share %", "Cost (USD)"));
		setSandboxTabOrder(mongoTemplate, SANDBOX_TAB_ORDER);
	}

	private void upsertKpi(
			MongoTemplate mongoTemplate,
			String kpiId,
			String name,
			int order,
			String chartType,
			String unit,
			String yAxisLabel,
			String aggregation,
			int groupId,
			String definition,
			List<String> columns) {
		Document kpi =
				new Document(KPI_ID, kpiId)
						.append("kpiName", name)
						.append("isDeleted", "False")
						.append("defaultOrder", order)
						.append("kpiCategory", SLINGSHOT)
						.append("kpiSubCategory", "Workflow")
						.append("kpiUnit", unit)
						.append("chartType", chartType)
						.append("xAxisLabel", "Weeks")
						.append("yAxisLabel", yAxisLabel)
						.append("showTrend", false)
						.append("isPositiveTrend", true)
						.append("calculateMaturity", false)
						.append("hideOverallFilter", true)
						.append("kpiSource", "Jenkins")
						.append("kanban", false)
						.append("groupId", groupId)
						.append("kpiInfo", new Document("definition", definition))
						.append("kpiFilter", "dropDown")
						.append("aggregationCriteria", aggregation)
						.append("isAdditionalFilterSupport", false)
						.append("combinedKpiSource", SLINGSHOT)
						.append("kpiSubCategoryOrder", WORKFLOW_TAB_ORDER);
		if ("grouped_column_plus_line".equals(chartType)) {
			kpi.append("barLegend", "Runs")
					.append("lineLegend", "Success Rate %")
					.append("upperThresholdBG", "white")
					.append("lowerThresholdBG", "red");
		}
		replace(mongoTemplate, KPI_MASTER, kpiId, kpi);

		List<Document> columnDetails = new ArrayList<>();
		for (int i = 0; i < columns.size(); i++) {
			columnDetails.add(
					new Document("columnName", columns.get(i))
							.append("order", i + 1)
							.append("isShown", true)
							.append("isDefault", true));
		}
		replace(
				mongoTemplate,
				KPI_COLUMN_CONFIGS,
				kpiId,
				new Document("basicProjectConfigId", null)
						.append(KPI_ID, kpiId)
						.append("kpiColumnDetails", columnDetails));
	}

	private void replace(MongoTemplate mongoTemplate, String collection, String kpiId, Document doc) {
		mongoTemplate
				.getCollection(collection)
				.replaceOne(new Document(KPI_ID, kpiId), doc, new ReplaceOptions().upsert(true));
	}

	private void setSandboxTabOrder(MongoTemplate mongoTemplate, int order) {
		mongoTemplate
				.getCollection(KPI_MASTER)
				.updateMany(
						new Document("kpiCategory", SLINGSHOT).append("kpiSubCategory", "Sandbox"),
						new Document("$set", new Document("kpiSubCategoryOrder", order)));
	}

	@RollbackExecution
	public void rollback(MongoTemplate mongoTemplate) {
		Document ids = new Document(KPI_ID, new Document("$in", KPI_IDS));
		mongoTemplate.getCollection(KPI_MASTER).deleteMany(ids);
		mongoTemplate.getCollection(KPI_COLUMN_CONFIGS).deleteMany(ids);
		setSandboxTabOrder(mongoTemplate, OLD_SANDBOX_TAB_ORDER);
	}
}
