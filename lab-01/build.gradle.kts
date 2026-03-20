plugins {
    id("java")
    id("application")
    id("org.openjfx.javafxplugin") version "0.1.0"
}

group = "pw.backsty"
version = "1.0.0"

repositories {
    mavenCentral()
}

/* ─────────────────────────────
   Зависимости
   ───────────────────────────── */
dependencies {

    // JavaFX
    implementation("org.openjfx:javafx-controls:25.0.2")
    implementation("org.openjfx:javafx-fxml:25.0.2")

    // Ikonli (иконки)
    implementation("org.kordamp.ikonli:ikonli-core:12.4.0")
    implementation("org.kordamp.ikonli:ikonli-javafx:12.4.0")
    implementation("org.kordamp.ikonli:ikonli-materialdesign2-pack:12.4.0")

    // ZXing (QR / Barcode)
    implementation("com.google.zxing:core:3.5.4")
    implementation("com.google.zxing:javase:3.5.4")

    // Логирование
    implementation("org.slf4j:slf4j-api:2.0.17")
    implementation("ch.qos.logback:logback-classic:1.5.32")
}

/* ─────────────────────────────
   JavaFX
   ───────────────────────────── */
javafx {
    version = "25.0.2"
    modules = listOf(
        "javafx.controls",
        "javafx.fxml",
        "javafx.graphics"
    )
}

/* ─────────────────────────────
   Точка входа
   ───────────────────────────── */
application {
    // Main.java — обёртка, не наследует Application (рекомендовано для JavaFX + модульная система)
    mainClass.set("pw.backsty.Main")
}

/* ─────────────────────────────
   Java Toolchain
   ───────────────────────────── */
java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

/* ─────────────────────────────
   Кодировка
   ───────────────────────────── */
tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

/* ─────────────────────────────
   Обычный JAR
   ───────────────────────────── */
tasks.jar {
    manifest {
        attributes(
            "Main-Class" to "pw.backsty.Main"
        )
    }
}

/* ─────────────────────────────
   Fat JAR
   ./gradlew fatJar
   ───────────────────────────── */
tasks.register<Jar>("fatJar") {
    group = "build"
    description = "Creates a self-contained Fat JAR with merged services"

    archiveClassifier.set("fat")

    manifest {
        attributes("Main-Class" to "pw.backsty.Main")
    }

    from(sourceSets.main.get().output)

    dependsOn(configurations.runtimeClasspath)

    from({
        configurations.runtimeClasspath.get()
            .filter { it.name.endsWith("jar") }
            .map { zipTree(it) }
    })

    // Исключаем цифровые подписи зависимостей
    exclude("META-INF/*.SF")
    exclude("META-INF/*.DSA")
    exclude("META-INF/*.RSA")

    // Объединяем файлы сервисов (ServiceLoader)
    mergeServiceFiles()

    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

// ─────────────────────────────
// Вспомогательная функция для объединения сервисов
// ─────────────────────────────
fun Jar.mergeServiceFiles() {
    doFirst {
        val buildDir = layout.buildDirectory.get().asFile
        val serviceDir = File(buildDir, "resources/main/META-INF/services")
        serviceDir.mkdirs()

        val serviceFiles = mutableMapOf<String, MutableSet<File>>()

        configurations.runtimeClasspath.get().forEach { jarFile ->
            zipTree(jarFile).matching { include("META-INF/services/**") }.forEach { file ->
                val serviceName = file.name
                serviceFiles.getOrPut(serviceName) { mutableSetOf() }.add(file)
            }
        }

        serviceFiles.forEach { (serviceName, files) ->
            val mergedContent = files.flatMap { it.readLines() }.distinct().joinToString("\n")
            val outputFile = File(serviceDir, serviceName)
            outputFile.writeText(mergedContent)
        }
    }

    from(layout.buildDirectory.get().asFile.resolve("resources/main"))
}

/* ─────────────────────────────
   Запуск с JavaFX модулями
   ./gradlew runWithJavaFX
   ───────────────────────────── */
tasks.register<JavaExec>("runWithJavaFX") {
    group = "application"
    description = "Runs the application with JavaFX modules"

    classpath = sourceSets.main.get().runtimeClasspath
    mainClass.set("pw.backsty.App")

    // Получаем путь к JavaFX из зависимостей
    val javafxPath = configurations.runtimeClasspath.get()
        .filter { it.name.contains("javafx") && it.name.endsWith("jar") }
        .map { it.parentFile.absolutePath }
        .toSet()
        .joinToString(File.pathSeparator)

    jvmArgs = listOf(
        "--module-path", javafxPath,
        "--add-modules", "javafx.controls,javafx.fxml,javafx.graphics",
        "--enable-native-access=javafx.graphics"
    )
}
