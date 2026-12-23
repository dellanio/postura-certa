import com.android.build.api.artifact.SingleArtifact
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import org.gradle.process.ExecOperations

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "br.com.posturacerta"
    compileSdk { version = release(37) { minorApiLevel = 1 } }
    buildToolsVersion = "37.0.0"

    defaultConfig {
        applicationId = "br.com.posturacerta"
        minSdk = 30
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
        ndk { abiFilters += "arm64-v8a" }
    }

    buildFeatures { compose = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions { unitTests { isIncludeAndroidResources = true } }

    lint {
        warningsAsErrors = true
        // Avisos de versão nova mudam sem mudança no código e quebrariam a CI sozinhos.
        disable += setOf("AndroidGradlePluginVersion", "GradleDependency", "NewerVersionAvailable", "OldTargetApi")
        // O app é para celular; a ABI x86_64 dobraria as bibliotecas nativas só por causa de ChromeOS.
        disable += "ChromeOsAbiSupport"
    }
}

configurations.configureEach {
    // Baixa modelos pela Play Store e arrasta o WorkManager junto. O modelo de pose vai dentro do APK.
    exclude(group = "com.google.android.play", module = "ai-delivery")
}

dependencies {
    implementation(project(":analysis"))
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.mediapipe.tasks.vision)

    debugImplementation(libs.androidx.compose.ui.test.manifest)

    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
}

/**
 * Confere as permissões no APK pronto, com as que as dependências trazem. O manifesto de origem não mostra essas.
 * É isto que garante o app sem rede: sem a permissão INTERNET, o Android recusa qualquer conexão.
 */
abstract class VerifyApkPermissions : DefaultTask() {
    @get:Inject
    abstract val execOperations: ExecOperations

    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val apkDirectory: DirectoryProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val aapt2: RegularFileProperty

    @get:Input
    abstract val allowedPermissions: SetProperty<String>

    @get:OutputFile
    abstract val report: RegularFileProperty

    @TaskAction
    fun verify() {
        val apks = apkDirectory.get().asFile.walk().filter { it.extension == "apk" }.toList()
        check(apks.isNotEmpty()) { "Nenhum APK em ${apkDirectory.get()}" }
        val found = apks.flatMap(::permissionsOf).toSortedSet()
        val unexpected = found - allowedPermissions.get()
        report.get().asFile.writeText(found.joinToString("\n", postfix = "\n"))
        if (unexpected.isNotEmpty()) {
            throw GradleException("Permissões fora da lista aceita no APK:\n" + unexpected.joinToString("\n") { "  $it" })
        }
    }

    private fun permissionsOf(apk: File): List<String> {
        val output = ByteArrayOutputStream()
        execOperations.exec {
            commandLine(aapt2.get().asFile.path, "dump", "permissions", apk.path)
            standardOutput = output
        }
        val lines = output.toString().lines().filter { it.startsWith("uses-permission") }
        val names = lines.mapNotNull { PERMISSION.find(it)?.groupValues?.get(1) }
        // O AndroidX sempre declara a dele. Lista vazia ou linha sem nome é mudança no formato do aapt2, não APK limpo.
        check(names.isNotEmpty() && names.size == lines.size) { "Não entendi a saída do aapt2:\n$output" }
        return names
    }

    private companion object {
        val PERMISSION = Regex("^uses-permission[^:]*: name='([^']+)'")
    }
}

androidComponents {
    onVariants { variant ->
        val suffix = variant.name.replaceFirstChar(Char::uppercase)
        val verify = tasks.register<VerifyApkPermissions>("verify${suffix}Permissions") {
            group = "verification"
            description = "Falha se o APK ${variant.name} tiver permissão fora da lista aceita."
            apkDirectory = variant.artifacts.get(SingleArtifact.APK)
            aapt2 = sdkComponents.aapt2.flatMap { it.executable }
            allowedPermissions = variant.applicationId.map { id ->
                setOf(
                    "android.permission.CAMERA",
                    // Interna do AndroidX e restrita à assinatura do app: não dá acesso a nada do aparelho.
                    "$id.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
                )
            }
            report = layout.buildDirectory.file("reports/permissions/${variant.name}.txt")
        }
        val guarded = setOf("check", "assemble$suffix", "install$suffix")
        tasks.matching { it.name in guarded }.configureEach { dependsOn(verify) }
    }
}
