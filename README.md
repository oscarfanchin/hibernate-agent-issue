# HHH-20753 reproducer

Building the `EntityManagerFactory` fails when a JPA container weaves the persistence unit at load time
and the persistence unit involves a generic `@MappedSuperclass`.

## Run

```shell
./mvnw test             # 8.0.0.Beta3
./mvnw test -Psnapshot  # 8.0.0-SNAPSHOT
./mvnw test -Pmain      # 8.1.0-SNAPSHOT
./mvnw test -P7.4       # 7.4.12.Final, passes
./mvnw test -Dversion.org.hibernate.orm=8.0.0.Beta1
```

`LoadTimeWeavingGenericSuperclassExtendedTestCase` and `LoadTimeWeavingGenericSuperclassListedFirstTestCase`
fail:

```
java.lang.LinkageError: loader 'app' attempted duplicate interface definition for
net.bytebuddy.pool.TypePool$Default$LazyTypeDescription$GenericTypeToken
	at net.bytebuddy.pool.TypePool$Default$GenericTypeExtractor$ForSignature$OfType.visitSuperclass
	...
	at org.hibernate.bytecode.enhance.internal.bytebuddy.ByteBuddyEnhancementSession.discoverTypes
	at org.hibernate.bytecode.enhance.internal.bytebuddy.EnhancerImpl.discoverTypes
	at org.hibernate.jpa.internal.enhance.EnhancingClassTransformerImpl.discoverTypes
	at org.hibernate.jpa.boot.internal.EntityManagerFactoryBuilderImpl.discoverTypesToTransform
```

## What the tests do

The `LoadTimeWeaving*TestCase` classes take the container's role in `createContainerEntityManagerFactory`:
the transformer passed to `PersistenceUnitInfo#addTransformer` is registered with the JVM's
`Instrumentation` (from `byte-buddy-agent`, loaded with `-javaagent` at startup) and called for every
class defined by `PersistenceUnitInfo#getClassLoader`. The persistence unit is `PersistenceUnitInfoImpl`
from `hibernate-testing`. They differ only in the managed classes:

- `LoadTimeWeavingGenericSuperclassExtendedTestCase`: `DataEntity`, which extends
  `GenericMappedSuperclass<String>`.
- `LoadTimeWeavingGenericSuperclassListedFirstTestCase`: `GenericMappedSuperclass`, then
  `NormalDataEntity`, which extends a non-generic superclass. No entity extends the generic one.
- `LoadTimeWeavingGenericSuperclassListedLastTestCase`: the same two classes with the entity first, as a
  classpath scan by name would list them. It passes since Beta2: the outcome depends on the order of the
  managed classes.

Each needs a JVM where ByteBuddy's classes are not loaded yet, as at application startup, so they run in
their own surefire execution, one JVM per class.

The same failure occurs with Spring's `spring-instrument` agent; that version of the reproducer is in the
history (`67822d5`).

`BytecodeEnhancedGenericSuperclassExtendedTest` enhances `DataEntity` with `@BytecodeEnhanced` instead,
and passes: the extension enhances in its own class loader, so ByteBuddy's classes never reach a
transformer.

## Versions

| Hibernate ORM | Extended | Listed first | Listed last | `@BytecodeEnhanced` |
|---|---|---|---|---|
| 8.1.0-SNAPSHOT (`main`) | fails | fails | passes | passes |
| 8.0.0-SNAPSHOT | fails | fails | passes | passes |
| 8.0.0.Beta3 | fails | fails | passes | passes |
| 8.0.0.Beta2 | fails | fails | passes | passes |
| 8.0.0.Beta1 | fails | fails | fails | passes |
| 7.4.12.Final | passes | passes | passes | passes |

Other versions: `./mvnw test -Dversion.org.hibernate.orm=<version>`.

## Possible fix

Add `"net.bytebuddy."` to the default prefixes in `CorePrefixFilter`.
