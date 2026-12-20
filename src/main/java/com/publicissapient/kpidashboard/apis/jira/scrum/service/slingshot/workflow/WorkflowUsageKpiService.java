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

import static com.publicissapient.kpidashboard.common.constant.CommonConstant.HIERARCHY_LEVEL_ID_PROJECT;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;

import com.publicissapient.kpidashboard.apis.appsetting.service.ConfigHelperService;
import com.publicissapient.kpidashboard.apis.enums.KPICode;
import com.publicissapient.kpidashboard.apis.enums.KPIExcelColumn;
import com.publicissapient.kpidashboard.apis.enums.KPISource;
import com.publicissapient.kpidashboard.apis.errors.ApplicationException;
import com.publicissapient.kpidashboard.apis.forecast.ForecastingManager;
import com.publicissapient.kpidashboard.apis.jenkins.service.JenkinsKPIService;
import com.publicissapient.kpidashboard.apis.model.KPIExcelData;
import com.publicissapient.kpidashboard.apis.model.KpiElement;
import com.publicissapient.kpidashboard.apis.model.KpiRequest;
import com.publicissapient.kpidashboard.apis.model.Node;
import com.publicissapient.kpidashboard.apis.model.TreeAggregatorDetail;
import com.publicissapient.kpidashboard.common.model.application.DataCount;
import com.publicissapient.kpidashboard.common.model.application.DataCountGroup;
import com.publicissapient.kpidashboard.common.model.application.FieldMapping;
import com.publicissapient.kpidashboard.common.model.slingshot.SlingshotTaskRun;
import com.publicissapient.kpidashboard.common.model.slingshot.SlingshotWorkflow;
import com.publicissapient.kpidashboard.common.repository.slingshot.SlingshotTaskRunRepository;
import com.publicissapient.kpidashboard.common.repository.slingshot.SlingshotWorkflowRepository;
import com.publicissapient.kpidashboard.common.util.DateUtil;

/**
 * Shared base of the Slingshot "Workflow" usage KPIs (kpi229 - kpi234). They read the runs the
 * Slingshot processor stores and are served through the Jenkins KPI route like the other
 * Mongo-backed Slingshot KPIs (kpiSource Jenkins, combinedKpiSource Slingshot).
 *
 * <p>This class does the calendar bucketing once: Weekly (last 12 weeks), Bi-Weekly (12 x 2 weeks)
 * and Monthly (6 x 4 weeks), exactly like the Defect Escape Rate KPI. A KPI only says how one
 * period becomes a chart point and which export rows it has.
 */
public abstract class WorkflowUsageKpiService
		extends JenkinsKPIService<Double, List<Object>, Map<String, List<Object>>> {

	protected static final String WEEKLY = "Weekly";
	protected static final String BI_WEEKLY = "Bi-Weekly";
	protected static final String MONTHLY = "Monthly";
	protected static final String COMPLETED = "completed";
	protected static final String UNKNOWN_MODEL = "Unknown model";
	protected static final String UNKNOWN_WORKFLOW = "Unknown workflow";

	private static final String RUNS = "runs";
	private static final String WORKFLOWS = "workflows";
	private static final int INPUT_WEEKS = 55;
	private static final int WEEKLY_PERIODS = 12;
	private static final int BI_WEEKLY_INPUT_WEEKS = 24;
	private static final int MONTHLY_PERIODS = 6;
	private static final DateTimeFormatter LABEL_FORMAT =
			DateTimeFormatter.ofPattern("dd-MMM-yyyy", Locale.ENGLISH);

	@Autowired private SlingshotTaskRunRepository taskRunRepository;
	@Autowired private SlingshotWorkflowRepository workflowRepository;
	@Autowired private ConfigHelperService configHelper;

	@Autowired(required = false)
	private ForecastingManager forecastingManager;

	/** The runs that started in one calendar period (a week, two weeks or four weeks). */
	protected record Period(String label, LocalDate start, List<SlingshotTaskRun> runs) {}

	/** What every KPI needs besides the period: names and the series seen in the whole window. */
	protected record Context(
			String projectName,
			Map<String, String> workflowNames,
			List<String> workflowSeries,
			List<String> modelSeries,
			List<String> startedWorkflowSeries) {}

	protected abstract KPICode kpiCode();

	protected abstract KPIExcelColumn excelColumn();

	/** One chart point (or one bar plus line point) for the period. */
	protected abstract DataCount point(Period period, Context context);

	/** The export rows of one week. */
	protected abstract void excelRows(Period week, Context context, List<KPIExcelData> rows);

	/**
	 * True when the chart wants one series per project (columns plus line), false for area charts.
	 */
	protected boolean wrapByProject() {
		return false;
	}

	/** True for the line KPIs: their Weekly / Bi-Weekly / Monthly series get forecast points. */
	protected boolean forecast() {
		return false;
	}

	/**
	 * The value the maturity of a series is taken from (null when the KPI has no maturity or nothing
	 * has finished in the periods).
	 */
	protected String maturityValue(List<Period> periods, int weeksPerPeriod) {
		return null;
	}

	/** The maturity level (1-5) of a value from the kpi_master bands, or null when there are none. */
	protected String maturityLevel(String value) {
		if (value == null || configHelper == null) {
			return null;
		}
		String kpiId = kpiCode().getKpiId();
		List<String> range = configHelper.calculateMaturity().get(kpiId);
		return range == null ? null : calculateMaturity(range, kpiId, value);
	}

	/** Called with the latest 12 weeks (oldest first) once the chart data is built. */
	protected void onKpiBuilt(KpiElement kpiElement, List<Period> weeks) {
		// nothing by default
	}

	@Override
	public String getQualifierType() {
		return kpiCode().name();
	}

	@Override
	public KpiElement getKpiData(
			KpiRequest kpiRequest, KpiElement kpiElement, TreeAggregatorDetail treeAggregatorDetail)
			throws ApplicationException {
		Node projectNode =
				treeAggregatorDetail.getMapOfListOfProjectNodes().get(HIERARCHY_LEVEL_ID_PROJECT).get(0);
		Map<String, List<Object>> data =
				fetchKPIDataFromDb(List.of(projectNode), null, null, kpiRequest);
		List<SlingshotTaskRun> runs =
				data.get(RUNS).stream().map(SlingshotTaskRun.class::cast).toList();
		Map<String, String> workflowNames = new HashMap<>();
		data.get(WORKFLOWS).stream()
				.map(SlingshotWorkflow.class::cast)
				.forEach(w -> workflowNames.put(w.getWorkflowId(), w.getName()));

		Context context =
				new Context(
						projectNode.getProjectFilter().getName(),
						workflowNames,
						series(runs, r -> workflowName(r, workflowNames)),
						series(runs, WorkflowUsageKpiService::modelName),
						startedSeries(runs, r -> workflowName(r, workflowNames)));
		LocalDate today = LocalDate.now();
		List<DataCountGroup> groups = buildGroups(today, runs, context);
		addForecasts(groups);
		kpiElement.setTrendValueList(groups);
		setThreshold(kpiElement, projectNode);
		onKpiBuilt(kpiElement, oldestFirst(weeks(today, runs).subList(0, WEEKLY_PERIODS)));
		if (kpiRequest
				.getRequestTrackerId()
				.toLowerCase()
				.contains(KPISource.EXCEL.name().toLowerCase())) {
			List<KPIExcelData> rows = new ArrayList<>();
			weeks(today, runs).stream()
					.limit(WEEKLY_PERIODS)
					.sorted((a, b) -> a.start().compareTo(b.start()))
					.forEach(week -> excelRows(week, context, rows));
			kpiElement.setExcelData(rows);
			kpiElement.setExcelColumns(excelColumn().getColumns());
		}
		return kpiElement;
	}

	@Override
	public Map<String, List<Object>> fetchKPIDataFromDb(
			List<Node> leafNodeList, String startDate, String endDate, KpiRequest kpiRequest) {
		ObjectId projectId = leafNodeList.get(0).getProjectFilter().getBasicProjectConfigId();
		Instant from =
				anchor(LocalDate.now())
						.minusWeeks(INPUT_WEEKS)
						.atStartOfDay(ZoneId.systemDefault())
						.toInstant();
		Map<String, List<Object>> data = new HashMap<>();
		data.put(
				RUNS,
				new ArrayList<>(
						taskRunRepository.findByBasicProjectConfigIdAndStartedAtGreaterThanEqual(
								projectId, from)));
		data.put(WORKFLOWS, new ArrayList<>(workflowRepository.findByBasicProjectConfigId(projectId)));
		return data;
	}

	@Override
	public Double calculateKPIMetrics(Map<String, List<Object>> data) {
		return 0.0;
	}

	/** Weekly, Bi-Weekly and Monthly groups, the same filter options as the neighbouring KPIs. */
	List<DataCountGroup> buildGroups(LocalDate today, List<SlingshotTaskRun> runs, Context context) {
		List<Period> weeks = weeks(today, runs);
		List<DataCountGroup> groups = new ArrayList<>();
		groups.add(group(WEEKLY, oldestFirst(weeks.subList(0, WEEKLY_PERIODS)), context));
		groups.add(
				group(BI_WEEKLY, oldestFirst(merge(weeks.subList(0, BI_WEEKLY_INPUT_WEEKS), 2)), context));
		groups.add(group(MONTHLY, oldestFirst(merge(weeks, 4).subList(0, MONTHLY_PERIODS)), context));
		return groups;
	}

	/** Adds forecast points to every series of every group, like Defect Escape Rate does. */
	void addForecasts(List<DataCountGroup> groups) {
		if (!forecast() || forecastingManager == null) {
			return;
		}
		String kpiId = kpiCode().getKpiId();
		for (DataCountGroup group : groups) {
			for (DataCount series : group.getValue()) {
				if (series.getValue() instanceof List<?> points) {
					forecastingManager.addForecastsToDataCount(
							series,
							points.stream()
									.filter(DataCount.class::isInstance)
									.map(DataCount.class::cast)
									.toList(),
							kpiId);
				}
			}
		}
	}

	/** Project level threshold from the field mapping, or the kpi_master default when empty. */
	private void setThreshold(KpiElement kpiElement, Node projectNode) {
		FieldMapping fieldMapping =
				configHelper.getFieldMapping(projectNode.getProjectFilter().getBasicProjectConfigId());
		Double threshold =
				calculateThresholdValue(fieldMapping == null ? new FieldMapping() : fieldMapping);
		if (threshold != null) {
			kpiElement.setThresholdValue(threshold);
		}
	}

	/** Calendar weeks one period of a group covers (Weekly 1, Bi-Weekly 2, Monthly 4). */
	private static int weeksPerPeriod(String filter) {
		return BI_WEEKLY.equals(filter) ? 2 : MONTHLY.equals(filter) ? 4 : 1;
	}

	private DataCountGroup group(String filter, List<Period> periods, Context context) {
		List<DataCount> points = periods.stream().map(p -> point(p, context)).toList();
		DataCountGroup group = new DataCountGroup();
		group.setFilter(filter);
		String maturityValue = maturityValue(periods, weeksPerPeriod(filter));
		String maturity = maturityLevel(maturityValue);
		if (wrapByProject()) {
			DataCount wrapper = new DataCount();
			wrapper.setData(context.projectName());
			wrapper.setValue(points);
			// the footer of the card reads the maturity from the series, not from the card
			setMaturity(wrapper, maturity, maturityValue);
			group.setValue(List.of(wrapper));
		} else {
			// stacked charts have no series to hold it: every period of the list carries it
			points.forEach(p -> setMaturity(p, maturity, maturityValue));
			group.setValue(points);
		}
		return group;
	}

	private static void setMaturity(DataCount dataCount, String maturity, String maturityValue) {
		if (maturity != null) {
			dataCount.setMaturity(maturity);
			dataCount.setMaturityValue(maturityValue);
		}
	}

	/** Runs per calendar week over the periods, 2 decimals (null when there are no periods). */
	protected static String perWeek(long count, List<Period> periods, int weeksPerPeriod) {
		return periods.isEmpty()
				? null
				: String.valueOf(round((double) count / (periods.size() * weeksPerPeriod)));
	}

	/** The last 55 calendar weeks (Monday to Sunday), most recent first, like Defect Escape Rate. */
	static List<Period> weeks(LocalDate today, List<SlingshotTaskRun> runs) {
		LocalDate anchor = anchor(today);
		List<List<SlingshotTaskRun>> buckets = new ArrayList<>();
		for (int i = 0; i < INPUT_WEEKS; i++) {
			buckets.add(new ArrayList<>());
		}
		for (SlingshotTaskRun run : runs) {
			if (run.getStartedAt() == null) {
				continue;
			}
			LocalDate day = run.getStartedAt().atZone(ZoneId.systemDefault()).toLocalDate();
			long daysFromAnchor = anchor.toEpochDay() - day.toEpochDay();
			if (daysFromAnchor >= 0 && daysFromAnchor / 7 < INPUT_WEEKS) {
				buckets.get((int) (daysFromAnchor / 7)).add(run);
			}
		}
		List<Period> weeks = new ArrayList<>();
		for (int i = 0; i < INPUT_WEEKS; i++) {
			LocalDate end = anchor.minusDays(7L * i);
			LocalDate start = end.minusDays(6);
			weeks.add(new Period(label(start, end), start, buckets.get(i)));
		}
		return weeks;
	}

	/** Joins {@code size} consecutive weeks (most recent first) into one period. */
	static List<Period> merge(List<Period> weeks, int size) {
		List<Period> merged = new ArrayList<>();
		for (int i = 0; i < weeks.size(); i += size) {
			List<Period> part = weeks.subList(i, Math.min(i + size, weeks.size()));
			Period oldest = part.get(part.size() - 1);
			List<SlingshotTaskRun> runs = new ArrayList<>();
			part.forEach(p -> runs.addAll(p.runs()));
			String label =
					oldest.label().split(" to ")[0] + " to " + part.get(0).label().split(" to ")[1];
			merged.add(new Period(label, oldest.start(), runs));
		}
		return merged;
	}

	static LocalDate anchor(LocalDate today) {
		return today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
	}

	private static List<Period> oldestFirst(List<Period> mostRecentFirst) {
		List<Period> copy = new ArrayList<>(mostRecentFirst);
		Collections.reverse(copy);
		return copy;
	}

	private static String label(LocalDate start, LocalDate end) {
		return start.format(LABEL_FORMAT) + " to " + end.format(LABEL_FORMAT);
	}

	/** The x position of an area-chart point: the Monday the period starts on, as an ISO date. */
	protected static String isoDate(Period period) {
		return DateUtil.tranformUTCLocalTimeToZFormat(
				LocalDateTime.parse(period.start() + DateUtil.ZERO_TIME_FORMAT));
	}

	protected static String workflowName(SlingshotTaskRun run, Map<String, String> workflowNames) {
		String name = run.getWorkflowId() == null ? null : workflowNames.get(run.getWorkflowId());
		if (name != null) {
			return name;
		}
		return run.getWorkflowId() == null ? UNKNOWN_WORKFLOW : run.getWorkflowId();
	}

	protected static String modelName(SlingshotTaskRun run) {
		return run.getModel() == null || run.getModel().isBlank() ? UNKNOWN_MODEL : run.getModel();
	}

	protected static boolean isCompleted(SlingshotTaskRun run) {
		return COMPLETED.equalsIgnoreCase(run.getStatus());
	}

	protected static boolean isError(SlingshotTaskRun run) {
		return "error".equalsIgnoreCase(run.getStatus());
	}

	protected static double round(double value) {
		return Math.round(value * 100.0) / 100.0;
	}

	/** Completed / (completed + failed) in percent, 2 decimals; 0 when nothing has finished. */
	protected static double successRate(long completed, long failed) {
		long finished = completed + failed;
		return finished == 0 ? 0.0 : round(100.0 * completed / finished);
	}

	protected static double nz(Number value) {
		return value == null ? 0.0 : value.doubleValue();
	}

	/** Sorted names seen on any started run (whatever its status) in the whole window. */
	private static List<String> startedSeries(
			List<SlingshotTaskRun> runs, java.util.function.Function<SlingshotTaskRun, String> name) {
		TreeSet<String> names = new TreeSet<>();
		runs.forEach(r -> names.add(name.apply(r)));
		return new ArrayList<>(names);
	}

	/** Sorted names seen on completed runs in the whole window, so area-chart series stay stable. */
	private static List<String> series(
			List<SlingshotTaskRun> runs, java.util.function.Function<SlingshotTaskRun, String> name) {
		TreeSet<String> names = new TreeSet<>();
		runs.stream()
				.filter(WorkflowUsageKpiService::isCompleted)
				.forEach(r -> names.add(name.apply(r)));
		return new ArrayList<>(names);
	}
}
