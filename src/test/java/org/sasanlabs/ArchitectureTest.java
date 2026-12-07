package org.sasanlabs;

import com.enofex.taikai.Taikai;
import com.enofex.taikai.core.ClassCriteria;
import com.enofex.taikai.core.Namespace;
import com.enofex.taikai.core.TaikaiRule.Configuration;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Enforces the project's architecture and coding conventions with Taikai's predefined ArchUnit
 * rules. The rules are applied to all classes under {@code org.sasanlabs}.
 *
 * <p>If a rule fails, either fix the violation or document why the rule cannot be applied yet. Do
 * not disable rules without a documented reason.
 */
class ArchitectureTest {

    private static final String NAMESPACE = "org.sasanlabs";

    /**
     * Classes that still use deprecated JdbcTemplate overloads. They are excluded so that the rule
     * can guard the rest of the codebase until the legacy calls are migrated.
     */
    private static final List<String> DEPRECATED_API_EXCLUSIONS =
            List.of(
                    "org.sasanlabs.service.vulnerability.idor.IDORLoginService",
                    "org.sasanlabs.service.vulnerability.idor.IDORVulnerability");

    /** Legacy utility classes that are neither final nor have a private constructor yet. */
    private static final List<String> UTILITY_CLASS_EXCLUSIONS =
            List.of(
                    "org.sasanlabs.internal.utility.EncodingUtils",
                    "org.sasanlabs.internal.utility.EncryptionUtils",
                    "org.sasanlabs.service.vulnerability.deserialization.DeserializationUtils",
                    "org.sasanlabs.service.vulnerability.jwt.bean.JWTUtils",
                    "org.sasanlabs.service.vulnerability.ssrf.MetaDataServiceMock");

    /** Legacy mutable public field. */
    private static final List<String> PUBLIC_FIELD_EXCLUSIONS =
            List.of("org.sasanlabs.service.vulnerability.jwt.keys.JWTAlgorithmKMS");

    /** Existing interfaces that use the Hungarian-style "I" prefix. */
    private static final List<String> INTERFACE_NAMING_EXCLUSIONS =
            List.of(
                    "org.sasanlabs.benchmark.service.IExpectedIssuesProvider",
                    "org.sasanlabs.service.IEndPointsInformationProvider",
                    "org.sasanlabs.service.vulnerability.jwt.IJWTTokenGenerator",
                    "org.sasanlabs.service.vulnerability.jwt.IJWTValidator");

    /** Generated JAXB code that is not maintained by hand. */
    private static final List<String> GENERATED_CODE_EXCLUSIONS =
            List.of("org.sasanlabs.service.vulnerability.xxe.bean.ObjectFactory");

    /** Existing tests that are public instead of package-private. */
    private static final List<String> LEGACY_PUBLIC_TEST_EXCLUSIONS =
            List.of(
                    "org.sasanlabs.service.vulnerability.commandInjection.CommandInjectionTest",
                    "org.sasanlabs.service.vulnerability.ldapInjection"
                            + ".LDAPInjectionVulnerabilityTest",
                    "org.sasanlabs.service.vulnerability.sqlInjection"
                            + ".BlindSQLInjectionVulnerabilityTest",
                    "org.sasanlabs.service.vulnerability.xss.reflected"
                            + ".PersistentXSSInHTMLTagVulnerabilityTest",
                    "org.sasanlabs.service.vulnerability.xss.reflected.XSSInImgTagAttributeTest",
                    "org.sasanlabs.service.vulnerability.xxe.XXEVulnerabilityTest");

    @Test
    void architectureShouldFollowProjectConventions() {
        Taikai.builder()
                .namespace(NAMESPACE)
                .java(
                        java ->
                                java.noUsageOfDeprecatedAPIs(
                                                Configuration.of(DEPRECATED_API_EXCLUSIONS))
                                        .noUsageOfSystemOutOrErr()
                                        .utilityClassesShouldBeFinalAndHavePrivateConstructor(
                                                Configuration.of(UTILITY_CLASS_EXCLUSIONS))
                                        .finalClassesShouldNotHaveProtectedMembers()
                                        .serialVersionUIDFieldsShouldBeStaticFinalLong()
                                        .fieldsShouldNotBePublic(
                                                Configuration.of(PUBLIC_FIELD_EXCLUSIONS))
                                        .naming(
                                                naming ->
                                                        naming.interfacesShouldNotHavePrefixI(
                                                                        Configuration.of(
                                                                                INTERFACE_NAMING_EXCLUSIONS))
                                                                .constantsShouldFollowConventions(
                                                                        Configuration.of(
                                                                                GENERATED_CODE_EXCLUSIONS))
                                                                .enumConstantsShouldFollowConventions()))
                .test(
                        test ->
                                test.junit(
                                        junit ->
                                                junit.classesShouldEndWithTest()
                                                        .methodsShouldBePackagePrivate(
                                                                Configuration.of(
                                                                        Namespace.Import.ONLY_TESTS,
                                                                        LEGACY_PUBLIC_TEST_EXCLUSIONS))
                                                        .classesShouldBePackagePrivate(
                                                                ClassCriteria.nameMatching(
                                                                        ".*Test"),
                                                                Configuration.of(
                                                                        Namespace.Import.ONLY_TESTS,
                                                                        LEGACY_PUBLIC_TEST_EXCLUSIONS))
                                                        .methodsShouldNotBeAnnotatedWithDisabled()
                                                        .classesShouldNotBeAnnotatedWithDisabled()
                                                        .nestedClassesShouldBeAnnotatedWithNested()
                                                        .testsShouldBeExecutable()))
                .build()
                .checkAll();
    }
}
