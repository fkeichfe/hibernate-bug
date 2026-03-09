package org.example.data;

import jakarta.persistence.EntityGraph;
import jakarta.persistence.Subgraph;
import jakarta.persistence.TypedQuery;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.engine.spi.SessionImplementor;
import org.hibernate.jpa.HibernateHints;
import org.hibernate.jpa.SpecHints;
import org.hibernate.testing.bytecode.enhancement.CustomEnhancementContext;
import org.hibernate.testing.bytecode.enhancement.extension.BytecodeEnhanced;
import org.hibernate.testing.orm.junit.*;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * This template demonstrates how to develop a test case for Hibernate ORM, using its built-in unit test framework.
 * <p>
 * What's even better?  Fork hibernate-orm itself, add your test case directly to a module's unit tests, then
 * submit it as a PR!
 */
@DomainModel(
        annotatedClasses = {
                Account.class,
                Address.class,
                AddressAssignment.class,
                Booking.class,
                BookingAssignment.class,
                Store.class,
                UserName.class
        }
)
@ServiceRegistry(
        // Add in any settings that are specific to your test.  See resources/hibernate.properties for the defaults.
        settings = {
                // For your own convenience to see generated queries:
                @Setting(name = AvailableSettings.SHOW_SQL, value = "true"),
                @Setting(name = AvailableSettings.FORMAT_SQL, value = "true"),
                // @Setting( name = AvailableSettings.GENERATE_STATISTICS, value = "true" ),

                // Other settings that will make your test case run under similar configuration that Quarkus is using by default:
                @Setting(name = AvailableSettings.PREFERRED_POOLED_OPTIMIZER, value = "pooled-lo"),
                @Setting(name = AvailableSettings.DEFAULT_BATCH_FETCH_SIZE, value = "16"),
                @Setting(name = AvailableSettings.QUERY_PLAN_CACHE_MAX_SIZE, value = "2048"),
                @Setting(name = AvailableSettings.DEFAULT_NULL_ORDERING, value = "none"),
                @Setting(name = AvailableSettings.IN_CLAUSE_PARAMETER_PADDING, value = "true"),
                @Setting(name = AvailableSettings.SEQUENCE_INCREMENT_SIZE_MISMATCH_STRATEGY, value = "none"),
                @Setting(name = AvailableSettings.ORDER_UPDATES, value = "true"),

                // Add your own settings that are a part of your quarkus configuration:
                @Setting( name = AvailableSettings.JAKARTA_JDBC_URL, value = "jdbc:h2:mem:db1;DB_CLOSE_DELAY=-1" ),
        }
)
@SessionFactory
@BytecodeEnhanced
@CustomEnhancementContext(QuarkusLikeEnhancementContext.class)
class QuarkusLikeORMUnitTestCase {

    // Add your tests, using standard JUnit.

    @Test
    void testHibernateBugWithQuery(SessionFactoryScope scope) throws Exception {
        scope.inTransaction( session -> {
            TypedQuery<Account> query = session.createQuery("select a from Account a where a.id = :id", Account.class)
                    .setParameter("id", UUID.fromString("eea8c177-fb46-446c-aafd-90bc4977dd8c"))
                    .setHint(HibernateHints.HINT_READ_ONLY, true)
                    .setHint(SpecHints.HINT_SPEC_FETCH_GRAPH, createFetchGraph(session));
            Account a = query.getSingleResultOrNull();
            assertNotNull(a);
        });
    }

    protected EntityGraph<Account> createFetchGraph(SessionImplementor session) {
        EntityGraph<Account> fetchGraph = session.createEntityGraph(Account.class);
        fetchGraph.addSubgraph(Account_.userName);
        Subgraph<AddressAssignment> addressAssignmentSubgraph = fetchGraph.addElementSubgraph(Account_.addressAssignments);
        addressAssignmentSubgraph.addSubgraph(AddressAssignment_.userName);
        addressAssignmentSubgraph.addSubgraph(AddressAssignment_.address).addSubgraph(Address_.store);
        addressAssignmentSubgraph.addSubgraph(AddressAssignment_.booking);

        return fetchGraph;
    }
}