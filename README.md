# hibernate-agent-issue reproducer

Entity enhancement fails when a load-time weaving agent is active and the persistence unit contains
a mapped superclass with a generic signature. It is enough for such a class to be present: it does not
have to be extended by anything.

## Run

```shell
./mvnw test
```

The build fails:

```
java.lang.LinkageError: loader 'app' attempted duplicate interface definition for
net.bytebuddy.pool.TypePool$Default$LazyTypeDescription$GenericTypeToken
	at net.bytebuddy.pool.TypePool$Default$GenericTypeExtractor$ForSignature$OfType.visitSuperclass
	at org.hibernate.bytecode.enhance.internal.bytebuddy.EnhancerImpl.discoverTypes
	at org.hibernate.jpa.internal.enhance.EnhancingClassTransformerImpl.discoverTypes
	at org.hibernate.jpa.boot.internal.EntityManagerFactoryBuilderImpl.discoverTypesToTransform
```

## Possible Fix

Add `"net.bytebuddy."` to the default prefixes in `CorePrefixFilter`.

## Versions

| Hibernate ORM | Jakarta Persistence | Result |
|---|---|---|
| 8.1.0-SNAPSHOT (`main`) | 4.0.0-SNAPSHOT | fails |
| 8.0.0-SNAPSHOT | 4.0.0-M6 | fails |
| 7.4.5.Final | 3.2 | passes |

`pom.xml` targets the first row; the others are commented out next to it, each as a pair. ByteBuddy
is pinned to 1.18.11 so every row runs the same version.

Spring Boot 4.1.0, Java 17, weaving through the `spring-instrument` agent.
