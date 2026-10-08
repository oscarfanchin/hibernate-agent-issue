package org.hibernate.bugs;

import org.hibernate.testing.bytecode.enhancement.extension.BytecodeEnhanced;
import org.hibernate.testing.orm.junit.DomainModel;
import org.hibernate.testing.orm.junit.JiraKey;
import org.hibernate.testing.orm.junit.SessionFactory;
import org.hibernate.testing.orm.junit.SessionFactoryScope;
import org.junit.jupiter.api.Test;

/**
 * The entity of {@link LoadTimeWeavingGenericSuperclassExtendedTestCase}, enhanced through {@link BytecodeEnhanced}
 * instead of load-time weaving.
 * <p>
 * Passes on every version: the extension enhances in its own class loader, so ByteBuddy's classes never reach a
 * transformer.
 */
@JiraKey("HHH-20753")
@BytecodeEnhanced(testEnhancedClasses = { GenericMappedSuperclass.class, DataEntity.class })
@DomainModel(annotatedClasses = { GenericMappedSuperclass.class, DataEntity.class })
@SessionFactory
class BytecodeEnhancedGenericSuperclassExtendedTest {

	@Test
	void persistsEntity(SessionFactoryScope scope) {
		scope.inTransaction( session -> session.persist( new DataEntity() ) );
	}
}
