package com.publicissapient.kpidashboard.apis.mongock.upgrade.release_1710;

import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;

import com.mongodb.client.model.IndexOptions;

import io.mongock.api.annotations.ChangeUnit;
import io.mongock.api.annotations.Execution;
import io.mongock.api.annotations.RollbackExecution;

/**
 * Creates the unique indexes the Slingshot processor relies on. The processor upserts projects,
 * tasks and task runs by their Slingshot ids; these indexes stop concurrent runs from inserting
 * duplicates. The {@code @Indexed} annotations on the entities are not applied by themselves,
 * because auto-index-creation is off.
 *
 * <p>Each index is named after its field, the way Spring Data names the index it derives from
 * {@code @Indexed}, so turning auto-index-creation on later reuses these indexes instead of failing
 * on a naming conflict.
 */
@ChangeUnit(
		id = "slingshot_unique_index",
		order = "17215",
		author = "knowhow",
		systemVersion = "17.1.0")
public class SlingshotIndexChangeUnit {

	private static final String PROJECT_COLLECTION = "slingshot_project";
	private static final String TASK_COLLECTION = "slingshot_task";
	private static final String TASK_RUN_COLLECTION = "slingshot_task_run";

	private static final String PROJECT_KEY = "projectId";
	private static final String TASK_KEY = "taskId";
	private static final String TASK_RUN_KEY = "runId";

	@Execution
	public void execution(MongoTemplate mongoTemplate) {
		createUniqueIndex(mongoTemplate, PROJECT_COLLECTION, PROJECT_KEY);
		createUniqueIndex(mongoTemplate, TASK_COLLECTION, TASK_KEY);
		createUniqueIndex(mongoTemplate, TASK_RUN_COLLECTION, TASK_RUN_KEY);
	}

	@RollbackExecution
	public void rollback(MongoTemplate mongoTemplate) {
		dropIndex(mongoTemplate, PROJECT_COLLECTION, PROJECT_KEY);
		dropIndex(mongoTemplate, TASK_COLLECTION, TASK_KEY);
		dropIndex(mongoTemplate, TASK_RUN_COLLECTION, TASK_RUN_KEY);
	}

	private static void createUniqueIndex(
			MongoTemplate mongoTemplate, String collection, String key) {
		// idempotent, and creates the collection if the processor has not written to it
		// yet
		mongoTemplate
				.getCollection(collection)
				.createIndex(new Document(key, 1), new IndexOptions().unique(true).name(key));
	}

	private static void dropIndex(MongoTemplate mongoTemplate, String collection, String key) {
		if (mongoTemplate.collectionExists(collection)) {
			mongoTemplate.getCollection(collection).dropIndex(key);
		}
	}
}
