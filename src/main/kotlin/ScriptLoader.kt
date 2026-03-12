package com.mthryan

import com.mthryan.domain.WebSite
import java.io.File
import javax.script.ScriptEngineManager
import kotlin.script.experimental.annotations.KotlinScript
import kotlin.script.experimental.api.ResultValue
import kotlin.script.experimental.api.ScriptCompilationConfiguration
import kotlin.script.experimental.api.ScriptDiagnostic
import kotlin.script.experimental.api.ScriptEvaluationConfiguration
import kotlin.script.experimental.api.defaultImports
import kotlin.script.experimental.api.providedProperties
import kotlin.script.experimental.api.valueOrNull
import kotlin.script.experimental.host.toScriptSource
import kotlin.script.experimental.jvm.dependenciesFromCurrentContext
import kotlin.script.experimental.jvm.jvm
import kotlin.script.experimental.jvmhost.BasicJvmScriptingHost

data class LoadedWebSite(
    val scriptFile: File,
    val baseDirectory: File,
    val webSite: WebSite)

@KotlinScript(
    fileExtension = "kts",
    compilationConfiguration = WebSiteScriptConfiguration::class
)
abstract class WebSiteScript {}

object WebSiteScriptConfiguration : ScriptCompilationConfiguration({
    jvm {
        dependenciesFromCurrentContext(wholeClasspath = true)
    }

    providedProperties(
        "SCRIPT_FILE" to File::class,
        "SCRIPT_DIR" to File::class,
    )

    defaultImports(
        "java.io.File",
        "kotlin.io.*",
        "kotlinx.html.*",
        "com.mthryan.domain.*",
    )
}) {
    @Suppress("unused")
    private fun readResolve(): Any = WebSiteScriptConfiguration
}

object ScriptLoader {
    private val host = BasicJvmScriptingHost()

    fun load(scriptFile: File): LoadedWebSite {
        require(scriptFile.exists()) { "script file ${scriptFile.absolutePath} does not exist" }
        require(scriptFile.isFile) { "script path ${scriptFile.absolutePath} is not a file" }
        require(scriptFile.extension == "kts") { "script file ${scriptFile.absolutePath} is not a kotlin script file" }

        val canonicalScriptFile = scriptFile.canonicalFile
        val baseDirectory = canonicalScriptFile.parentFile.canonicalFile

        val compilationConfiguration = WebSiteScriptConfiguration
        val evaluationConfiguration = ScriptEvaluationConfiguration {
            providedProperties(
                "SCRIPT_FILE" to canonicalScriptFile,
                "SCRIPT_DIR" to baseDirectory,
            )
        }

        val result = host.eval(
            canonicalScriptFile.toScriptSource(),
            compilationConfiguration,
            evaluationConfiguration
        )

        val errors = result.reports.filter {
            it.severity == ScriptDiagnostic.Severity.ERROR ||
            it.severity == ScriptDiagnostic.Severity.FATAL
        }

        if (errors.isNotEmpty()) {
            error(buildDiagnosticsMessage(canonicalScriptFile, result.reports))
        }

        val evaluationResult = result.valueOrNull()
            ?: error(buildDiagnosticsMessage(canonicalScriptFile, result.reports))

        val resultValue = evaluationResult.returnValue
        val webSite = (resultValue as? ResultValue.Value)?.value as? WebSite
            ?: error(
                "kotlin script did not return a WebSite instance as its last expression. " +
                        "Returned ${describeReturnValue(resultValue)}"
            )

        return LoadedWebSite(
            scriptFile = canonicalScriptFile,
            baseDirectory = baseDirectory,
            webSite = webSite,
        )
    }

    private fun buildDiagnosticsMessage(
        scriptFile: File,
        reports: List<ScriptDiagnostic>,
    ): String {
        val relevantReports = reports.filter {
            it.severity == ScriptDiagnostic.Severity.FATAL ||
                    it.severity == ScriptDiagnostic.Severity.ERROR ||
                    it.severity == ScriptDiagnostic.Severity.WARNING
        }

        if (relevantReports.isEmpty()) {
            return "failed to compile or evaluate script ${scriptFile.absolutePath}"
        }

        return buildString {
            appendLine("failed to compile script ${scriptFile.absolutePath}")

            relevantReports.forEach { report ->
                val location = report.location
                val path = scriptFile.absolutePath

                if (location != null) {
                    appendLine(
                        "${report.severity}: ${report.message} " +
                                "($path:${location.start.line}:${location.start.col})"
                    )
                } else {
                    appendLine("${report.severity}: ${report.message} ($path)")
                }

                report.exception?.let { ex ->
                    appendLine("caused by: ${ex::class.qualifiedName}: ${ex.message}")
                }
            }
        }.trim()
    }

    private fun describeReturnValue(returnValue: ResultValue): String =
        when (returnValue) {
            is ResultValue.Value -> {
                val value = returnValue.value
                value?.let { it::class.qualifiedName } ?: "null"
            }
            is ResultValue.Unit -> "kotlin.Unit"
            is ResultValue.Error -> "error"
            is ResultValue.NotEvaluated -> "not evaluated"
        }
}