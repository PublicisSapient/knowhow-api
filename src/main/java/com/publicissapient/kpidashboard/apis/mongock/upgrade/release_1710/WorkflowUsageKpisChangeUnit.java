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
 * Adds the six Slingshot "Workflow" usage KPIs (kpi229 - kpi234) and moves the Sandbox tab from 5
 * to 6 so Workflow sits between Quality (4) and Sandbox.
 *
 * <p>defaultOrder: runs 1, success rate 2, runs per workflow 3, tokens 4, cost 5, model mix 6. The
 * ids are not in display order: kpi233 (success rate) was split out of kpi229 and kpi234 (runs per
 * workflow) came last.
 *
 * <p>Every KPI has a project level threshold, a trend and a maturity; the line charts (runs,
 * success rate, tokens per run) also have a forecast. The maturity bands and default targets are
 * starting values, not Slingshot's: they can be changed in kpi_master and per project in Settings.
 *
 * <p>The KPIs are served through the Jenkins KPI route (kpiSource Jenkins) and shown for projects
 * that have the Slingshot tool (combinedKpiSource Slingshot).
 */
@ChangeUnit(
		id = "slingshot_workflow_usage_kpis",
		order = "17218",
		author = "knowhow",
		systemVersion = "17.1.0")
public class WorkflowUsageKpisChangeUnit {

	private static final String KPI_MASTER = "kpi_master";
	private static final String KPI_COLUMN_CONFIGS = "kpi_column_configs";
	private static final String FIELD_MAPPING_STRUCTURE = "field_mapping_structure";
	private static final String KPI_ID = "kpiId";
	private static final String FIELD_NAME = "fieldName";
	private static final String SLINGSHOT = "Slingshot";
	private static final int WORKFLOW_TAB_ORDER = 5;
	private static final int SANDBOX_TAB_ORDER = 6;
	private static final int OLD_SANDBOX_TAB_ORDER = 5;
	private static final List<String> KPI_IDS =
			List.of("kpi229", "kpi230", "kpi231", "kpi232", "kpi233", "kpi234");
	private static final List<String> THRESHOLD_FIELDS =
			List.of(
					"thresholdValueKPI229",
					"thresholdValueKPI230",
					"thresholdValueKPI231",
					"thresholdValueKPI232",
					"thresholdValueKPI233",
					"thresholdValueKPI234");

	@Execution
	public void execution(MongoTemplate mongoTemplate) {
		upsertKpi(
				mongoTemplate,
				kpi(
								"kpi229",
								"Workflow Runs",
								1,
								"line",
								"Count",
								"Count",
								"sum",
								319,
								"Number of Slingshot workflow runs started in the period, with how many of them"
										+ " completed and how many ended in error.")
						.append("showTrend", true)
						.append("thresholdValue", 25)
						.append("calculateMaturity", true)
						.append("maturityRange", Arrays.asList("-5", "5-10", "10-25", "25-50", "50-"))
						.append("forecastModel", "thetaMethod")
						.append("upperThresholdBG", "white")
						.append("lowerThresholdBG", "red"),
				Arrays.asList("Days/Weeks", "Workflow", "Completed Runs", "Error Runs", "Total Runs"));
		upsertKpi(
				mongoTemplate,
				kpi(
								"kpi230",
								"Tokens Per Run",
								4,
								"line",
								"Tokens",
								"Tokens",
								"average",
								320,
								"Average tokens Slingshot reports for a completed workflow run in the period, shown as"
										+ " reported: prompt and completion tokens (the run total is their sum). Runs that ended in error are not"
										+ " counted.")
						.append("thresholdValue", 1000)
						.append("showTrend", true)
						.append("isPositiveTrend", false)
						.append("calculateMaturity", true)
						.append(
								"maturityRange",
								Arrays.asList("-2000", "2000-1500", "1500-1000", "1000-500", "500-"))
						.append("forecastModel", "thetaMethod")
						.append("upperThresholdBG", "red")
						.append("lowerThresholdBG", "white"),
				Arrays.asList(
						"Days/Weeks",
						"Workflow",
						"Completed Runs",
						"Prompt Tokens",
						"Completion Tokens",
						"Tokens Per Run"));
		upsertKpi(
				mongoTemplate,
				kpi(
								"kpi231",
								"AI Cost",
								5,
								"stacked-column",
								"",
								"Cost",
								"sum",
								321,
								"Cost of the completed workflow runs in the period, split by workflow. It is the sum of"
										+ " the cost Slingshot reports for each run (Slingshot gives no currency).")
						.append("showTrend", true)
						.append("isPositiveTrend", false)
						.append("thresholdValue", 1)
						.append("calculateMaturity", true)
						.append("maturityRange", Arrays.asList("-5", "5-2", "2-1", "1-0.5", "0.5-"))
						.append("upperThresholdBG", "red")
						.append("lowerThresholdBG", "white"),
				Arrays.asList("Days/Weeks", "Workflow", "Completed Runs", "Cost"));
		upsertKpi(
				mongoTemplate,
				kpi(
								"kpi232",
								"LLM Model Mix",
								6,
								"stacked-area",
								"Runs",
								"Runs",
								"sum",
								322,
								"Number of completed workflow runs per LLM model in the period. The hover shows each"
										+ " model's share of the runs and their cost.")
						.append("showTrend", true)
						.append("thresholdValue", 25)
						.append("calculateMaturity", true)
						.append("maturityRange", Arrays.asList("-5", "5-10", "10-25", "25-50", "50-"))
						.append("upperThresholdBG", "white")
						.append("lowerThresholdBG", "red"),
				Arrays.asList("Days/Weeks", "Model", "Completed Runs", "Share %", "Cost"));
		upsertKpi(
				mongoTemplate,
				kpi(
								"kpi233",
								"Workflow Success Rate",
								2,
								"line",
								"%",
								"Percentage",
								"average",
								323,
								"Share of the workflow runs that have finished in the period that completed"
										+ " successfully. Success rate = completed runs / (completed runs + error"
										+ " runs).")
						.append("showTrend", true)
						.append("calculateMaturity", true)
						.append("maturityRange", Arrays.asList("-70", "70-80", "80-90", "90-95", "95-"))
						.append("thresholdValue", 90)
						.append("forecastModel", "thetaMethod")
						.append("upperThresholdBG", "white")
						.append("lowerThresholdBG", "red"),
				Arrays.asList("Days/Weeks", "Workflow", "Completed Runs", "Error Runs", "Success Rate %"));
		upsertKpi(
				mongoTemplate,
				kpi(
								"kpi234",
								"Runs Per Workflow",
								3,
								"stacked-column",
								"Runs",
								"Runs",
								"sum",
								324,
								"Number of workflow runs started in the period, per workflow. Every run counts, whatever"
										+ " its status; the hover shows how many completed and how many ended in error.")
						.append("showTrend", true)
						.append("thresholdValue", 25)
						.append("calculateMaturity", true)
						.append("maturityRange", Arrays.asList("-5", "5-10", "10-25", "25-50", "50-"))
						.append("upperThresholdBG", "white")
						.append("lowerThresholdBG", "red"),
				Arrays.asList("Days/Weeks", "Workflow", "Completed Runs", "Error Runs", "Total Runs"));
		THRESHOLD_FIELDS.forEach(field -> upsertThresholdField(mongoTemplate, field));
		setSandboxTabOrder(mongoTemplate, SANDBOX_TAB_ORDER);
	}

	private Document kpi(
			String kpiId,
			String name,
			int order,
			String chartType,
			String unit,
			String yAxisLabel,
			String aggregation,
			int groupId,
			String definition) {
		return new Document(KPI_ID, kpiId)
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
	}

	private void upsertKpi(MongoTemplate mongoTemplate, Document kpi, List<String> columns) {
		String kpiId = kpi.getString(KPI_ID);
		replace(mongoTemplate, KPI_MASTER, new Document(KPI_ID, kpiId), kpi);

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
				new Document(KPI_ID, kpiId),
				new Document("basicProjectConfigId", null)
						.append(KPI_ID, kpiId)
						.append("kpiColumnDetails", columnDetails));
	}

	/** The "Target KPI Value" field of the Project Level Threshold section, like kpi213. */
	private void upsertThresholdField(MongoTemplate mongoTemplate, String fieldName) {
		replace(
				mongoTemplate,
				FIELD_MAPPING_STRUCTURE,
				new Document(FIELD_NAME, fieldName),
				new Document(FIELD_NAME, fieldName)
						.append("fieldLabel", "Target KPI Value")
						.append("fieldType", "number")
						.append("processorCommon", false)
						.append("fieldDisplayOrder", 1)
						.append("sectionOrder", 6)
						.append("section", "Project Level Threshold")
						.append(
								"tooltip",
								new Document(
										"definition",
										"Target KPI value denotes the bare minimum a project should maintain for a KPI."
												+ " User should just input the number and the unit like percentage, hours"
												+ " will automatically be considered. If the threshold is empty, then a"
												+ " common target KPI line will be shown"))
						.append("mandatory", false)
						.append("nodeSpecific", false));
	}

	private void replace(
			MongoTemplate mongoTemplate, String collection, Document filter, Document doc) {
		mongoTemplate
				.getCollection(collection)
				.replaceOne(filter, doc, new ReplaceOptions().upsert(true));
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
		mongoTemplate
				.getCollection(FIELD_MAPPING_STRUCTURE)
				.deleteMany(new Document(FIELD_NAME, new Document("$in", THRESHOLD_FIELDS)));
		setSandboxTabOrder(mongoTemplate, OLD_SANDBOX_TAB_ORDER);
	}
}
