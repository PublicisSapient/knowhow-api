package com.publicissapient.kpidashboard.apis.mongock.upgrade.release_1710;

import java.util.ArrayList;

import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;

import com.mongodb.client.model.IndexOptions;

import io.mongock.api.annotations.ChangeUnit;
import io.mongock.api.annotations.Execution;
import io.mongock.api.annotations.RollbackExecution;

/**
 * Scopes the Slingshot unique indexes to a project config. The same Slingshot project can be
 * onboarded under more than one KnowHOW project config, so the single-field unique indexes created
 * by {@link SlingshotIndexChangeUnit} are replaced with compound ones that start with {@code
 * basicProjectConfigId}. Also adds the workflow collection index and the task run query indexes.
 */
@ChangeUnit(
		id = "slingshot_key_index",
		order = "17217",
		author = "knowhow",
		systemVersion = "17.1.0")
public class SlingshotKeyIndexChangeUnit {

	private static final String PROJECT_COLLECTION = "slingshot_project";
	private static final String TASK_COLLECTION = "slingshot_task";
	private static final String TASK_RUN_COLLECTION = "slingshot_task_run";
	private static final String WORKFLOW_COLLECTION = "slingshot_workflow";

	private static final String BASIC_PROJECT_CONFIG_ID = "basicProjectConfigId";
	private static final String PROJECT_ID = "projectId";
	private static final String TASK_ID = "taskId";
	private static final String RUN_ID = "runId";
	private static final String WORKFLOW_ID = "workflowId";
	private static final String STARTED_AT = "startedAt";
	private static final String STARTED_BY = "startedBy";

	private static final String PROJECT_INDEX = "basicProjectConfigId_1_projectId_1";
	private static final String TASK_INDEX = "basicProjectConfigId_1_taskId_1";
	private static final String RUN_INDEX = "basicProjectConfigId_1_runId_1";
	private static final String RUN_STARTED_AT_INDEX = "basicProjectConfigId_1_startedAt_1";
	private static final String RUN_WORKFLOW_INDEX =
			"basicProjectConfigId_1_workflowId_1_startedAt_1";
	private static final String RUN_STARTED_BY_INDEX =
			"basicProjectConfigId_1_startedBy_1_startedAt_1";
	private static final String WORKFLOW_INDEX = "basicProjectConfigId_1_workflowId_1";

	@Execution
	public void execution(MongoTemplate mongoTemplate) {
		// the old single-field unique indexes would reject the same Slingshot id under
		// another
		// project config
		dropIndex(mongoTemplate, PROJECT_COLLECTION, PROJECT_ID);
		dropIndex(mongoTemplate, TASK_COLLECTION, TASK_ID);
		dropIndex(mongoTemplate, TASK_RUN_COLLECTION, RUN_ID);

		createIndex(
				mongoTemplate,
				PROJECT_COLLECTION,
				new Document(BASIC_PROJECT_CONFIG_ID, 1).append(PROJECT_ID, 1),
				PROJECT_INDEX,
				true);
		createIndex(
				mongoTemplate,
				TASK_COLLECTION,
				new Document(BASIC_PROJECT_CONFIG_ID, 1).append(TASK_ID, 1),
				TASK_INDEX,
				true);
		createIndex(
				mongoTemplate,
				TASK_RUN_COLLECTION,
				new Document(BASIC_PROJECT_CONFIG_ID, 1).append(RUN_ID, 1),
				RUN_INDEX,
				true);
		createIndex(
				mongoTemplate,
				TASK_RUN_COLLECTION,
				new Document(BASIC_PROJECT_CONFIG_ID, 1).append(STARTED_AT, 1),
				RUN_STARTED_AT_INDEX,
				false);
		createIndex(
				mongoTemplate,
				TASK_RUN_COLLECTION,
				new Document(BASIC_PROJECT_CONFIG_ID, 1).append(WORKFLOW_ID, 1).append(STARTED_AT, 1),
				RUN_WORKFLOW_INDEX,
				false);
		createIndex(
				mongoTemplate,
				TASK_RUN_COLLECTION,
				new Document(BASIC_PROJECT_CONFIG_ID, 1).append(STARTED_BY, 1).append(STARTED_AT, 1),
				RUN_STARTED_BY_INDEX,
				false);
		createIndex(
				mongoTemplate,
				WORKFLOW_COLLECTION,
				new Document(BASIC_PROJECT_CONFIG_ID, 1).append(WORKFLOW_ID, 1),
				WORKFLOW_INDEX,
				true);
	}

	@RollbackExecution
	public void rollback(MongoTemplate mongoTemplate) {
		dropIndex(mongoTemplate, PROJECT_COLLECTION, PROJECT_INDEX);
		dropIndex(mongoTemplate, TASK_COLLECTION, TASK_INDEX);
		dropIndex(mongoTemplate, TASK_RUN_COLLECTION, RUN_INDEX);
		dropIndex(mongoTemplate, TASK_RUN_COLLECTION, RUN_STARTED_AT_INDEX);
		dropIndex(mongoTemplate, TASK_RUN_COLLECTION, RUN_WORKFLOW_INDEX);
		dropIndex(mongoTemplate, TASK_RUN_COLLECTION, RUN_STARTED_BY_INDEX);
		dropIndex(mongoTemplate, WORKFLOW_COLLECTION, WORKFLOW_INDEX);
	}

	private static void createIndex(
			MongoTemplate mongoTemplate, String collection, Document keys, String name, boolean unique) {
		// idempotent, and creates the collection if the processor has not written to it
		// yet
		mongoTemplate
				.getCollection(collection)
				.createIndex(keys, new IndexOptions().unique(unique).name(name));
	}

	private static void dropIndex(MongoTemplate mongoTemplate, String collection, String name) {
		if (!mongoTemplate.collectionExists(collection)) {
			return;
		}
		boolean exists =
				mongoTemplate.getCollection(collection).listIndexes().into(new ArrayList<>()).stream()
						.anyMatch(index -> name.equals(index.getString("name")));
		if (exists) {
			mongoTemplate.getCollection(collection).dropIndex(name);
		}
	}
}
