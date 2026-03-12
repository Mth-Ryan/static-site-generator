package com.mthryan.domain

import kotlinx.html.FlowContent
import kotlinx.html.HTML
import kotlinx.html.article
import kotlinx.html.html
import kotlinx.html.stream.appendHTML
import kotlinx.html.unsafe
import org.commonmark.Extension
import org.commonmark.parser.Parser
import org.commonmark.renderer.html.HtmlRenderer
import org.commonmark.ext.front.matter.YamlFrontMatterExtension
import org.commonmark.ext.front.matter.YamlFrontMatterVisitor
import org.commonmark.parser.IncludeSourceSpans
import java.io.File
import java.nio.file.Path

abstract class WebSite {
    private val mdParser = Parser.builder()
        .extensions(listOf<Extension>(YamlFrontMatterExtension.create()))
        .includeSourceSpans(IncludeSourceSpans.BLOCKS_AND_INLINES)
        .build()

    private val mdHtmlRenderer = HtmlRenderer.builder().build()

    abstract fun generate(inputFolder: File, outputFolder: File)

    fun File.child(name: String): File =
        File(this, name)

    fun File.childPath(name: String): Path =
        this.toPath().resolve(name)

    fun File.listFilesWithExtension(extension: String): Sequence<File> {
        return this.listFiles()!!.filter {
            it.isFile && it.name.endsWith(extension)
        }.asSequence()
    }

    fun File.writePage(block: HTML.() -> Unit) {
        val writer = this.writer()
        writer.write("<!DOCTYPE html>\n")
        writer.appendHTML(prettyPrint = true).html {
            block()
        }
        writer.close()
    }

    fun parseMarkdown(markdown: String): MarkdownDocument {
        return MarkdownDocument(mdParser.parse(markdown.removeBom()))
    }

    fun FlowContent.renderMarkdown(mdDocument: MarkdownDocument) {
        article {
            unsafe { +mdHtmlRenderer.render(mdDocument.root) }
        }
    }

    fun MarkdownDocument.getMetadata(): MarkdownMetadata {
        val visitor = YamlFrontMatterVisitor()
        root.accept(visitor)
        return MarkdownMetadata(visitor.data)
    }

    private fun String.removeBom(): String =
        if (startsWith('\uFEFF')) substring(1) else this
}
