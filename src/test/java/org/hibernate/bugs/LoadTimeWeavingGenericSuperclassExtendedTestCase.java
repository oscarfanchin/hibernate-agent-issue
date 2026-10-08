package org.hibernate.bugs;

import org.hibernate.testing.orm.junit.JiraKey;
import org.junit.jupiter.api.Test;

/**
 * Load-time weaving, with an entity extending a generic mapped superclass: {@link DataEntity} extends
 * {@code GenericMappedSuperclass<String>}.
 * <p>
 * Fails on every 8.x build tried, from 8.0.0.Beta1 to the 8.1 snapshot; passes on 7.4.
 */
@JiraKey("HHH-20753")
class LoadTimeWeavingGenericSuperclassExtendedTestCase extends AbstractLoadTimeWeavingTestCase {

	@Test
	void bootstrapsEntityManagerFactory() {
		bootstrap( "org.hibernate.bugs.DataEntity" );
	}
}
