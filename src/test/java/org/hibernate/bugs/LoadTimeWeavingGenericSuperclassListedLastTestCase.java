package org.hibernate.bugs;

import org.hibernate.testing.orm.junit.JiraKey;
import org.junit.jupiter.api.Test;

/**
 * The managed classes of {@link LoadTimeWeavingGenericSuperclassListedFirstTestCase} in the opposite order: the
 * entity first, as a classpath scan by name would list them.
 * <p>
 * Fails on 8.0.0.Beta1 only. Since Beta2 the outcome depends on the order of the managed classes, which is why a
 * Spring application scanning these classes appears to work.
 */
@JiraKey("HHH-20753")
class LoadTimeWeavingGenericSuperclassListedLastTestCase extends AbstractLoadTimeWeavingTestCase {

	@Test
	void bootstrapsEntityManagerFactory() {
		bootstrap( "org.hibernate.bugs.NormalDataEntity", "org.hibernate.bugs.GenericMappedSuperclass" );
	}
}
