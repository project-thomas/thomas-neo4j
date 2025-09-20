import com.thomas.project.task.versioning.currentVersion
import com.thomas.project.extension.testFixturesImplementationWithFixture
import com.thomas.project.extension.testImplementationWithFixture
import io.freefair.gradle.plugins.aspectj.AjcAction
import java.net.URI
import kotlinx.kover.gradle.plugin.dsl.AggregationType.COVERED_PERCENTAGE
import kotlinx.kover.gradle.plugin.dsl.CoverageUnit.BRANCH
import kotlinx.kover.gradle.plugin.dsl.CoverageUnit.INSTRUCTION
import kotlinx.kover.gradle.plugin.dsl.CoverageUnit.LINE
import kotlinx.kover.gradle.plugin.dsl.GroupingEntityType.APPLICATION
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile


plugins {
    alias(libs.plugins.kotlin.lang)
    alias(libs.plugins.kotlin.noarg)
    alias(libs.plugins.test.fixtures)
    alias(libs.plugins.kotlinx.kover)
    alias(libs.plugins.sonarqube.scanner)
    alias(libs.plugins.project.plugin)
    alias(libs.plugins.aspectj.weaving)
    `maven-publish`
    java
}

group = "com.thomas"
version = project.currentVersion

java.sourceCompatibility = JavaVersion.valueOf(libs.versions.target.get())
java.targetCompatibility = JavaVersion.valueOf(libs.versions.target.get())

kotlin {
    jvmToolchain(libs.versions.jdk.get().toInt())
}

noArg {
    annotation("com.thomas.database.neo4j.node.NoArgsConstructor")
}

tasks.withType<KotlinCompile> {
    configure<AjcAction> {
        enabled = true
        classpath
        options {
            aspectpath.setFrom(configurations.aspect)
            compilerArgs = listOf(
                "-showWeaveInfo",
                "-verbose",
                "-XnoInline",
                "-Xlint:adviceDidNotMatch=ignore"
            )
        }
    }
    compilerOptions {
        jvmTarget.set(JvmTarget.valueOf(libs.versions.jvm.get()))
        freeCompilerArgs.addAll(
            "-Xjsr305=strict",
            "-Xcontext-receivers",
            "-opt-in=kotlin.RequiresOptIn",
            "-opt-in=kotlinx.coroutines.ExperimentalCoroutinesApi",
            "-java-parameters",
            "-Xconcurrent-gc"
        )
    }
}

tasks.named("compileTestKotlin", KotlinCompile::class) {
    configure<AjcAction> {
        enabled = true
        options {
            aspectpath.setFrom(configurations.aspect)
            aspectpath.from("${layout.buildDirectory.get()}/classes/kotlin/main")
            compilerArgs = listOf(
                "-showWeaveInfo",
                "-verbose",
            )
        }
    }
}

dependencies {
    implementation(libs.bundles.kotlin.stdlib.all)
    implementation(libs.bundles.kotlinx.coroutines.all)
    implementation(libs.bundles.thomas.all)
    implementation(libs.bundles.log.logback.all)
    implementation(libs.bundles.aspectj.all)
    implementation(libs.bundles.neo4j.all)

    aspect(libs.thomas.lib.core)
    aspect(libs.aspectj.weaver)

    testImplementation(libs.bundles.junit.all)
    testImplementation(libs.bundles.neo4j.test.all)
    testImplementationWithFixture(libs.thomas.lib.core)

    testFixturesImplementation(libs.bundles.neo4j.test.fixtures)
    testFixturesImplementationWithFixture(libs.thomas.lib.core)
}

tasks.test {
    useJUnitPlatform()
    systemProperty("file.encoding", "UTF-8")
    systemProperty("user.timezone", "UTC")
    maxHeapSize = "1g"

    testLogging {
        events("passed", "skipped", "failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}

kover {
    currentProject {
        sources {
            excludedSourceSets.addAll("test", "testFixtures")
        }
    }
    reports {
        filters {
            excludes {
                classes(
                    "com.thomas.database.neo4j.filter.GenericFiltersKt\$one$2",
                    "com.thomas.database.neo4j.filter.SearchFiltersKt\$count$2",
                    "com.thomas.database.neo4j.filter.SearchFiltersKt\$list$2",
                    "com.thomas.database.neo4j.filter.SearchFiltersKt\$page$2",
                    "com.thomas.database.neo4j.filter.SearchFiltersKt\$WhenMappings",
                )
            }
        }
        total {
            verify {
                onCheck = false
                rule("Branch Coverage of Tests must be more than 95%") {
                    disabled = false
                    groupBy = APPLICATION
                    bound {
                        aggregationForGroup = COVERED_PERCENTAGE
                        coverageUnits = BRANCH
                        minValue = 95
                    }
                }
                rule("Line Coverage of Tests must be more than 95%") {
                    disabled = false
                    groupBy = APPLICATION
                    bound {
                        aggregationForGroup = COVERED_PERCENTAGE
                        coverageUnits = LINE
                        minValue = 95
                    }
                }
                rule("Instruction Coverage of Tests must be more than 95%") {
                    disabled = false
                    groupBy = APPLICATION
                    bound {
                        aggregationForGroup = COVERED_PERCENTAGE
                        coverageUnits = INSTRUCTION
                        minValue = 95
                    }
                }
            }
            xml {
                onCheck = false
            }
            html {
                onCheck = false
            }
        }
    }
}

sonar {
    properties {
        property("sonar.sources", file("$projectDir/src/main/kotlin/"))
        property("sonar.tests", file("$projectDir/src/test/kotlin/"))
        property("sonar.projectName", "T.H.O.M.A.S. Neo4J")
        property("sonar.projectKey", "thomas-neo4j")
        property("sonar.login", System.getenv("NEO4J_SONAR_LOGIN"))
        property("sonar.host.url", System.getenv("SONAR_URL"))
        property("sonar.coverage.jacoco.xmlReportPaths", "${layout.buildDirectory.get()}/reports/kover/report.xml")
        property("sonar.kotlin.file.suffixes", ".kt")
        property("sonar.java.file.suffixes", ".java")
        property("sonar.verbose", true)
        property("sonar.qualitygate.wait", true)
        property(
            "sonar.exclusions", listOf(
                "**/com/thomas/core/model/security/SecurityRole**",
                "**/com/thomas/core/model/security/SecurityRoleGroup**",
                "**/com/thomas/core/model/security/SecurityRoleSubgroup**",
            ).joinToString(separator = ",")
        )
    }
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            groupId = project.group.toString()
            artifactId = project.name
            version = project.version.toString()
            from(components["kotlin"])
            artifact(tasks.named("testFixturesJar")) {
                classifier = "test-fixtures"

            }
            pom {
                packaging = "jar"
                name.set("T.H.O.M.A.S. Neo4J")
                description.set("T.H.O.M.A.S. Neo4J module for use in all other modules that use Neo4J.")
                licenses {
                    license {
                        name.set("MIT license")
                        url.set("https://opensource.org/licenses/MIT")
                    }
                }
                developers {
                    developer {
                        name.set("Nicanor Bondarenco")
                        email.set("nicanor_bondarenco@hotmail.com")
                    }
                }
                scm {
                    connection.set("scm:git:git://github.com/NicoBondarenco/thomas-neo4j.git")
                    developerConnection.set("scm:git:ssh://github.com/NicoBondarenco/thomas-neo4j.git")
                    url.set("https://github.com/NicoBondarenco/thomas-neo4j")
                }

            }
        }
    }
    repositories {
        maven {
            val repository = if (project.version.toString().endsWith("SNAPSHOT")) {
                "snapshot"
            } else {
                "release"
            }
            url = URI.create("https://repo.repsy.io/mvn/${System.getenv("REPSY_USERNAME")}/thomas-$repository")
            credentials {
                username = System.getenv("REPSY_USERNAME")
                password = System.getenv("REPSY_PASSWORD")
            }
        }
    }
}
