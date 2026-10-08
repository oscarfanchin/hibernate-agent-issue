package org.hibernate.bugs;

import org.hibernate.testing.orm.junit.JiraKey;
import org.junit.jupiter.api.Test;

/**
 * Load-time weaving, with the generic mapped superclass only listed as a managed class: no entity extends it, as
 * {@link NormalDataEntity} extends a non-generic one. The superclass is listed before the entity.
 * <p>
 * Fails on every 8.x build tried, from 8.0.0.Beta1 to the 8.1 snapshot; passes on 7.4.
 *
 * @see LoadTimeWeavingGenericSuperclassListedLastTestCase
 */
@JiraKey("HHH-20753")
class LoadTimeWeavingGenericSuperclassListedFirstTestCase extends AbstractLoadTimeWeavingTestCase {

	@Test
	void bootstrapsEntityManagerFactory() {
		bootstrap( "org.hibernate.bugs.GenericMappedSuperclass", "org.hibernate.bugs.NormalDataEntity" );
	}
}
