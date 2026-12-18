package com.publicissapient.kpidashboard.apis.mongock.upgrade.release_1710;

import java.util.List;

import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import io.mongock.api.annotations.ChangeUnit;
import io.mongock.api.annotations.Execution;
import io.mongock.api.annotations.RollbackExecution;

/**
 * Registers the Slingshot processor in the {@code processor} collection, unless it is already
 * there.
 */
@ChangeUnit(
		id = "insert_slingshot_processor",
		order = "17216",
		author = "knowhow",
		systemVersion = "17.1.0")
public class SlingshotProcessorChangeUnit {

	private static final String PROCESSOR_COLLECTION = "processor";
	private static final String PROCESSOR_NAME_FIELD = "processorName";
	private static final String SLINGSHOT_PROCESSOR = "slingshot-processor";

	@Execution
	public void execution(MongoTemplate mongoTemplate) {
		Query slingshotProcessor =
				new Query(Criteria.where(PROCESSOR_NAME_FIELD).is(SLINGSHOT_PROCESSOR));
		if (mongoTemplate.exists(slingshotProcessor, PROCESSOR_COLLECTION)) {
			return;
		}
		Document processor =
				new Document(PROCESSOR_NAME_FIELD, SLINGSHOT_PROCESSOR)
						.append("processorType", "AI_DATA")
						.append("isActive", true)
						.append("isOnline", false)
						.append("errors", List.of())
						.append("updatedTime", 0L)
						.append("isLastSuccess", false);
		mongoTemplate.getCollection(PROCESSOR_COLLECTION).insertOne(processor);
	}

	@RollbackExecution
	public void rollback(MongoTemplate mongoTemplate) {
		mongoTemplate
				.getCollection(PROCESSOR_COLLECTION)
				.deleteOne(new Document(PROCESSOR_NAME_FIELD, SLINGSHOT_PROCESSOR));
	}
}
