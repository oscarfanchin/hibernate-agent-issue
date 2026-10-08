package org.hibernate.bugs;

import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.IllegalClassFormatException;
import java.lang.instrument.Instrumentation;
import java.net.URL;
import java.net.URLClassLoader;
import java.security.ProtectionDomain;
import java.util.Map;

import org.hibernate.jpa.HibernatePersistenceProvider;
import org.hibernate.testing.orm.jpa.PersistenceUnitInfoImpl;
import org.junit.jupiter.api.AfterEach;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.spi.ClassTransformer;
import jakarta.persistence.spi.PersistenceUnitInfo;
import jakarta.persistence.spi.TransformerException;
import net.bytebuddy.agent.ByteBuddyAgent;

/**
 * Bootstraps the persistence unit as a container does: the transformer passed to
 * {@link PersistenceUnitInfo#addTransformer} is called for every class defined by
 * {@link PersistenceUnitInfo#getClassLoader}.
 */
abstract class AbstractLoadTimeWeavingTestCase {

	private final Instrumentation instrumentation = ByteBuddyAgent.getInstrumentation();
	private ClassFileTransformer weaver;

	@AfterEach
	void removeWeaver() {
		if ( weaver != null ) {
			instrumentation.removeTransformer( weaver );
		}
	}

	/**
	 * Classes are passed by name, so none is loaded before the transformer is registered.
	 */
	void bootstrap(String... managedClassNames) {
		final ClassLoader classLoader = getClass().getClassLoader();
		final PersistenceUnitInfoImpl unit = new PersistenceUnitInfoImpl( "hhh-20753" ) {
			@Override
			public void addTransformer(ClassTransformer transformer) {
				weaver = weaver( transformer, classLoader );
				instrumentation.addTransformer( weaver );
			}

			@Override
			public ClassLoader getNewTempClassLoader() {
				return new URLClassLoader( new URL[0], classLoader );
			}
		};
		unit.setClassLoader( classLoader );
		unit.setExcludeUnlistedClasses( true );
		unit.applyManagedClassNames( managedClassNames );

		final EntityManagerFactory emf = new HibernatePersistenceProvider()
				.createContainerEntityManagerFactory( unit, Map.of() );
		emf.close();
	}

	private static ClassFileTransformer weaver(ClassTransformer transformer, ClassLoader classLoader) {
		return new ClassFileTransformer() {
			@Override
			public byte[] transform(ClassLoader loader, String className, Class<?> classBeingRedefined,
					ProtectionDomain protectionDomain, byte[] classfileBuffer) throws IllegalClassFormatException {
				if ( loader != classLoader ) {
					return null;
				}
				try {
					return transformer.transform( loader, className, classBeingRedefined, protectionDomain,
							classfileBuffer );
				}
				catch (TransformerException e) {
					throw (IllegalClassFormatException) new IllegalClassFormatException( e.getMessage() ).initCause( e );
				}
			}
		};
	}
}
