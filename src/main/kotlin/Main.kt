package com.mthryan

import java.io.File

fun main(args: Array<String>) {
    if (args.isEmpty()) {
        println("No arguments provided")
        println("Usage: java -jar static-site-generator.jar <script-file>")
        return
    }

    val scriptFile = File(args[0])
    println("Using script file: ${scriptFile.absolutePath}")

    println("Loading kotlin script...")
    val loaded = ScriptLoader.load(scriptFile)
    println("Kotlin script compiled with success.")
    
    val generator = StaticGenerator(
        loaded.baseDirectory,
        File("out"))

    println("Generating website...")
    generator.generate(loaded.webSite)
    println("All done.")
}
