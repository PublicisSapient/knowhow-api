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

package com.publicissapient.kpidashboard.apis.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Represents the Excel Data for KPIs */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class KPIExcelData {

	@JsonProperty("Sprint Name")
	private String sprintName;

	@JsonProperty("Sprint Rating")
	private Integer sprintRating;

	@JsonProperty("User Name")
	private String userName;

	@JsonProperty("Original Time Estimate (in hours)")
	private String originalTimeEstimate;

	@JsonProperty("Time Spent (in hours)")
	private String totalTimeSpent;

	@JsonProperty("Closed")
	private String closedStatus;

	@JsonProperty("Project Name")
	private String projectName;

	@JsonProperty("Issue Type")
	private String issueType;

	@JsonProperty("Resolution Time")
	private String resolutionTime;

	@JsonProperty("Story ID")
	private Map<String, String> storyId;

	@JsonProperty("Issue ID")
	private Map<String, String> issueID;

	@JsonProperty("Issue Description")
	private String issueDesc;

	@JsonProperty("Story Description")
	private String storyDesc;

	@JsonProperty("Story Points")
	private String storyPoints;

	@JsonProperty("Intake to DOR")
	private String intakeToDOR;

	@JsonProperty("DOR to DOD")
	private String dorToDod;

	@JsonProperty("DOD to Live")
	private String dodToLive;

	@JsonProperty("DOR Date")
	private String dorDate;

	@JsonProperty("DOD Date")
	private String dodDate;

	@JsonProperty("Open to Triage(In Days)")
	private String openToTriage;

	@JsonProperty("Triage to Complete (In Days)")
	private String triageToComplete;

	@JsonProperty("Complete TO Live (In Days)")
	private String completeToLive;

	@JsonProperty("Lead Time (In Days)")
	private String leadTime;

	@JsonProperty("Linked Defects")
	private Map<String, String> linkedDefects;

	@JsonProperty("First Time Pass")
	private String firstTimePass;

	@JsonProperty("Escaped Defect")
	private String escapedDefect;

	@JsonProperty("Defect Removed")
	private String removedDefect;

	@JsonProperty("Defect Rejected")
	private String rejectedDefect;

	@JsonProperty("Open Defect")
	private String openDefect;

	@JsonProperty("Priority")
	private String priority;

	@JsonProperty("Root Cause")
	private List<String> rootCause;

	@JsonProperty("Resolved Status")
	private String resolvedStatus;

	@JsonProperty("Defect Description")
	private String defectDesc;

	@JsonProperty("Description")
	private String description;

	@JsonProperty("Defect Priority")
	private String defectPriority;

	@JsonProperty("Defect ID")
	private Map<String, String> defectId;

	@JsonProperty("Created Defect ID")
	private Map<String, String> createdDefectId;

	@JsonProperty("Test Case ID")
	private String testCaseId;

	@JsonProperty("Automated")
	private String automated;

	@JsonProperty("Manual")
	private String manual;

	@JsonProperty("Test Case Type")
	private String testCaseType;

	@JsonProperty("Execution Time")
	private String executionTime;

	@JsonProperty("Project")
	private String project;

	@JsonProperty("Job Name / Pipeline Name")
	private String jobName;

	@JsonProperty("Unit Coverage")
	private String unitCoverage;

	@JsonProperty("Tech Debt (in days)")
	private String techDebt;

	@JsonProperty("Violation Type")
	private String sonarViolationType;

	@JsonProperty("Violation Severity")
	private String sonarViolationSeverity;

	@JsonProperty("Code Quality")
	private String codeQuality;

	@JsonProperty("Weeks")
	private String weeks;

	@JsonProperty("Week")
	private String weekRange;

	@JsonProperty("Linked Story ID")
	private Map<String, String> linkedStory;

	@JsonProperty("Total Build Count")
	private String buildCount;

	@JsonProperty("Total Build Failure Count")
	private String buildFailureCount;

	@JsonProperty("Build Failure Percentage")
	private String buildFailurePercentage;

	@JsonProperty("Total Test")
	private String totalTest;

	@JsonProperty("Executed Test")
	private String executedTest;

	@JsonProperty("Execution %")
	private String executionPercentage;

	@JsonProperty("Passed Test")
	private String passedTest;

	@JsonProperty("Passed %")
	private String passedPercentage;

	@JsonProperty("Epic ID")
	private Map<String, String> epicID;

	@JsonProperty("Cost of Delay")
	private Double costOfDelay;

	@JsonProperty("Epic Name")
	private String epicName;

	@JsonProperty("Epic End Date")
	private String epicEndDate;

	@JsonProperty("Release Name")
	private String releaseName;

	@JsonProperty("Release Description")
	private String releaseDesc;

	@JsonProperty("Release End Date")
	private String releaseEndDate;

	@JsonProperty("Date")
	private String date;

	@JsonProperty("Environment")
	private String deploymentEnvironment;

	@JsonProperty("Month")
	private String month;

	@JsonProperty("Defects Without Story Link")
	private Map<String, String> defectWithoutStoryLink;

	@JsonProperty("Linked to Story")
	private String isTestLinkedToStory;

	@JsonProperty("Status")
	private String status;

	@JsonProperty("Issue Status")
	private String issueStatus;

	@JsonProperty("Defect Status")
	private String defectStatus;

	@JsonProperty("Execution Date")
	private String executionDate;

	@JsonProperty("Ticket Issue ID")
	private Map<String, String> ticketIssue;

	@JsonProperty("Closed Ticket Issue ID")
	private Map<String, String> closedTicket;

	@JsonProperty("Start Time")
	private String startTime;

	@JsonProperty("End Time")
	private String endTime;

	@JsonProperty("Duration")
	private String duration;

	@JsonProperty("Build Status")
	private String buildStatus;

	@JsonProperty("Started By")
	private String startedBy;

	@JsonProperty("Build Url")
	private Map<String, String> buildUrl;

	@JsonProperty("Repo")
	private String repo;

	@JsonProperty("Branch")
	private String branch;

	@JsonProperty("Mean Time To Merge (In Hours)")
	private String meanTimetoMerge;

	@JsonProperty("Day")
	private String days;

	@JsonProperty("No Of Commit")
	private String numberOfCommit;

	@JsonProperty("No of Merge")
	private String numberOfMerge;

	@JsonProperty("No. of PR")
	private String numberOfPr;

	@JsonProperty("Created Date")
	private String createdDate;

	@JsonProperty("Created Time")
	private String createdDateTime;

	@JsonProperty("Live Date")
	private String liveDate;

	@JsonProperty("Updated Date")
	private String updatedDate;

	@JsonProperty("Closed Ticket Issue Type")
	private String closedTicketIssueType;

	@JsonProperty("Day/Week/Month")
	private String dayWeekMonth;

	@JsonProperty("Issue Priority")
	private String issuePriority;

	@JsonProperty("Size (In Story Points)")
	private String sizeInStoryPoints;

	@JsonProperty("Start Date")
	private String startDate;

	@JsonProperty("Sprint Start Date")
	private String sprintStartDate;

	@JsonProperty("End Date")
	private String endDate;

	@JsonProperty("Estimated Capacity (in hours)")
	private String estimatedCapacity;

	@JsonProperty("Linked Defects to Story")
	private Map<String, String> linkedDefectsStory;

	@JsonProperty("Size(story point/hours)")
	private String storyPoint;

	@JsonProperty("Planned Completion Date (Due Date)")
	private String dueDate;

	@JsonProperty("Remaining Estimate")
	private String remainingEstimateMinutes;

	@JsonProperty("Potential Delay(in days)")
	private String potentialDelay;

	@JsonProperty("Predicted Completion Date")
	private String predictedCompletionDate;

	@JsonProperty("Actual Completion Date")
	private String actualCompletionDate;

	@JsonProperty("Assignee")
	private String assignee;

	@JsonProperty("Defect added after Sprint Start")
	private String defectAddedAfterSprintStart;

	@JsonProperty("Change Date")
	private String changeDate;

	@JsonProperty("Created during Iteration")
	private String createdDuringIteration;

	@JsonProperty("Count")
	private Map<String, String> count;

	@JsonProperty("Scope")
	private String scopeValue;

	@JsonProperty("PI Name")
	private String piName;

	@JsonProperty("Planned Value")
	private String plannedValue;

	@JsonProperty("Achieved Value")
	private String achievedValue;

	@JsonProperty("Scope Change Date")
	private String scopeChangeDate;

	@JsonProperty("Scope Change (Added/Removed)")
	private String scopeChange;

	@JsonProperty("Epic Status")
	private String epicStatus;

	@JsonProperty("Completion Date")
	private String completionDate;

	@JsonProperty("Completion Time")
	private String completionDateTime;

	@JsonProperty("Merge Date")
	private String mergeDate;

	@JsonProperty("Change Release Time [B]")
	private String releaseDate;

	@JsonProperty("Merge Request Id")
	private String mergeRequestId;

	@JsonProperty("Pickup Time (In Hours)")
	private String pickupTime;

	@JsonProperty("PR Size (No. of lines)")
	private String prSize;

	@JsonProperty("Days/Weeks")
	private String daysWeeks;

	@JsonProperty("Workflow")
	private String workflow;

	@JsonProperty("Total Runs")
	private String totalRuns;

	@JsonProperty("Completed Runs")
	private String completedRuns;

	@JsonProperty("Failed Runs")
	private String failedRuns;

	@JsonProperty("Success Rate %")
	private String successRatePercentage;

	@JsonProperty("Avg Prompt Tokens")
	private String avgPromptTokens;

	@JsonProperty("Avg Completion Tokens")
	private String avgCompletionTokens;

	@JsonProperty("Avg Reasoning Tokens")
	private String avgReasoningTokens;

	@JsonProperty("Avg Tokens per Run")
	private String avgTokensPerRun;

	@JsonProperty("Cost (USD)")
	private String costUsd;

	@JsonProperty("Model")
	private String model;

	@JsonProperty("Share %")
	private String sharePercentage;

	@JsonProperty("Suite Name")
	private String suiteName;

	@JsonProperty("Builds in Week")
	private String buildsInWeek;

	@JsonProperty("Avg Tests/Build")
	private String avgTestsPerBuild;

	@JsonProperty("Avg Passed")
	private String avgPassedTests;

	@JsonProperty("Avg Failed")
	private String avgFailedTests;

	@JsonProperty("Avg Skipped")
	private String avgSkippedTests;

	@JsonProperty("Pass Rate %")
	private String passRatePercentage;

	@JsonProperty("Total Builds")
	private String totalBuilds;

	@JsonProperty("Avg Duration (Hours)")
	private String avgDuration;

	@JsonProperty("Successful Builds")
	private String successfulBuilds;

	@JsonProperty("Failed Builds")
	private String failedBuilds;

	@JsonProperty("Builds Skipped")
	private String buildsSkipped;

	@JsonProperty("PRs in Window")
	private String prsInWindow;

	@JsonProperty("Passing Runs")
	private String passingRuns;

	@JsonProperty("Failing Runs")
	private String failingRuns;

	@JsonProperty("Flaky")
	private String flaky;

	@JsonProperty("Flaky Rate %")
	private String flakyRate;

	@JsonProperty("Build Success Rate %")
	private String buildSuccessRate;

	@JsonProperty("Change Failure Rate %")
	private String changeFailureRate;

	@JsonProperty("Time to Recover (In Hours)")
	private String timeToRecover;

	@JsonProperty("Wait Time")
	private String waitTime;

	@JsonProperty("Total Time")
	private String totalTime;

	@JsonProperty("Flow Efficiency")
	private Long flowEfficiency;

	@JsonProperty("Release Tag Date (Latest)")
	private String latestReleaseTagDate;

	@JsonProperty("Dev Completion Date")
	private String devCompleteDate;

	@JsonProperty("Testing Phase")
	private String testingPhase;

	@JsonProperty("Escaped defect identifier")
	private String escapedIdentifier;

	@JsonProperty("Rework Rate")
	private String reworkRate;

	@JsonProperty("Revert Rate")
	private Double revertRate;

	@JsonProperty("PR Success Rate")
	private Double pRSccessRate;

	@JsonProperty("PR Decline Rate")
	private Double prDeclineRate;

	@JsonProperty("To Do(Value/Percentage)")
	private String toDo;

	@JsonProperty("In Progress(Value/Percentage)")
	private String inProgress;

	@JsonProperty("Done(Value/Percentage)")
	private String done;

	@JsonProperty("Squad")
	private List<String> squads;

	@JsonProperty("Developer")
	private String developer;

	@JsonProperty("Email/Username")
	private String emailUsername;

	@JsonProperty("Merge Request Url")
	private Map<String, String> mergeRequestUrl;

	@JsonProperty("Revert PR URL")
	private Map<String, String> revertPrUrl;

	@JsonProperty("Innovation Rate")
	private String innovationRate;

	@JsonProperty("Defect Rate")
	private String defectRate;

	@JsonProperty("Added Lines")
	private Long addedLines;

	@JsonProperty("Total Lines Changed")
	private Long totalLineChanges;

	@JsonProperty("Size Category")
	private String sizeCategory;

	@JsonProperty("Defect PR")
	private Long defectPRs;

	@JsonProperty("No of Revert PR")
	private Long revertPrs;

	@JsonProperty("No. of Revert PR")
	private Long revertPrCount;

	@JsonProperty("Declined PR")
	private Long declinedPRs;

	@JsonProperty("Closed PR")
	private Long closedPRs;

	@JsonProperty("PR Raised Time")
	private String prRaisedTime;

	@JsonProperty("PR Merged Time")
	private String prMergedTime;

	@JsonProperty("Lead Time (In Days) [B-A]")
	private String leadTimeForChange;

	@JsonProperty("Change Completion Time [A]")
	private String changeCompletionDate;

	@JsonProperty("Author")
	private String author;

	@JsonProperty("PR Review Time")
	private String prReviewTime;

	@JsonProperty("State")
	private String prStatus;

	@JsonProperty("MR Comments")
	private List<String> mrComments;

	@JsonProperty("Un-Refined")
	private String unRefined;

	@JsonProperty("Labels")
	private List<String> labels;

	@JsonProperty("Ready Time")
	private String readyTime;

	@JsonProperty("Refinement Cycle Time (Days)")
	private String refinementCycleTime;

	@JsonProperty("Dev Start Date")
	private String devStartDate;

	@JsonProperty("First Return Date")
	private String firstReturnDate;

	@JsonProperty("Return-to Status")
	private String returnToStatus;

	@JsonProperty("Return Count")
	private String returnCount;

	@JsonProperty("Closed Time")
	private String closedDate;

	@JsonProperty("Reopen Time")
	private String reopenDate;

	@JsonProperty("Time taken to reopen")
	private String durationToReopen;

	@JsonProperty("Defect Severity")
	private String defectSeverity;

	@JsonProperty("Defect SLA")
	private String defectSLA;

	@JsonProperty("SLA Breached (Y / N)")
	private String slaBreached;

	@JsonProperty("ID")
	private Map<String, String> id;

	@JsonProperty("Time to First Review (In Hours)")
	private String timeToFirstReview;

	@JsonProperty("First Commit Date (UTC)")
	private String firstCommitDate;

	@JsonProperty("Deployment Date (UTC)")
	private String deploymentDate;

	@JsonProperty("Deployment / Merged Date (UTC)")
	private String deploymentOrMergedDate;

	@JsonProperty("Lead Time (Hrs)")
	private String leadTimeForChangeHrs;

	@JsonProperty("Repository")
	private String repositoryName;

	@JsonProperty("Source Branch")
	private String sourceBranch;

	@JsonProperty("PR Trail")
	private String prTrail;

	@JsonProperty("Final Pull Request")
	private Map<String, String> finalPullRequest;

	@JsonProperty("Job / Pipeline / Workflow")
	private String jobPipelineName;

	@JsonProperty("Deployed Environment")
	private String deployedEnvironment;

	@JsonProperty("Deployment Status")
	private String deploymentStatus;

	@JsonProperty("Deployment End Date (UTC)")
	private String deploymentEndDate;

	// ---- Story Hygiene KPI (kpi311) fields ----
	@JsonProperty("Issue Key")
	private String issueKey;

	@JsonProperty("Hygiene Score")
	private Integer hygieneScore;

	@JsonProperty("Overall Status")
	private String overallStatus;

	@JsonProperty("Recommendations")
	private String recommendations;

	@JsonProperty("Readiness Score")
	private Integer readinessScore;

	// ---- Security Vulnerability Lead Time KPI (kpi223) fields ----
	@JsonProperty("Severity")
	private String securityAlertSeverity;

	@JsonProperty("Alert Count")
	private String alertCount;

	@JsonProperty("Mean Lead Time (Days)")
	private String meanLeadTimeDays;

	// ---- Backlog Aging KPI (kpi224) fields ----
	@JsonProperty("Aging Bucket")
	private String agingBucket;

	@JsonProperty("Age (Days)")
	private String ageInDays;

	// ---- Refinement-to-Defect Linkage KPI (kpi226) fields ----
	@JsonProperty("Root Cause Category")
	private String rootCauseCategory;

	// ---- Acceptance Criteria Coverage KPI (kpi227) fields ----
	@JsonProperty("Acceptance Criteria Count")
	private String acceptanceCriteriaCount;

	@JsonProperty("Acceptance Criteria Format")
	private String acceptanceCriteriaFormat;

	@JsonProperty("Coverage Band")
	private String acceptanceCriteriaBand;

	// ---- DOR Acceptance Rate KPI (kpi228) fields ----
	@JsonProperty("Description Revisions")
	private String descriptionRevisions;

	@JsonProperty("Acceptance Criteria Revisions")
	private String acceptanceCriteriaRevisions;

	@JsonProperty("Substantive Revisions")
	private String substantiveRevisions;

	@JsonProperty("DOR Outcome")
	private String dorOutcome;

	@JsonIgnore private LinkedHashMap<String, String> groupMap;

	@JsonIgnore
	public LinkedHashMap<String, String> getGroupMap() {
		return groupMap;
	}

	@JsonAnyGetter
	public Map<String, String> getCycleTimeGroupCategories() {
		return groupMap != null ? groupMap : Collections.emptyMap();
	}
}
