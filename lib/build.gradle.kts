import com.vanniktech.maven.publish.JavaLibrary
import com.vanniktech.maven.publish.JavadocJar
import com.vanniktech.maven.publish.SonatypeHost

plugins {
    `java-library`
    alias(libs.plugins.spotless)
    alias(libs.plugins.mavenPublish)
}

group = "org.openminimed"

// Release version is supplied by CI from the git tag (-PreleaseVersion=x.y.z); local builds and
// PRs fall back to a -SNAPSHOT so nothing is ever accidentally published with a release version.
version = (findProperty("releaseVersion") as String?) ?: "0.1.0-SNAPSHOT"

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(libs.bouncycastle)

    testImplementation(libs.junit.jupiter.api)
    testRuntimeOnly(libs.junit.jupiter.engine)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
    }
}

spotless {
    java {
        target("src/**/*.java")
        googleJavaFormat(libs.versions.googleJavaFormat.get()).aosp()
        removeUnusedImports()
        trimTrailingWhitespace()
        endWithNewline()
    }
}

// Publishing to Maven Central via the Sonatype Central Portal. Credentials and the signing key are
// injected from CI secrets at publish time only (see RELEASING.md); build and test need neither.
mavenPublishing {
    configure(JavaLibrary(javadocJar = JavadocJar.Javadoc(), sourcesJar = true))
    publishToMavenCentral(SonatypeHost.CENTRAL_PORTAL, automaticRelease = true)
    signAllPublications()

    coordinates(group.toString(), "javasake", version.toString())

    pom {
        name.set("JavaSake")
        description.set(
            "SAKE handshake and sequenced AES-CTR/CMAC session cipher for the JVM and Android.",
        )
        url.set("https://github.com/OpenMinimed/JavaSake")
        inceptionYear.set("2026")

        licenses {
            license {
                name.set("GNU General Public License v3.0")
                url.set("https://www.gnu.org/licenses/gpl-3.0.txt")
                distribution.set("repo")
            }
        }
        developers {
            developer {
                id.set("palmarci")
                name.set("Pal Marci")
                url.set("https://github.com/palmarci")
            }
            developer {
                id.set("openminimed")
                name.set("OpenMinimed contributors")
                url.set("https://github.com/OpenMinimed")
            }
        }
        scm {
            url.set("https://github.com/OpenMinimed/JavaSake")
            connection.set("scm:git:https://github.com/OpenMinimed/JavaSake.git")
            developerConnection.set("scm:git:ssh://git@github.com/OpenMinimed/JavaSake.git")
        }
    }
}
